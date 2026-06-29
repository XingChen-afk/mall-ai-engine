package io.github.wugaoyan.mallai.common.math;

/**
 * 稠密向量的基础运算。语义搜索与推荐的相似度计算都依赖这里的余弦相似度。
 */
public final class Vectors {

    private Vectors() {
    }

    /** 点积。 */
    public static double dot(float[] a, float[] b) {
        checkSameLength(a, b);
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            sum += (double) a[i] * b[i];
        }
        return sum;
    }

    /** L2 范数（模长）。 */
    public static double norm(float[] v) {
        double sum = 0.0;
        for (float x : v) {
            sum += (double) x * x;
        }
        return Math.sqrt(sum);
    }

    /** 返回 L2 归一化后的新向量；零向量原样返回副本。 */
    public static float[] normalize(float[] v) {
        double n = norm(v);
        if (n == 0.0) {
            return v.clone();
        }
        float[] out = new float[v.length];
        for (int i = 0; i < v.length; i++) {
            out[i] = (float) (v[i] / n);
        }
        return out;
    }

    /** 余弦相似度，取值 [-1, 1]；任一为零向量时返回 0。 */
    public static double cosine(float[] a, float[] b) {
        checkSameLength(a, b);
        double na = norm(a);
        double nb = norm(b);
        if (na == 0.0 || nb == 0.0) {
            return 0.0;
        }
        return dot(a, b) / (na * nb);
    }

    private static void checkSameLength(float[] a, float[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("向量维度不一致: " + a.length + " vs " + b.length);
        }
    }
}
