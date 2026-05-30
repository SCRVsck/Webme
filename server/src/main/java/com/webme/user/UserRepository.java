package com.webme.user;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query(
            "select u from User u where lower(u.username) like lower(concat('%', concat(:kw, '%'))) "
                    + "and u.id <> :excludeId")
    Page<User> searchByUsernameFragment(
            @Param("kw") String keyword,
            @Param("excludeId") Long excludeUserId,
            Pageable pageable);

    @Query(
            value = "SELECT DATE(created_at) AS d, COUNT(*) AS c FROM users WHERE created_at >= :since "
                    + "GROUP BY DATE(created_at) ORDER BY d",
            nativeQuery = true)
    List<Object[]> aggregateUserRegistrationsByDay(@Param("since") Timestamp since);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByRole(Role role);

    long countByRole(Role role);
}
