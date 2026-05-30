package com.webme.friend;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="friend_links")
public class FriendLink{@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
@Column(name="owner_user_id",nullable=false)private Long ownerUserId;
@Column(name="peer_user_id",nullable=false)private Long peerUserId;
@Column(name="created_at",nullable=false)private Instant createdAt=Instant.now();
public Long getId(){return id;}public void setId(Long id){this.id=id;}
public Long getOwnerUserId(){return ownerUserId;}public void setOwnerUserId(Long v){this.ownerUserId=v;}
public Long getPeerUserId(){return peerUserId;}public void setPeerUserId(Long v){this.peerUserId=v;}
public Instant getCreatedAt(){return createdAt;}public void setCreatedAt(Instant v){this.createdAt=v;}}
