package com.twitter.api.service;

import com.twitter.api.dto.request.RetweetCreateRequest;
import com.twitter.api.dto.response.RetweetResponse;
import com.twitter.api.entity.Retweet;
import com.twitter.api.entity.Tweet;
import com.twitter.api.entity.User;
import com.twitter.api.exception.ConflictException;
import com.twitter.api.exception.ResourceNotFoundException;
import com.twitter.api.repository.RetweetRepository;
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
class RetweetServiceTest {

    @Mock
    private RetweetRepository retweetRepository;

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private RetweetService retweetService;

    @Test
    void retweet_shouldSaveAndReturnRetweet() {
        User user = createUser(1L, "anil");
        Tweet tweet = createTweet(10L, user);

        RetweetCreateRequest request = new RetweetCreateRequest();
        request.setTweetId(10L);

        when(retweetRepository.existsByUser_IdAndTweet_Id(1L, 10L)).thenReturn(false);
        when(userService.findUserById(1L)).thenReturn(user);
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));
        when(retweetRepository.save(any(Retweet.class))).thenAnswer(invocation -> {
            Retweet retweet = invocation.getArgument(0);
            retweet.setId(3L);
            return retweet;
        });

        RetweetResponse response = retweetService.retweet(1L, request);

        assertThat(response.getTweetId()).isEqualTo(10L);
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void retweet_shouldThrowConflict_whenAlreadyRetweeted() {
        RetweetCreateRequest request = new RetweetCreateRequest();
        request.setTweetId(10L);

        when(retweetRepository.existsByUser_IdAndTweet_Id(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> retweetService.retweet(1L, request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("You have already retweeted this tweet");
    }

    @Test
    void deleteRetweet_shouldDelete_whenRetweetExists() {
        User user = createUser(1L, "anil");
        Tweet tweet = createTweet(10L, user);
        Retweet retweet = new Retweet();
        retweet.setId(3L);
        retweet.setUser(user);
        retweet.setTweet(tweet);

        when(retweetRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.of(retweet));

        retweetService.deleteRetweet(3L, 1L);

        verify(retweetRepository).delete(retweet);
    }

    @Test
    void deleteRetweet_shouldThrowNotFound_whenRetweetDoesNotExist() {
        when(retweetRepository.findByIdAndUser_Id(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> retweetService.deleteRetweet(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Retweet not found");
    }

    private User createUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        return user;
    }

    private Tweet createTweet(Long id, User user) {
        Tweet tweet = new Tweet();
        tweet.setId(id);
        tweet.setContent("Original tweet");
        tweet.setUser(user);
        return tweet;
    }
}
