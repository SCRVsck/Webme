package com.webme.group;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;import java.util.Optional;
public interface GroupMemberRepository extends JpaRepository<GroupMember,Long>{
List<GroupMember> findByGroupId(Long groupId);
Optional<GroupMember> findByGroupIdAndUserId(Long groupId,Long userId);
boolean existsByGroupIdAndUserId(Long groupId,Long userId);
long countByGroupId(Long groupId);
long countByUserId(Long userId);}
