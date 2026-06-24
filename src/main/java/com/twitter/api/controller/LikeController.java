package com.twitter.api.controller;

import com.twitter.api.dto.request.LikeRequest;
import com.twitter.api.dto.response.LikeResponse;
import com.twitter.api.security.SecurityUtils;
import com.twitter.api.service.LikeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/like")
    public ResponseEntity<LikeResponse> like(@Valid @RequestBody LikeRequest request) {
        LikeResponse response = likeService.like(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/dislike")
    public ResponseEntity<Void> dislike(@Valid @RequestBody LikeRequest request) {
        likeService.dislike(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.noContent().build();
    }
}
