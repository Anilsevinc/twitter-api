package com.twitter.api.service;

import com.twitter.api.dto.request.CommentCreateRequest;
import com.twitter.api.dto.request.CommentUpdateRequest;
import com.twitter.api.dto.response.CommentResponse;
import com.twitter.api.entity.Comment;
import com.twitter.api.entity.Tweet;
import com.twitter.api.entity.User;
import com.twitter.api.exception.ForbiddenException;
import com.twitter.api.exception.ResourceNotFoundException;
import com.twitter.api.repository.CommentRepository;
import com.twitter.api.repository.TweetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TweetRepository tweetRepository;
    private final UserService userService;

    @Transactional
    public CommentResponse createComment(Long userId, CommentCreateRequest request) {
        User user = userService.findUserById(userId);
        Tweet tweet = findTweetById(request.getTweetId());

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setUser(user);
        comment.setTweet(tweet);

        return CommentResponse.fromEntity(commentRepository.save(comment));
    }

    @Transactional
    public CommentResponse updateComment(Long id, Long userId, CommentUpdateRequest request) {
        Comment comment = findCommentById(id);

        if (!comment.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only update your own comments");
        }

        comment.setContent(request.getContent());
        return CommentResponse.fromEntity(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long id, Long userId) {
        Comment comment = findCommentById(id);

        boolean isCommentOwner = comment.getUser().getId().equals(userId);
        boolean isTweetOwner = comment.getTweet().getUser().getId().equals(userId);

        if (!isCommentOwner && !isTweetOwner) {
            throw new ForbiddenException("You can only delete your own comments or comments on your tweets");
        }

        commentRepository.delete(comment);
    }

    private Comment findCommentById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
    }

    private Tweet findTweetById(Long id) {
        return tweetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tweet not found"));
    }
}
