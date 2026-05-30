package com.webme.friend;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="friend_requests")
public class FriendRequest{@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
@Column(name="from_user_id",nullable=false)private Long fromUserId;
@Column(name="to_user_id",nullable=false)private Long toUserId;
@Column(name="created_at",nullable=false)private Instant createdAt=Instant.now();
public Long getId(){return id;}public void setId(Long id){this.id=id;}
public Long getFromUserId(){return fromUserId;}public void setFromUserId(Long v){this.fromUserId=v;}
public Long getToUserId(){return toUserId;}public void setToUserId(Long v){this.toUserId=v;}
public Instant getCreatedAt(){return createdAt;}public void setCreatedAt(Instant v){this.createdAt=v;}}
