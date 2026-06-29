package io.github.wugaoyan.mallai.recommend.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import io.github.wugaoyan.mallai.common.llm.LlmClient;
import io.github.wugaoyan.mallai.common.math.Vectors;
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
    private final LlmClient llm;

    @Value("${mall.ai.recommend.cold-start-query:热门 推荐 好物 数码 家居 服饰}")
    private String coldStartQuery;

    public RecommendService(
        BehaviorRepository behaviors, SearchClient searchClient, LlmClient llm) {
        this.behaviors = behaviors;
        this.searchClient = searchClient;
        this.llm = llm;
    }

    @Cacheable(cacheNames = "recommendations", key = "#userId + ':' + #topN")
    public List<Recommendation> recommend(String userId, int topN) {
        List<UserEvent> recent = behaviors.findTop20ByUserIdOrderByTsDesc(userId);
        if (recent.isEmpty()) {
            // 冷启动：没有历史行为时，用一个通用的热门兴趣词做语义召回兜底
            List<SearchHitView> popular = fetchCandidates(coldStartQuery, topN);
            return popular.stream().limit(topN).map(this::toRecommendation).toList();
        }
        String interest = buildInterestQuery(recent);
        List<SearchHitView> candidates = fetchCandidates(interest, topN * 3);
        List<SearchHitView> ranked = rerankByInterest(interest, candidates);
        return ranked.stream().limit(topN).map(this::toRecommendation).toList();
    }

    /**
     * 用大模型的向量能力对候选做重排：把用户兴趣画像与候选标题分别向量化，
     * 按 {@code 0.5 * 语义召回分 + 0.5 * 兴趣相似度} 融合后重新排序。
     */
    private List<SearchHitView> rerankByInterest(String interest, List<SearchHitView> candidates) {
        if (candidates.isEmpty()) {
            return candidates;
        }
        float[] userVec = llm.embed(interest);
        List<String> titles = candidates.stream().map(h -> nullToEmpty(h.title())).toList();
        List<float[]> titleVecs = llm.embed(titles);

        List<Scored> scored = new ArrayList<>(candidates.size());
        for (int i = 0; i < candidates.size(); i++) {
            double blended =
                0.5 * candidates.get(i).score() + 0.5 * Vectors.cosine(userVec, titleVecs.get(i));
            scored.add(new Scored(candidates.get(i), blended));
        }
        return scored.stream()
            .sorted(Comparator.comparingDouble(Scored::score).reversed())
            .map(Scored::hit)
            .toList();
    }

    private record Scored(SearchHitView hit, double score) {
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
        List<SearchHitView> hits = resp != null && resp.data() != null ? resp.data() : List.of();
        return dedupById(hits);
    }

    /** 同一商品可能被多次召回，按 productId 去重并保留首次出现的顺序。 */
    private static List<SearchHitView> dedupById(List<SearchHitView> hits) {
        Map<String, SearchHitView> unique = new LinkedHashMap<>();
        for (SearchHitView hit : hits) {
            unique.putIfAbsent(hit.productId(), hit);
        }
        return new ArrayList<>(unique.values());
    }

    private Recommendation toRecommendation(SearchHitView h) {
        return new Recommendation(h.productId(), h.title(), h.category(), h.price(), h.score());
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
