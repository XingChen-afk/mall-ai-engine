package io.github.wugaoyan.mallai.recommend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import io.github.wugaoyan.mallai.recommend.model.UserEvent;

public interface BehaviorRepository extends MongoRepository<UserEvent, String> {

    /** 取某用户最近的行为，作为兴趣画像的输入。 */
    List<UserEvent> findTop20ByUserIdOrderByTsDesc(String userId);
}
