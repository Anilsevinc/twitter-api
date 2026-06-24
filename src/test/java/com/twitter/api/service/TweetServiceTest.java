package com.twitter.api.service;

import com.twitter.api.dto.request.TweetCreateRequest;
import com.twitter.api.dto.request.TweetUpdateRequest;
import com.twitter.api.dto.response.TweetResponse;
import com.twitter.api.entity.Tweet;
import com.twitter.api.entity.User;
import com.twitter.api.exception.ForbiddenException;
import com.twitter.api.exception.ResourceNotFoundException;
import com.twitter.api.repository.TweetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TweetServiceTest {

    @Mock
    private TweetRepository tweetRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private TweetService tweetService;

    @Test
    void createTweet_shouldSaveAndReturnTweet() {
        User user = createUser(1L, "anil");
        TweetCreateRequest request = new TweetCreateRequest();
        request.setContent("Hello Twitter");

        when(userService.findUserById(1L)).thenReturn(user);
        when(tweetRepository.save(any(Tweet.class))).thenAnswer(invocation -> {
            Tweet tweet = invocation.getArgument(0);
            tweet.setId(10L);
            return tweet;
        });

        TweetResponse response = tweetService.createTweet(1L, request);

        assertThat(response.getContent()).isEqualTo("Hello Twitter");
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("anil");
    }

    @Test
    void getTweetsByUserId_shouldReturnUserTweets() {
        User user = createUser(1L, "anil");
        Tweet tweet = createTweet(10L, "First tweet", user);

        when(userService.findUserById(1L)).thenReturn(user);
        when(tweetRepository.findByUser_IdOrderByCreatedAtDesc(1L)).thenReturn(List.of(tweet));

        List<TweetResponse> responses = tweetService.getTweetsByUserId(1L);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getContent()).isEqualTo("First tweet");
    }

    @Test
    void getTweetById_shouldThrowNotFound_whenTweetDoesNotExist() {
        when(tweetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tweetService.getTweetById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Tweet not found");
    }

    @Test
    void updateTweet_shouldThrowForbidden_whenUserIsNotOwner() {
        User owner = createUser(1L, "owner");
        User other = createUser(2L, "other");
        Tweet tweet = createTweet(10L, "Original", owner);

        TweetUpdateRequest request = new TweetUpdateRequest();
        request.setContent("Updated");

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));

        assertThatThrownBy(() -> tweetService.updateTweet(10L, other.getId(), request))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("You can only modify your own tweets");
    }

    @Test
    void deleteTweet_shouldDelete_whenUserIsOwner() {
        User owner = createUser(1L, "owner");
        Tweet tweet = createTweet(10L, "To delete", owner);

        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tweet));

        tweetService.deleteTweet(10L, 1L);

        verify(tweetRepository).delete(tweet);
    }

    private User createUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(username + "@test.com");
        user.setPassword("encoded");
        return user;
    }

    private Tweet createTweet(Long id, String content, User user) {
        Tweet tweet = new Tweet();
        tweet.setId(id);
        tweet.setContent(content);
        tweet.setUser(user);
        return tweet;
    }
}
