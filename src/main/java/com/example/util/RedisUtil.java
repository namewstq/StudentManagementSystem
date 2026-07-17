package com.example.util;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Redis工具类
 * 支持Redis降级到内存存储
 */
public class RedisUtil {
    private static JedisPool jedisPool;
    private static boolean redisAvailable = false;
    
    // 内存存储降级方案
    private static final ConcurrentHashMap<String, String> memoryStore = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> expireTimes = new ConcurrentHashMap<>();

    static {
        // 初始化Redis连接池
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(50);
        poolConfig.setMaxIdle(10);
        poolConfig.setMinIdle(5);
        poolConfig.setMaxWaitMillis(3000);
        
        // Redis服务器地址（根据实际情况修改）
        String redisHost = "localhost";
        int redisPort = 6379;
        
        try {
            jedisPool = new JedisPool(poolConfig, redisHost, redisPort, 2000);
            // 测试连接
            try (Jedis testJedis = jedisPool.getResource()) {
                testJedis.ping();
                redisAvailable = true;
                System.out.println("✅ Redis连接成功");
            }
        } catch (Exception e) {
            System.err.println("⚠️  Redis连接失败，将使用内存缓存: " + e.getMessage());
            redisAvailable = false;
        }
    }

    /**
     * 获取Jedis连接
     */
    public static Jedis getJedis() {
        if (jedisPool != null) {
            return jedisPool.getResource();
        }
        return null;
    }

    /**
     * 关闭Jedis连接
     */
    public static void close(Jedis jedis) {
        if (jedis != null) {
            jedis.close();
        }
    }

    /**
     * 设置字符串值
     */
    public static void set(String key, String value) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    jedis.set(key, value);
                }
            } finally {
                close(jedis);
            }
        } else {
            memoryStore.put(key, value);
        }
    }

    /**
     * 设置字符串值并指定过期时间（秒）
     */
    public static void setex(String key, int seconds, String value) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    jedis.setex(key, seconds, value);
                }
            } finally {
                close(jedis);
            }
        } else {
            memoryStore.put(key, value);
            expireTimes.put(key, System.currentTimeMillis() + seconds * 1000L);
        }
    }

    /**
     * 获取字符串值
     */
    public static String get(String key) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    return jedis.get(key);
                }
            } finally {
                close(jedis);
            }
        } else {
            // 检查是否过期
            Long expireTime = expireTimes.get(key);
            if (expireTime != null && System.currentTimeMillis() > expireTime) {
                memoryStore.remove(key);
                expireTimes.remove(key);
                return null;
            }
            return memoryStore.get(key);
        }
        return null;
    }

    /**
     * 删除键
     */
    public static void del(String key) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    jedis.del(key);
                }
            } finally {
                close(jedis);
            }
        } else {
            memoryStore.remove(key);
            expireTimes.remove(key);
        }
    }

    /**
     * 检查键是否存在
     */
    public static boolean exists(String key) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    return jedis.exists(key);
                }
            } finally {
                close(jedis);
            }
        } else {
            // 检查是否过期
            Long expireTime = expireTimes.get(key);
            if (expireTime != null && System.currentTimeMillis() > expireTime) {
                memoryStore.remove(key);
                expireTimes.remove(key);
                return false;
            }
            return memoryStore.containsKey(key);
        }
        return false;
    }

    /**
     * 递增
     */
    public static long incr(String key) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    return jedis.incr(key);
                }
            } finally {
                close(jedis);
            }
        } else {
            String value = memoryStore.get(key);
            long newValue = (value == null) ? 1 : Long.parseLong(value) + 1;
            memoryStore.put(key, String.valueOf(newValue));
            return newValue;
        }
        return 0;
    }

    /**
     * 递减
     */
    public static long decr(String key) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    return jedis.decr(key);
                }
            } finally {
                close(jedis);
            }
        } else {
            String value = memoryStore.get(key);
            long newValue = (value == null) ? -1 : Long.parseLong(value) - 1;
            memoryStore.put(key, String.valueOf(newValue));
            return newValue;
        }
        return 0;
    }

    /**
     * 设置哈希值
     */
    public static void hset(String key, String field, String value) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    jedis.hset(key, field, value);
                }
            } finally {
                close(jedis);
            }
        } else {
            memoryStore.put(key + ":" + field, value);
        }
    }

    /**
     * 获取哈希值
     */
    public static String hget(String key, String field) {
        if (redisAvailable) {
            Jedis jedis = null;
            try {
                jedis = getJedis();
                if (jedis != null) {
                    return jedis.hget(key, field);
                }
            } finally {
                close(jedis);
            }
        } else {
            return memoryStore.get(key + ":" + field);
        }
        return null;
    }
}
