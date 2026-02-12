package io.github.wugaoyan.mallai.recommend.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 用户行为事件：浏览 / 点击 / 加购 / 购买，存放于 {@code user_events} 集合。 */
@Document(collection = "user_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEvent {

    @Id
    private String id;

    private String userId;

    private String productId;

    private String title;

    private String category;

    /** view / click / cart / purchase。 */
    private String type;

    private Instant ts;
}
