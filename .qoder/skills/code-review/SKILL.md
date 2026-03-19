---
name: code-review
description: 审查 Java 代码的逻辑正确性和安全性。用于审查 pull request、代码变更、或用户请求代码审查时。重点关注边界条件、异常处理、SQL/ES 注入、XSS、敏感信息泄露等问题。
---

# 代码审查

## 审查范围

本 Skill 针对本项目的 Java 代码进行审查，重点关注：
- **逻辑正确性**：边界条件、异常处理、空指针防护
- **安全性**：注入攻击、敏感信息泄露、输入验证

## 审查清单

### 逻辑正确性

- [ ] 空指针防护：参数是否可能为 null？是否有 Optional 处理？
- [ ] 边界条件：集合是否可能为空？数组越界风险？
- [ ] 异常处理：是否捕获了正确的异常？异常信息是否清晰？
- [ ] 资源释放：流、连接是否正确关闭？(try-with-resources)
- [ ] 并发安全：共享状态是否有同步机制？

### 安全性

- [ ] 输入验证：用户输入是否经过校验和清理？
- [ ] 注入风险：
  - Elasticsearch 查询：避免直接拼接用户输入到查询语句
  - 使用参数化查询或 QueryBuilder
- [ ] 敏感信息：
  - 日志中不应包含密码、token、个人数据
  - 异常信息不应暴露系统内部结构
- [ ] 权限控制：敏感操作是否有权限检查？

## 项目代码规范

基于项目现有代码风格：

```java
// 1. 使用 Lombok 注解
@Slf4j
@Service
@RequiredArgsConstructor
public class ExampleService {
    private final Dependency dependency;
}

// 2. 日志记录关键操作
log.debug("Processing request: {}", request);
log.error("Operation failed: {}", e.getMessage(), e);

// 3. 使用自定义异常包装底层异常
throw new SearchException("Operation failed", e);

// 4. 使用 Builder 模式构建响应
return Response.builder()
    .data(result)
    .build();
```

## 反馈格式

按严重程度分类：

| 级别 | 说明 | 示例 |
|------|------|------|
| 🔴 Critical | 必须修复，存在安全漏洞或严重 bug | SQL/ES 注入风险 |
| 🟡 Warning | 建议修复，可能导致运行时错误 | 缺少空指针检查 |
| 🟢 Suggestion | 可选改进，提升代码质量 | 命名可更清晰 |

## 审查输出模板

```markdown
## 代码审查报告

### 🔴 Critical Issues
- **文件**: `path/to/File.java:行号`
- **问题**: 描述问题
- **建议**: 修复建议

### 🟡 Warnings
- **文件**: `path/to/File.java:行号`
- **问题**: 描述问题
- **建议**: 修复建议

### 🟢 Suggestions
- 改进建议

### ✅ 做得好的地方
- 值得肯定的代码实践
```

## 常见问题速查

### Elasticsearch 注入风险

```java
// ❌ 危险：直接拼接用户输入
String query = "{\"match\": {\"title\": \"" + userInput + "\"}}";

// ✅ 安全：使用 QueryBuilder
Query query = Query.of(q -> q
    .match(m -> m
        .field("title")
        .query(userInput)
    )
);
```

### 空指针防护

```java
// ❌ 可能 NPE
if (list.size() > 0) { }

// ✅ 安全
if (list != null && !list.isEmpty()) { }

// ✅ 更好：使用集合工具类
if (CollectionUtils.isNotEmpty(list)) { }
```

### 日志安全

```java
// ❌ 泄露敏感信息
log.info("User login: {} with password: {}", username, password);

// ✅ 安全
log.info("User login: {}", username);
```
