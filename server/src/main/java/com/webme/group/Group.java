package com.webme.group;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="chat_groups")
public class Group{@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
@Column(nullable=false,unique=true,length=100)private String name;
@Column(name="owner_id")private Long ownerId;
@Column(name="avatar_url",length=500)private String avatarUrl;
@Column(length=500)private String description;
@Column(name="created_at",nullable=false)private Instant createdAt=Instant.now();
public Long getId(){return id;}public void setId(Long id){this.id=id;}
public String getName(){return name;}public void setName(String v){this.name=v;}
public Long getOwnerId(){return ownerId;}public void setOwnerId(Long v){this.ownerId=v;}
public String getAvatarUrl(){return avatarUrl;}public void setAvatarUrl(String v){this.avatarUrl=v;}
public String getDescription(){return description;}public void setDescription(String v){this.description=v;}
public Instant getCreatedAt(){return createdAt;}public void setCreatedAt(Instant v){this.createdAt=v;}}
