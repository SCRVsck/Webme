package com.webme.group;
import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.jpa.repository.Query;import org.springframework.data.repository.query.Param;import java.util.List;
public interface GroupRepository extends JpaRepository<Group,Long>{
@Query("SELECT g FROM Group g JOIN GroupMember gm ON g.id=gm.groupId WHERE gm.userId=:uid AND (g.name LIKE %:kw% OR :kw='')")
List<Group> findByMemberUserId(@Param("uid")Long userId,@Param("kw")String keyword);
boolean existsByName(String name);}
