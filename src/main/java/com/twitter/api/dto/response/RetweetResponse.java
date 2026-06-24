package com.twitter.api.dto.response;

import com.twitter.api.entity.Retweet;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class RetweetResponse {

    private final Long id;
    private final Long userId;
    private final String username;
    private final Long tweetId;
    private final LocalDateTime createdAt;

    public static RetweetResponse fromEntity(Retweet retweet) {
        return RetweetResponse.builder()
                .id(retweet.getId())
                .userId(retweet.getUser().getId())
                .username(retweet.getUser().getUsername())
                .tweetId(retweet.getTweet().getId())
                .createdAt(retweet.getCreatedAt())
                .build();
    }
}
