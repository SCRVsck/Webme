package com.webme.group;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="chat_group_members")
public class GroupMember{@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
@Column(name="group_id",nullable=false)private Long groupId;
@Column(name="user_id",nullable=false)private Long userId;
@Enumerated(EnumType.STRING)@Column(nullable=false,length=20)private GroupMemberRole role;
@Column(name="joined_at",nullable=false)private Instant joinedAt=Instant.now();
public Long getId(){return id;}public void setId(Long id){this.id=id;}
public Long getGroupId(){return groupId;}public void setGroupId(Long v){this.groupId=v;}
public Long getUserId(){return userId;}public void setUserId(Long v){this.userId=v;}
public GroupMemberRole getRole(){return role;}public void setRole(GroupMemberRole v){this.role=v;}
public Instant getJoinedAt(){return joinedAt;}public void setJoinedAt(Instant v){this.joinedAt=v;}}
