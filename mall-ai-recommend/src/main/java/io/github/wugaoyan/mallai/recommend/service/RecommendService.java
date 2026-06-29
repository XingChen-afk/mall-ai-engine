package io.github.wugaoyan.mallai.recommend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import io.github.wugaoyan.mallai.common.web.ApiResponse;
import io.github.wugaoyan.mallai.recommend.client.SearchClient;
import io.github.wugaoyan.mallai.recommend.client.SearchHitView;
import io.github.wugaoyan.mallai.recommend.model.UserEvent;
import io.github.wugaoyan.mallai.recommend.repository.BehaviorRepository;
import io.github.wugaoyan.mallai.recommend.web.dto.Recommendation;

/**
 * 推荐服务：用最近的用户行为拼出兴趣画像，交给语义搜索做候选召回，再按需重排。
 */
@Service
public class RecommendService {

    private final BehaviorRepository behaviors;
    private final SearchClient searchClient;

    public RecommendService(BehaviorRepository behaviors, SearchClient searchClient) {
        this.behaviors = behaviors;
        this.searchClient = searchClient;
    }

    @Cacheable(cacheNames = "recommendations", key = "#userId + ':' + #topN")
    public List<Recommendation> recommend(String userId, int topN) {
        List<UserEvent> recent = behaviors.findTop20ByUserIdOrderByTsDesc(userId);
        if (recent.isEmpty()) {
            return List.of();
        }
        String interest = buildInterestQuery(recent);
        List<SearchHitView> candidates = fetchCandidates(interest, topN);
        return candidates.stream().limit(topN).map(this::toRecommendation).toList();
    }

    private String buildInterestQuery(List<UserEvent> events) {
        return events.stream()
            .limit(5)
            .map(e -> nullToEmpty(e.getTitle()) + " " + nullToEmpty(e.getCategory()))
            .collect(Collectors.joining(" "))
            .strip();
    }

    private List<SearchHitView> fetchCandidates(String query, int topK) {
        ApiResponse<List<SearchHitView>> resp = searchClient.search(query, topK);
        return resp != null && resp.data() != null ? resp.data() : List.of();
    }

    private Recommendation toRecommendation(SearchHitView h) {
        return new Recommendation(h.productId(), h.title(), h.category(), h.price(), h.score());
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
