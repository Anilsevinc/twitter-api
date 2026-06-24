package com.twitter.api.dto.response;

import com.twitter.api.entity.Like;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class LikeResponse {

    private final Long id;
    private final Long userId;
    private final Long tweetId;
    private final LocalDateTime createdAt;

    public static LikeResponse fromEntity(Like like) {
        return LikeResponse.builder()
                .id(like.getId())
                .userId(like.getUser().getId())
                .tweetId(like.getTweet().getId())
                .createdAt(like.getCreatedAt())
                .build();
    }
}
