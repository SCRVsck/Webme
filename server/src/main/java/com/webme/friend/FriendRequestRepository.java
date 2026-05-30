package com.webme.friend;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;import java.util.Optional;
public interface FriendRequestRepository extends JpaRepository<FriendRequest,Long>{
List<FriendRequest> findByToUserId(Long toUserId);
Optional<FriendRequest> findByFromUserIdAndToUserId(Long from,Long to);
boolean existsByFromUserIdAndToUserId(Long from,Long to);}
