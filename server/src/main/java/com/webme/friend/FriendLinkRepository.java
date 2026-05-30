package com.webme.friend;
import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.jpa.repository.Query;import org.springframework.data.repository.query.Param;import java.util.List;
public interface FriendLinkRepository extends JpaRepository<FriendLink,Long>{
boolean existsByOwnerUserIdAndPeerUserId(Long owner,Long peer);
List<FriendLink> findByOwnerUserId(Long ownerUserId);
@Query("SELECT COUNT(f) FROM FriendLink f WHERE f.ownerUserId=:uid")
long countByOwnerUserId(@Param("uid")Long uid);}
