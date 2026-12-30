package com.tweetarchive.main.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.tweetarchive.main.model.CollectionLike;

public interface CollectionLikeRepository extends JpaRepository<CollectionLike, Long> {

    boolean existsByUserIdAndCollectionId(Long userId, Long collectionId);

    void deleteByUserIdAndCollectionId(Long userId, Long collectionId);

    long countByCollectionId(Long collectionId);

    List<CollectionLike> findByUserId(Long userId);

    @Query("SELECT cl.collection.id FROM CollectionLike cl WHERE cl.user.id = :userId ORDER BY cl.createdAt DESC")
    List<Long> findCollectionIdsByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    void deleteByCollectionId(Long collectionId);
}