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
class LikeServiceTest {

    @Mock
    private LikeRepository likeRepository;

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private LikeService likeService;

    @Test
    void like_shouldSaveAndReturnLike() {
        User user = createUser(1L);
        Tweet tweet = createTweet(10L, user);

        LikeRequest request = new LikeRequest();
        request.setTweetId(10L);

        when(likeRepository.existsByUser_IdAndTweet_Id(1L, 10L)).thenReturn(false);
        when(userService.findUserById(1L)).thenReturn(user);
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(likeRepository.save(any(Like.class))).thenAnswer(invocation -> {
            Like like = invocation.getArgument(0);
            like.setId(7L);
            return like;
        });

        LikeResponse response = likeService.like(1L, request);

        assertThat(response.getTweetId()).isEqualTo(10L);
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void like_shouldThrowConflict_whenAlreadyLiked() {
        LikeRequest request = new LikeRequest();
        request.setTweetId(10L);

        when(likeRepository.existsByUser_IdAndTweet_Id(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> likeService.like(1L, request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("You have already liked this tweet");
    }

    @Test
    void dislike_shouldDeleteLike_whenLikeExists() {
        User user = createUser(1L);
        Tweet tweet = createTweet(10L, user);
        Like like = new Like();
        like.setId(7L);
        like.setUser(user);
        like.setTweet(tweet);

        LikeRequest request = new LikeRequest();
        request.setTweetId(10L);

        when(likeRepository.findByUser_IdAndTweet_Id(1L, 10L)).thenReturn(Optional.of(like));

        likeService.dislike(1L, request);

        verify(likeRepository).delete(like);
    }

    @Test
    void dislike_shouldThrowNotFound_whenLikeDoesNotExist() {
        LikeRequest request = new LikeRequest();
        request.setTweetId(10L);

        when(likeRepository.findByUser_IdAndTweet_Id(1L, 10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> likeService.dislike(1L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Like not found");
    }

    private User createUser(Long id) {
        User user = new User();
        user.setId(id);
        user.setUsername("user" + id);
        return user;
    }

    private Tweet createTweet(Long id, User user) {
        Tweet tweet = new Tweet();
        tweet.setId(id);
        tweet.setContent("Tweet");
        tweet.setUser(user);
        return tweet;
    }
}
