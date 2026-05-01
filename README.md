# Redis MCP Server

基于 Spring Boot + Spring AI 的 Redis MCP Server，通过 Streamable HTTP 传输协议对外提供 Redis 操作工具。

## 前置条件

- JDK 17+
- Maven 3.6+
- Redis 服务

## 构建

```bash
mvn clean package
```

## 运行

```bash
java -jar target/mcp-server-redis-1.0.0.jar
```

可通过环境变量或启动参数覆盖 Redis 连接配置：

```bash
java -jar target/mcp-server-redis-1.0.0.jar --spring.data.redis.host=10.0.0.1 --spring.data.redis.port=6380
```

## MCP 传输方式

使用 Streamable HTTP 协议，端点路径为 `/api/mcp`。

与旧版 SSE 传输的区别：
- 单一 HTTP 端点，无需维护 SSE 长连接
- 无通知场景直接返回 JSON 响应
- 更简洁、更易部署

## MCP 客户端配置

### Claude Code

```json
{
  "mcpServers": {
    "redis": {
      "type": "http",
      "url": "http://localhost:8090/api/mcp"
    }
  }
}
```

### Qwen Code

```json
{
  "mcpServers": {
    "redis": {
      "httpUrl": "http://localhost:8090/api/mcp"
    }
  }
}
```

## 工具列表

| 工具 | 说明 |
|---|---|
| `set` | 设置键值对，可指定过期时间 |
| `get` | 获取键的值 |
| `delete` | 删除一个或多个键 |
| `keys` | 扫描匹配模式的键（使用 SCAN，不阻塞） |
| `type` | 获取键的数据类型 |
| `ttl` | 获取键的剩余过期时间 |
| `exists` | 检查键是否存在 |
| `incr` | 递增键的值（原子操作） |
| `decr` | 递减键的值（原子操作） |
| `hset` | 设置 Hash 单个字段值 |
| `hmset` | 批量设置 Hash 多个字段值 |
| `hget` | 获取 Hash 字段值 |
| `hgetall` | 获取 Hash 所有字段和值 |
| `lpush` | 从左侧插入 List 值 |
| `rpush` | 从右侧插入 List 值 |
| `lrange` | 获取 List 指定范围元素 |
| `llen` | 获取 List 长度 |
| `sadd` | 向 Set 添加成员 |
| `smembers` | 获取 Set 所有成员 |
| `scard` | 获取 Set 成员数量 |
| `sismember` | 检查成员是否在 Set 中 |
| `zadd` | 向 Sorted Set 添加成员及分数 |
| `zrange` | 获取 Sorted Set 指定排名范围的成员 |
| `zcard` | 获取 Sorted Set 成员数量 |

## 技术栈

- Spring Boot 3.4.7
- Spring AI 1.1.4 (MCP Server WebMVC)
- Spring Data Redis (Lettuce)