# 项目完成总结

## 项目状态：已完成并可提交

**项目**: Reading List Manager — Kotlin 命令行阅读列表管理工具
**作者**: Wang Chenxu (202583930022)

## 已完成的工作

### 1. 项目基础架构
- Gradle 9.6.1 wrapper（wrapper jar 已提交，依赖版本固定）
- Kotlin 2.0.0 + JVM 17
- Detekt + Ktlint 静态分析、JaCoCo 覆盖率、Shadow 打包

### 2. Domain Model（分支 `feature/domain-model`）
- `Book`、`Category`、`ReadingList`、`BookStatus`、`Result`、异常层次
- **MutableMap<Long, Book>**：以 ISBN 为键，O(1) 查找并按键天然去重
- **TreeMap（sortedMapOf）<String, Category>**：分类按名称字母排序

### 3. Persistence Layer（分支 `feature/persistence`）
- `FileStorage`：原子写入（临时文件 + 重命名）、自动备份、损坏恢复
- `ReadingListRepository` 接口与 `FileBasedReadingListRepository` 文件实现
- JSON 序列化

### 4. CLI Interface（分支 `feature/cli-interface`，PR #4）
- `ReadingListService` 业务协调层
- Clikt 基础命令：`book add/list/remove/update`、`category add/list`、`stats`
- `book update` 支持 `--status`、`--rating` 两个选项

### 5. Book Category Actions（分支 `feature/book-category-actions`，PR #5）
- `book move`：书籍在分类之间移动
- `category remove`：删除分类，内部书籍回退到默认分类
- `book list --status`：按阅读状态筛选书籍

### 6. CLI Error Handling（分支 `fix/cli-error-handling`，PR #6）
- 接入 `book search` 命令（按标题/作者不区分大小写检索）
- `book update` 增加 `--notes` 选项
- 校验失败与持久化失败统一以 `Result.Failure` 返回，不再静默吞错
- 书籍改为按 ISBN 键索引（`MutableMap`），精简未使用的异常类

### 7. Update Option Guard（分支 `fix/update-empty-option`，PR #7）
- `book update` 未提供任何更新选项（`--status`/`--rating`/`--notes`）时抛出用法错误，不再静默无响应
- 在构建配置中注明 JaCoCo 80% 质量门槛作用于指令覆盖率（instruction）

## 项目统计（实测）

| 指标 | 数量 |
|------|------|
| 源代码 | 13 个 Kotlin 文件，1159 行 |
| 测试代码 | 8 个 Kotlin 文件，1673 行 |
| 总测试数 | 130 个，100% 通过 |
| 行覆盖率（JaCoCo） | 87.9% |
| 分支覆盖率 | 78.5% |
| 指令覆盖率 | 88.3% |
| 特性分支 | 4 个（另有 2 个修复分支） |
| 静态分析 | Detekt 0 findings，Ktlint 0 violations |

### 测试分布

| 测试类 | 用例数 |
|--------|--------|
| BookTest | 15 |
| CategoryTest | 10 |
| ReadingListTest | 28 |
| ResultTest | 17 |
| FileStorageTest | 9 |
| ReadingListRepositoryTest | 9 |
| ReadingListServiceTest | 26 |
| CliCommandsTest | 16 |

## Git 分支结构

```
master (初始脚手架)
  └─ develop
       ├─ PR #2  feature/domain-model
       ├─ PR #3  feature/persistence
       ├─ PR #4  feature/cli-interface
       ├─ PR #5  feature/book-category-actions
       ├─ PR #6  fix/cli-error-handling
       └─ PR #7  fix/update-empty-option
```

4 个特性分支与 2 个修复分支分别通过 GitHub Pull Request 合并进入 `develop`（PR #2–#7），保留每次变更的集成历史。

## 核心技术亮点

- **数据结构**：`MutableMap<Long, Book>` 按 ISBN 键值索引，支持高效查找与去重；`TreeMap` 分类有序存储
- **设计模式**：Repository 模式、Result 类型错误处理、Service 分层；预期业务错误走 `Result.Failure`，异常层次仅在持久化边界保留 `PersistenceException`
- **数据完整性**：原子写入、自动备份、损坏文件恢复
- **工程实践**：单元测试覆盖 domain / persistence / service / CLI 解析；静态分析零未决问题

## 提交要点

- 按 Conventional Commits 规范组织的提交历史
- README、BRANCHING、DEPLOYMENT 文档齐全
- 干净克隆可 `clean build` 通过

## 说明

持久化层使用了两处 `@Suppress("TooGenericExceptionCaught")`：在持久化边界统一捕获 IO 与序列化异常，包装为类型化的 `PersistenceException` / `Result.Failure`，避免底层异常穿透到 CLI 层；除此之外未使用其他静态分析抑制。
