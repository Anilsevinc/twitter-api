package com.twitter.api.service;

import com.twitter.api.dto.request.CommentCreateRequest;
import com.twitter.api.dto.request.CommentUpdateRequest;
import com.twitter.api.dto.response.CommentResponse;
import com.twitter.api.entity.Comment;
import com.twitter.api.entity.Tweet;
import com.twitter.api.entity.User;
import com.twitter.api.exception.ForbiddenException;
import com.twitter.api.repository.CommentRepository;
import com.twitter.api.repository.TweetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private CommentService commentService;

    @Test
    void createComment_shouldSaveAndReturnComment() {
        User user = createUser(1L, "anil");
        User tweetOwner = createUser(2L, "owner");
        Tweet tweet = createTweet(10L, "Tweet", tweetOwner);

        CommentCreateRequest request = new CommentCreateRequest();
        request.setContent("Nice tweet");
        request.setTweetId(10L);

        when(userService.findUserById(1L)).thenReturn(user);
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            comment.setId(5L);
            return comment;
        });

        CommentResponse response = commentService.createComment(1L, request);

        assertThat(response.getContent()).isEqualTo("Nice tweet");
        assertThat(response.getTweetId()).isEqualTo(10L);
    }

    @Test
    void updateComment_shouldThrowForbidden_whenUserIsNotOwner() {
        User commentOwner = createUser(1L, "commenter");
        User other = createUser(3L, "other");
        Tweet tweet = createTweet(10L, "Tweet", createUser(2L, "owner"));
        Comment comment = createComment(5L, "Old content", commentOwner, tweet);

        CommentUpdateRequest request = new CommentUpdateRequest();
        request.setContent("New content");

        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));

        assertThatThrownBy(() -> commentService.updateComment(5L, other.getId(), request))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("You can only update your own comments");
    }

    @Test
    void deleteComment_shouldAllowTweetOwner() {
        User tweetOwner = createUser(2L, "owner");
        User commenter = createUser(1L, "commenter");
        Tweet tweet = createTweet(10L, "Tweet", tweetOwner);
        Comment comment = createComment(5L, "Comment", commenter, tweet);

        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));

        commentService.deleteComment(5L, tweetOwner.getId());

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_shouldThrowForbidden_whenUserIsNeitherOwner() {
        User tweetOwner = createUser(2L, "owner");
        User commenter = createUser(1L, "commenter");
        User stranger = createUser(3L, "stranger");
        Tweet tweet = createTweet(10L, "Tweet", tweetOwner);
        Comment comment = createComment(5L, "Comment", commenter, tweet);

        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));

        assertThatThrownBy(() -> commentService.deleteComment(5L, stranger.getId()))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("You can only delete your own comments or comments on your tweets");
    }

    private User createUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    private Tweet createTweet(Long id, String content, User user) {
        Tweet tweet = new Tweet();
        tweet.setId(id);
        tweet.setContent(content);
        tweet.setUser(user);
        return tweet;
    }

    private Comment createComment(Long id, String content, User user, Tweet tweet) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setContent(content);
        comment.setUser(user);
        comment.setTweet(tweet);
        return comment;
    }
}
