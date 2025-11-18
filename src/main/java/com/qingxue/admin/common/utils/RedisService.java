package com.qingxue.admin.common.utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;
@Component
public class RedisService {
    @Autowired private StringRedisTemplate redis;
    public void set(String k,String v,long ttlMillis){ redis.opsForValue().set(k,v,ttlMillis, TimeUnit.MILLISECONDS); }
    public String get(String k){ return redis.opsForValue().get(k); }
    public void del(String k){ redis.delete(k); }
}
