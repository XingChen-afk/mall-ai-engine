package io.github.wugaoyan.mallai.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class ApiResponseTest {

    @Test
    void okWrapsDataWithZeroCode() {
        ApiResponse<String> resp = ApiResponse.ok("hi");
        assertThat(resp.code()).isZero();
        assertThat(resp.message()).isEqualTo("ok");
        assertThat(resp.data()).isEqualTo("hi");
    }

    @Test
    void errorCarriesCodeAndNullData() {
        ApiResponse<Object> resp = ApiResponse.error(1001, "大模型不可用");
        assertThat(resp.code()).isEqualTo(1001);
        assertThat(resp.data()).isNull();
    }

    @Test
    void pageResultOfAndEmpty() {
        PageResult<String> page = PageResult.of(List.of("a", "b"), 2, 1, 10);
        assertThat(page.items()).hasSize(2);
        assertThat(page.total()).isEqualTo(2);

        PageResult<String> empty = PageResult.empty(1, 10);
        assertThat(empty.items()).isEmpty();
        assertThat(empty.total()).isZero();
    }
}
