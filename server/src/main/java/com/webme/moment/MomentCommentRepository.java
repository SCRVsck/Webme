package com.webme.moment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MomentCommentRepository extends JpaRepository<MomentComment, Long> {

    List<MomentComment> findByMomentIdOrderByCreatedAtAsc(Long momentId);
    List<MomentComment> findByMomentId(Long momentId);

    long countByMomentId(Long momentId);
}
