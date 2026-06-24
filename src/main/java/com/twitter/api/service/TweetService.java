package com.twitter.api.service;

import com.twitter.api.dto.request.TweetCreateRequest;
import com.twitter.api.dto.request.TweetUpdateRequest;
import com.twitter.api.dto.response.TweetResponse;
import com.twitter.api.entity.Tweet;
import com.twitter.api.entity.User;
import com.twitter.api.exception.ForbiddenException;
import com.twitter.api.exception.ResourceNotFoundException;
import com.twitter.api.repository.TweetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TweetService {

    private final TweetRepository tweetRepository;
    private final UserService userService;

    @Transactional
    public TweetResponse createTweet(Long userId, TweetCreateRequest request) {
        User user = userService.findUserById(userId);

        Tweet tweet = new Tweet();
        tweet.setContent(request.getContent());
        tweet.setUser(user);

        return TweetResponse.fromEntity(tweetRepository.save(tweet));
    }

    @Transactional(readOnly = true)
    public List<TweetResponse> getTweetsByUserId(Long userId) {
        userService.findUserById(userId);

        return tweetRepository.findByUser_IdOrderByCreatedAtDesc(userId).stream()
                .map(TweetResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TweetResponse getTweetById(Long id) {
        return TweetResponse.fromEntity(findTweetById(id));
    }

    @Transactional
    public TweetResponse updateTweet(Long id, Long userId, TweetUpdateRequest request) {
        Tweet tweet = findTweetById(id);
        assertTweetOwner(tweet, userId);

        tweet.setContent(request.getContent());
        return TweetResponse.fromEntity(tweetRepository.save(tweet));
    }

    @Transactional
    public void deleteTweet(Long id, Long userId) {
        Tweet tweet = findTweetById(id);
        assertTweetOwner(tweet, userId);
        tweetRepository.delete(tweet);
    }

    private Tweet findTweetById(Long id) {
        return tweetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tweet not found"));
    }

    private void assertTweetOwner(Tweet tweet, Long userId) {
        if (!tweet.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only modify your own tweets");
        }
    }
}
