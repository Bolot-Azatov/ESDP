package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.VideoPosition;

import java.util.Optional;

public interface VideoPositionRepository extends JpaRepository<VideoPosition, Long> {

    Optional<VideoPosition> findByUserIdAndModuleItemId(Long userId, Long moduleItemId);

    @Modifying
    @Query(value = """
            INSERT INTO video_positions
                (user_id, module_item_id, position_seconds, created_at, updated_at)
            VALUES
                (:userId, :itemId, :seconds, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            ON CONFLICT (user_id, module_item_id)
            DO UPDATE SET
                position_seconds = EXCLUDED.position_seconds,
                updated_at = CURRENT_TIMESTAMP
            """, nativeQuery = true)
    int upsertPosition(
            @Param("userId") Long userId,
            @Param("itemId") Long itemId,
            @Param("seconds") int seconds
    );
}