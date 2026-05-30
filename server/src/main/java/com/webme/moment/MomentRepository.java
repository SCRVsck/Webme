package com.webme.moment;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MomentRepository extends JpaRepository<Moment, Long> {

    List<Moment> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Moment> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
