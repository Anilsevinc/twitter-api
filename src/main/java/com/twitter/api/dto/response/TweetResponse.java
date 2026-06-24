package com.twitter.api.dto.response;

import com.twitter.api.entity.Tweet;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class TweetResponse {

    private final Long id;
    private final String content;
    private final Long userId;
    private final String username;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static TweetResponse fromEntity(Tweet tweet) {
        return TweetResponse.builder()
                .id(tweet.getId())
                .content(tweet.getContent())
                .userId(tweet.getUser().getId())
                .username(tweet.getUser().getUsername())
                .createdAt(tweet.getCreatedAt())
                .updatedAt(tweet.getUpdatedAt())
                .build();
    }
}
