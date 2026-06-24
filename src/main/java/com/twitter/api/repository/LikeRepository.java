package com.twitter.api.repository;

import com.twitter.api.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUser_IdAndTweet_Id(Long userId, Long tweetId);

    boolean existsByUser_IdAndTweet_Id(Long userId, Long tweetId);

    void deleteByUser_IdAndTweet_Id(Long userId, Long tweetId);
}
