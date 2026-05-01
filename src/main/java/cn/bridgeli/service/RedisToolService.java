package cn.bridgeli.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class RedisToolService {

    private final StringRedisTemplate redisTemplate;

    public RedisToolService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Tool(name = "set", description = "设置 Redis 键值对，可指定过期时间")
    public String setValue(
            @ToolParam(description = "Redis 键名") String key,
            @ToolParam(description = "存储的值") String value,
            @ToolParam(description = "过期时间（秒），不设则永不过期") Integer expireSeconds) {
        if (expireSeconds != null && expireSeconds > 0) {
            redisTemplate.opsForValue().set(key, value, expireSeconds, TimeUnit.SECONDS);
        } else {
            redisTemplate.opsForValue().set(key, value);
        }
        return "OK";
    }

    @Tool(name = "get", description = "获取 Redis 键的值")
    public String getValue(@ToolParam(description = "Redis 键名") String key) {
        String result = redisTemplate.opsForValue().get(key);
        return result != null ? result : "键不存在: " + key;
    }

    @Tool(name = "delete", description = "删除一个或多个 Redis 键")
    public String deleteValue(@ToolParam(description = "要删除的键名列表") List<String> keys) {
        Long count = redisTemplate.delete(keys);
        return "已删除 " + count + " 个键";
    }

    @Tool(name = "keys", description = "扫描匹配模式的 Redis 键")
    public String scanKeys(@ToolParam(description = "匹配模式，如 user:*，默认 *") String pattern) {
        List<String> result = new ArrayList<>();
        try (var cursor = redisTemplate.scan(
                org.springframework.data.redis.core.ScanOptions.scanOptions().match(pattern).count(100).build())) {
            cursor.forEachRemaining(result::add);
        }
        if (result.isEmpty()) {
            return "未找到匹配的键: " + pattern;
        }
        return "找到 " + result.size() + " 个键:\n" + String.join("\n", result);
    }

    @Tool(name = "type", description = "获取 Redis 键的数据类型")
    public String typeKey(@ToolParam(description = "Redis 键名") String key) {
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            return "键不存在: " + key;
        }
        return redisTemplate.type(key).code();
    }

    @Tool(name = "ttl", description = "获取 Redis 键的剩余过期时间（秒），-1 表示永不过期，-2 表示键不存在")
    public String ttlKey(@ToolParam(description = "Redis 键名") String key) {
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        if (ttl == null || ttl == -2) {
            return "键不存在: " + key;
        }
        if (ttl == -1) {
            return "键 " + key + " 永不过期";
        }
        return "键 " + key + " 剩余 " + ttl + " 秒过期";
    }

    @Tool(name = "exists", description = "检查 Redis 键是否存在")
    public String existsKey(@ToolParam(description = "Redis 键名") String key) {
        Boolean exists = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(exists) ? "键存在: " + key : "键不存在: " + key;
    }

    @Tool(name = "incr", description = "将 Redis 键的值递增 1，如果键不存在则初始化为 0 再递增")
    public String incrKey(@ToolParam(description = "Redis 键名") String key) {
        Long result = redisTemplate.opsForValue().increment(key);
        return "键 " + key + " 当前值: " + result;
    }

    @Tool(name = "decr", description = "将 Redis 键的值递减 1，如果键不存在则初始化为 0 再递减")
    public String decrKey(@ToolParam(description = "Redis 键名") String key) {
        Long result = redisTemplate.opsForValue().decrement(key);
        return "键 " + key + " 当前值: " + result;
    }

    @Tool(name = "hset", description = "设置 Redis Hash 字段的值")
    public String hsetValue(
            @ToolParam(description = "Hash 键名") String key,
            @ToolParam(description = "字段名") String field,
            @ToolParam(description = "字段值") String value) {
        redisTemplate.opsForHash().put(key, field, value);
        return "OK";
    }

    @Tool(name = "hmset", description = "批量设置 Redis Hash 多个字段的值")
    public String hmsetValue(
            @ToolParam(description = "Hash 键名") String key,
            @ToolParam(description = "字段和值的映射，如 {\"name\": \"张三\", \"age\": \"30\"}") Map<String, String> fieldValues) {
        redisTemplate.opsForHash().putAll(key, fieldValues);
        return "OK";
    }

    @Tool(name = "hget", description = "获取 Redis Hash 中指定字段的值")
    public String hgetValue(
            @ToolParam(description = "Hash 键名") String key,
            @ToolParam(description = "字段名") String field) {
        Object result = redisTemplate.opsForHash().get(key, field);
        return result != null ? result.toString() : "字段不存在: " + key + " -> " + field;
    }

    @Tool(name = "hgetall", description = "获取 Redis Hash 的所有字段和值")
    public String hgetAll(@ToolParam(description = "Hash 键名") String key) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        if (entries.isEmpty()) {
            return "Hash 不存在或为空: " + key;
        }
        StringBuilder sb = new StringBuilder();
        entries.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\n"));
        return sb.toString();
    }

    @Tool(name = "lpush", description = "从左侧插入值到 Redis List")
    public String lpushValue(
            @ToolParam(description = "List 键名") String key,
            @ToolParam(description = "要插入的值列表") List<String> values) {
        Long count = redisTemplate.opsForList().leftPushAll(key, values);
        return "已插入 " + count + " 个元素";
    }

    @Tool(name = "rpush", description = "从右侧插入值到 Redis List")
    public String rpushValue(
            @ToolParam(description = "List 键名") String key,
            @ToolParam(description = "要插入的值列表") List<String> values) {
        Long count = redisTemplate.opsForList().rightPushAll(key, values);
        return "已插入 " + count + " 个元素";
    }

    @Tool(name = "lrange", description = "获取 Redis List 指定范围的元素")
    public String lrangeValue(
            @ToolParam(description = "List 键名") String key,
            @ToolParam(description = "起始索引，0 为第一个") Integer start,
            @ToolParam(description = "结束索引，-1 为最后一个") Integer end) {
        List<String> result = redisTemplate.opsForList().range(key, start, end);
        if (result == null || result.isEmpty()) {
            return "List 不存在或为空: " + key;
        }
        return "共 " + result.size() + " 个元素:\n" + String.join("\n", result);
    }

    @Tool(name = "llen", description = "获取 Redis List 的长度")
    public String llenKey(@ToolParam(description = "List 键名") String key) {
        Long len = redisTemplate.opsForList().size(key);
        if (len == null || len == 0) {
            return "List 不存在或为空: " + key;
        }
        return "长度: " + len;
    }

    @Tool(name = "sadd", description = "向 Redis Set 添加一个或多个成员")
    public String saddValue(
            @ToolParam(description = "Set 键名") String key,
            @ToolParam(description = "要添加的成员列表") List<String> members) {
        Long count = redisTemplate.opsForSet().add(key, members.toArray(new String[0]));
        return "已添加 " + count + " 个成员";
    }

    @Tool(name = "smembers", description = "获取 Redis Set 的所有成员")
    public String smembersKey(@ToolParam(description = "Set 键名") String key) {
        var members = redisTemplate.opsForSet().members(key);
        if (members == null || members.isEmpty()) {
            return "Set 不存在或为空: " + key;
        }
        return "共 " + members.size() + " 个成员:\n" + String.join("\n", members);
    }

    @Tool(name = "scard", description = "获取 Redis Set 的成员数量")
    public String scardKey(@ToolParam(description = "Set 键名") String key) {
        Long count = redisTemplate.opsForSet().size(key);
        if (count == null || count == 0) {
            return "Set 不存在或为空: " + key;
        }
        return "成员数量: " + count;
    }

    @Tool(name = "sismember", description = "检查成员是否存在于 Redis Set 中")
    public String sismemberKey(
            @ToolParam(description = "Set 键名") String key,
            @ToolParam(description = "要检查的成员") String member) {
        Boolean isMember = redisTemplate.opsForSet().isMember(key, member);
        return Boolean.TRUE.equals(isMember) ? "成员 " + member + " 存在于 Set " + key : "成员 " + member + " 不存在于 Set " + key;
    }

    @Tool(name = "zadd", description = "向 Redis Sorted Set 添加成员及其分数")
    public String zaddValue(
            @ToolParam(description = "Sorted Set 键名") String key,
            @ToolParam(description = "成员") String member,
            @ToolParam(description = "分数，用于排序") Double score) {
        Boolean added = redisTemplate.opsForZSet().add(key, member, score);
        return Boolean.TRUE.equals(added) ? "已添加成员: " + member + "，分数: " + score : "成员已存在，分数已更新: " + member;
    }

    @Tool(name = "zrange", description = "获取 Redis Sorted Set 指定排名范围的成员（按分数从小到大）")
    public String zrangeValue(
            @ToolParam(description = "Sorted Set 键名") String key,
            @ToolParam(description = "起始排名，0 为最小") Integer start,
            @ToolParam(description = "结束排名，-1 为最大") Integer end) {
        var members = redisTemplate.opsForZSet().range(key, start, end);
        if (members == null || members.isEmpty()) {
            return "Sorted Set 不存在或为空: " + key;
        }
        return "共 " + members.size() + " 个成员:\n" + String.join("\n", members);
    }

    @Tool(name = "zcard", description = "获取 Redis Sorted Set 的成员数量")
    public String zcardKey(@ToolParam(description = "Sorted Set 键名") String key) {
        Long count = redisTemplate.opsForZSet().size(key);
        if (count == null || count == 0) {
            return "Sorted Set 不存在或为空: " + key;
        }
        return "成员数量: " + count;
    }
}