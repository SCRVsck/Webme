package com.webme.moment;
import java.util.Optional;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MomentLikeRepository extends JpaRepository<MomentLike, Long> {

    List<MomentLike> findByMomentId(Long momentId);

    boolean existsByMomentIdAndUserId(Long momentId, Long userId);
    Optional<MomentLike> findByMomentIdAndUserId(Long momentId, Long userId);

    long countByMomentId(Long momentId);
}
