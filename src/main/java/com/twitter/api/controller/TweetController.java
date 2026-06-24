package com.twitter.api.controller;

import com.twitter.api.dto.request.TweetCreateRequest;
import com.twitter.api.dto.request.TweetUpdateRequest;
import com.twitter.api.dto.response.TweetResponse;
import com.twitter.api.security.SecurityUtils;
import com.twitter.api.service.TweetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tweet")
@RequiredArgsConstructor
public class TweetController {

    private final TweetService tweetService;

    @PostMapping
    public ResponseEntity<TweetResponse> createTweet(@Valid @RequestBody TweetCreateRequest request) {
        TweetResponse response = tweetService.createTweet(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/findByUserId")
    public ResponseEntity<List<TweetResponse>> findByUserId(@RequestParam Long userId) {
        return ResponseEntity.ok(tweetService.getTweetsByUserId(userId));
    }

    @GetMapping("/findById")
    public ResponseEntity<TweetResponse> findById(@RequestParam Long id) {
        return ResponseEntity.ok(tweetService.getTweetById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TweetResponse> updateTweet(
            @PathVariable Long id,
            @Valid @RequestBody TweetUpdateRequest request
    ) {
        TweetResponse response = tweetService.updateTweet(id, SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTweet(@PathVariable Long id) {
        tweetService.deleteTweet(id, SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
