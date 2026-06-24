package com.twitter.api.controller;

import com.twitter.api.dto.request.RetweetCreateRequest;
import com.twitter.api.dto.response.RetweetResponse;
import com.twitter.api.security.SecurityUtils;
import com.twitter.api.service.RetweetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/retweet")
@RequiredArgsConstructor
public class RetweetController {

    private final RetweetService retweetService;

    @PostMapping
    public ResponseEntity<RetweetResponse> retweet(@Valid @RequestBody RetweetCreateRequest request) {
        RetweetResponse response = retweetService.retweet(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRetweet(@PathVariable Long id) {
        retweetService.deleteRetweet(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
