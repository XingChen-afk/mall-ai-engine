package io.github.wugaoyan.mallai.common.llm;

import java.util.ArrayList;
import java.util.List;

import io.github.wugaoyan.mallai.common.math.Vectors;

/**
 * 离线确定性实现：不依赖任何外部服务，让推荐 / 语义搜索 / 客服的链路在无 key 环境也能跑通
 * （本地开发、演示、CI 都依赖它）。线上通过 {@code mall.ai.llm.provider} 切换到真实大模型。
 *
 * <ul>
 *   <li>embed：把文本按字符散列到固定维度并 L2 归一化，保证「同文本同向量、近文本近向量」。</li>
 *   <li>chat：结合检索到的上下文与最后一条用户消息，拼出可读的回复。</li>
 * </ul>
 */
public class StubLlmClient implements LlmClient {

    private final int dim;

    public StubLlmClient(int dim) {
        this.dim = Math.max(8, dim);
    }

    @Override
    public List<float[]> embed(List<String> inputs) {
        List<float[]> out = new ArrayList<>(inputs.size());
        for (String text : inputs) {
            out.add(embedOne(text));
        }
        return out;
    }

    private float[] embedOne(String text) {
        float[] v = new float[dim];
        if (text == null || text.isBlank()) {
            return v;
        }
        String normalized = text.toLowerCase();
        int prev = 0;
        for (int i = 0; i < normalized.length(); i++) {
            int c = normalized.charAt(i);
            // 单字符维度
            v[Math.floorMod(mix(c), dim)] += 1.0f;
            // bigram 维度，捕捉一点局部顺序信息
            v[Math.floorMod(mix(prev * 131 + c + 7), dim)] += 0.5f;
            prev = c;
        }
        return Vectors.normalize(v);
    }

    /** 一个简单的整数散列（fmix32 风格），让不同字符尽量打散到不同桶。 */
    private static int mix(int x) {
        x ^= (x >>> 16);
        x *= 0x7feb352d;
        x ^= (x >>> 15);
        x *= 0x846ca68b;
        x ^= (x >>> 16);
        return x;
    }

    @Override
    public String chat(List<ChatMessage> messages) {
        String lastUser = "";
        for (int i = messages.size() - 1; i >= 0; i--) {
            if ("user".equals(messages.get(i).role())) {
                lastUser = messages.get(i).content();
                break;
            }
        }
        boolean hasContext = messages.stream()
            .anyMatch(m -> "system".equals(m.role())
                && m.content() != null
                && m.content().contains("商品"));
        StringBuilder sb = new StringBuilder("【离线助手】");
        if (hasContext) {
            sb.append("根据已检索到的商品资料，");
        }
        sb.append("关于「").append(lastUser.strip()).append("」，")
            .append("建议先明确预算与核心使用场景，再对比候选商品的关键参数。")
            .append("（当前为离线 stub 回复，配置真实大模型后会给出更具体的答案。）");
        return sb.toString();
    }

    @Override
    public String provider() {
        return "stub";
    }
}
