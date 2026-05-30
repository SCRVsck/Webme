package com.webme.typing;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
public class TypingService{
private static final String PREFIX="typing:";
private static final Duration TTL=Duration.ofSeconds(3);
private final StringRedisTemplate redis;
public TypingService(StringRedisTemplate r){this.redis=r;}

public void setTyping(String chatType,Long chatId,Long userId){
redis.opsForValue().set(PREFIX+chatType+":"+chatId+":"+userId,"1",TTL);}}