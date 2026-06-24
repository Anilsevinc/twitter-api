package com.twitter.api.service;

import com.twitter.api.dto.request.LikeRequest;
import com.twitter.api.dto.response.LikeResponse;
import com.twitter.api.entity.Like;
import com.twitter.api.entity.Tweet;
import com.twitter.api.entity.User;
import com.twitter.api.exception.ConflictException;
import com.twitter.api.exception.ResourceNotFoundException;
import com.twitter.api.repository.LikeRepository;
import com.twitter.api.repository.TweetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final TweetRepository tweetRepository;
    private final UserService userService;

    @Transactional
    public LikeResponse like(Long userId, LikeRequest request) {
        if (likeRepository.existsByUser_IdAndTweet_Id(userId, request.getTweetId())) {
            throw new ConflictException("You have already liked this tweet");
        }

        User user = userService.findUserById(userId);
        Tweet tweet = findTweetById(request.getTweetId());

        Like like = new Like();
        like.setUser(user);
        like.setTweet(tweet);

        return LikeResponse.fromEntity(likeRepository.save(like));
    }

    @Transactional
    public void dislike(Long userId, LikeRequest request) {
        Like like = likeRepository.findByUser_IdAndTweet_Id(userId, request.getTweetId())
                .orElseThrow(() -> new ResourceNotFoundException("Like not found"));

        likeRepository.delete(like);
    }

    private Tweet findTweetById(Long id) {
        return tweetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tweet not found"));
    }
}
