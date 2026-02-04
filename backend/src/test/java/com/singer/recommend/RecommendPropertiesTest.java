package com.singer.recommend;

import com.singer.config.RecommendProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendPropertiesTest {
    
    @Test
    void bindsRecommendProperties() {
        MockEnvironment env = new MockEnvironment()
                .withProperty("recommend.decay.half-life-days", "60")
                .withProperty("recommend.weights.cf-score", "0.65")
                .withProperty("recommend.weights.content-score", "0.55")
                .withProperty("recommend.weights.hybrid-cf", "0.7")
                .withProperty("recommend.weights.hybrid-cb", "0.3")
                .withProperty("recommend.diversify.max-per-genre", "2");
        
        RecommendProperties props = Binder.get(env)
                .bind("recommend", RecommendProperties.class)
                .orElseThrow(() -> new IllegalStateException("recommend properties not bound"));
        
        assertThat(props.getDecay().getHalfLifeDays()).isEqualTo(60);
        assertThat(props.getWeights().getCfScore()).isEqualTo(0.65);
        assertThat(props.getWeights().getContentScore()).isEqualTo(0.55);
        assertThat(props.getWeights().getHybridCf()).isEqualTo(0.7);
        assertThat(props.getWeights().getHybridCb()).isEqualTo(0.3);
        assertThat(props.getDiversify().getMaxPerGenre()).isEqualTo(2);
    }
}
