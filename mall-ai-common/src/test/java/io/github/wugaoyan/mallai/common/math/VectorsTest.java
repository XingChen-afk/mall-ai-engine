package io.github.wugaoyan.mallai.common.math;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class VectorsTest {

    @Test
    void cosineOfIdenticalVectorIsOne() {
        float[] v = {1f, 2f, 3f};
        assertThat(Vectors.cosine(v, v)).isCloseTo(1.0, within(1e-6));
    }

    @Test
    void cosineOfOrthogonalVectorsIsZero() {
        assertThat(Vectors.cosine(new float[] {1f, 0f}, new float[] {0f, 1f}))
            .isCloseTo(0.0, within(1e-6));
    }

    @Test
    void normalizeProducesUnitLength() {
        float[] n = Vectors.normalize(new float[] {3f, 4f});
        assertThat(Vectors.norm(n)).isCloseTo(1.0, within(1e-6));
    }

    @Test
    void zeroVectorCosineIsZero() {
        assertThat(Vectors.cosine(new float[] {0f, 0f}, new float[] {1f, 1f})).isZero();
    }

    @Test
    void mismatchedDimensionsThrow() {
        assertThatThrownBy(() -> Vectors.cosine(new float[] {1f}, new float[] {1f, 2f}))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
