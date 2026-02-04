package com.singer.recommend;

import com.singer.entity.Favorite;
import com.singer.entity.Review;
import com.singer.util.RecommendAlgorithm;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendAlgorithmTest {
    
    @Test
    void userSimilarity_respectsWeights() {
        LocalDateTime now = LocalDateTime.now();
        
        Favorite f1 = favorite(1L, 10L, now);
        Favorite f2 = favorite(1L, 20L, now);
        Favorite g1 = favorite(2L, 10L, now);
        Favorite g2 = favorite(2L, 20L, now);
        
        Review r1 = review(1L, 10L, 5, now);
        Review r2 = review(1L, 20L, 1, now);
        Review s1 = review(2L, 10L, 1, now);
        Review s2 = review(2L, 20L, 5, now);
        
        double similarityCosHeavy = RecommendAlgorithm.calculateUserSimilarity(
                List.of(f1, f2), List.of(r1, r2),
                List.of(g1, g2), List.of(s1, s2),
                90, 0.7, 0.3
        );
        
        double similarityJaccardHeavy = RecommendAlgorithm.calculateUserSimilarity(
                List.of(f1, f2), List.of(r1, r2),
                List.of(g1, g2), List.of(s1, s2),
                90, 0.2, 0.8
        );
        
        assertThat(similarityJaccardHeavy).isGreaterThan(similarityCosHeavy);
    }
    
    @Test
    void userSimilarity_respectsHalfLifeDays() {
        LocalDateTime old = LocalDateTime.now().minusDays(120);
        
        Favorite f1 = favorite(1L, 10L, old);
        Favorite g1 = favorite(2L, 10L, old);
        
        Review r1 = review(1L, 10L, 5, old);
        Review s1 = review(2L, 10L, 5, old);
        
        double longHalfLife = RecommendAlgorithm.calculateUserSimilarity(
                List.of(f1), List.of(r1),
                List.of(g1), List.of(s1),
                365, 0.7, 0.3
        );
        
        double shortHalfLife = RecommendAlgorithm.calculateUserSimilarity(
                List.of(f1), List.of(r1),
                List.of(g1), List.of(s1),
                10, 0.7, 0.3
        );
        
        assertThat(longHalfLife).isGreaterThan(shortHalfLife);
    }
    
    private Favorite favorite(Long userId, Long singerId, LocalDateTime time) {
        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setSingerId(singerId);
        fav.setCreateTime(time);
        return fav;
    }
    
    private Review review(Long userId, Long singerId, Integer rating, LocalDateTime time) {
        Review review = new Review();
        review.setUserId(userId);
        review.setSingerId(singerId);
        review.setRating(rating);
        review.setStatus(1);
        review.setCreateTime(time);
        return review;
    }
}
