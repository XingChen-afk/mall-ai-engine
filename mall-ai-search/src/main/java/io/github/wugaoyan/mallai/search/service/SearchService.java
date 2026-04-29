package io.github.wugaoyan.mallai.search.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import io.github.wugaoyan.mallai.common.llm.LlmClient;
import io.github.wugaoyan.mallai.common.math.Vectors;
import io.github.wugaoyan.mallai.search.model.ProductVector;
import io.github.wugaoyan.mallai.search.repository.ProductVectorRepository;
import io.github.wugaoyan.mallai.search.web.dto.SearchHit;

/**
 * 语义搜索：把查询文本向量化，与库内商品向量逐一计算余弦相似度并取 topK。
 *
 * <p>当前实现是「全量扫描 + 内存排序」，适合中小规模数据；规模上来后应替换为
 * 专门的向量索引（HNSW / IVF）或带向量检索的存储。
 */
@Service
public class SearchService {

    private final ProductVectorRepository vectors;
    private final LlmClient llm;

    public SearchService(ProductVectorRepository vectors, LlmClient llm) {
        this.vectors = vectors;
        this.llm = llm;
    }

    public List<SearchHit> search(String query, int topK) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        float[] q = llm.embed(query);
        List<SearchHit> hits = new ArrayList<>();
        for (ProductVector pv : vectors.findAll()) {
            double score = Vectors.cosine(q, pv.getEmbedding());
            hits.add(
                new SearchHit(
                    pv.getProductId(), pv.getTitle(), pv.getCategory(), pv.getPrice(), score));
        }
        hits.sort(Comparator.comparingDouble(SearchHit::score).reversed());
        return hits.stream().limit(Math.max(1, topK)).toList();
    }
}
