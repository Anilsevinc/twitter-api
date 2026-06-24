package com.twitter.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RetweetCreateRequest {

    @NotNull
    private Long tweetId;
}
