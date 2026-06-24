package com.twitter.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TweetCreateRequest {

    @NotBlank
    @Size(max = 280)
    private String content;
}
