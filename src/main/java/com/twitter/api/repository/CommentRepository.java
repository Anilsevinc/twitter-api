package com.twitter.api.repository;

import com.twitter.api.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByTweet_IdOrderByCreatedAtDesc(Long tweetId);
}
