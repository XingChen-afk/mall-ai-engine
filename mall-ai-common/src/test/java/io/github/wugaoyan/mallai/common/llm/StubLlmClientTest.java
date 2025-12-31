package io.github.wugaoyan.mallai.common.llm;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.wugaoyan.mallai.common.math.Vectors;

class StubLlmClientTest {

    private final StubLlmClient client = new StubLlmClient(128);

    @Test
    void sameTextProducesSameVector() {
        float[] a = client.embed("无线蓝牙耳机 主动降噪");
        float[] b = client.embed("无线蓝牙耳机 主动降噪");
        assertThat(a).isEqualTo(b);
    }

    @Test
    void embeddingIsUnitLength() {
        float[] v = client.embed("北欧风实木餐桌");
        assertThat(Vectors.norm(v)).isCloseTo(1.0, org.assertj.core.api.Assertions.within(1e-5));
    }

    @Test
    void similarTextsAreCloserThanUnrelatedOnes() {
        float[] headphone = client.embed("无线蓝牙耳机 主动降噪");
        float[] headphone2 = client.embed("蓝牙无线耳机 降噪");
        float[] table = client.embed("北欧风实木餐桌 学习桌");
        assertThat(Vectors.cosine(headphone, headphone2))
            .isGreaterThan(Vectors.cosine(headphone, table));
    }

    @Test
    void chatIsDeterministicAndEchoesQuery() {
        List<ChatMessage> msgs =
            List.of(ChatMessage.system("你是电商客服"), ChatMessage.user("耳机怎么选"));
        String first = client.chat(msgs);
        String second = client.chat(msgs);
        assertThat(first).isEqualTo(second).contains("耳机怎么选");
    }

    @Test
    void providerIsStub() {
        assertThat(client.provider()).isEqualTo("stub");
    }
}
