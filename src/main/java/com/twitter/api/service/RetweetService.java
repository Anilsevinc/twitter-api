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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RetweetService {

    private final RetweetRepository retweetRepository;
    private final TweetRepository tweetRepository;
    private final UserService userService;

    @Transactional
    public RetweetResponse retweet(Long userId, RetweetCreateRequest request) {
        if (retweetRepository.existsByUser_IdAndTweet_Id(userId, request.getTweetId())) {
            throw new ConflictException("You have already retweeted this tweet");
        }

        User user = userService.findUserById(userId);
        Tweet tweet = findTweetById(request.getTweetId());

        Retweet retweet = new Retweet();
        retweet.setUser(user);
        retweet.setTweet(tweet);

        return RetweetResponse.fromEntity(retweetRepository.save(retweet));
    }

    @Transactional
    public void deleteRetweet(Long id, Long userId) {
        Retweet retweet = retweetRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Retweet not found"));

        retweetRepository.delete(retweet);
    }

    private Tweet findTweetById(Long id) {
        return tweetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tweet not found"));
    }
}
