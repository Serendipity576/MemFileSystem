# 系统架构设计文档

## 1. 小组信息

- Gradescope 账号 name：TODO
- Gradescope 账号邮箱：TODO
- 组员：
  - TODO，TODO
  - TODO，TODO

## 2. 系统目标与范围

本系统实现一个运行在内存中的简化文件系统。程序从标准输入读取命令，维护一棵以 `/` 为根的节点结构，并按命令输出查询结果。第二次迭代支持的命令包括 `MKDIR`、`TOUCH`、`LS`、`INFO`、`FIND`、`RM` 和 `LINK`。

系统支持三类节点：文件、目录和链接。文件保存名称与大小；目录保存子目录项；链接保存名称并指向一个已经存在的底层节点。所有输入路径在执行命令前都经过规范化，支持冗余 `/`、`.`、`..` 和非根路径尾部 `/`。非法命令、非法参数、路径不存在或失败操作统一忽略，不输出错误信息。

本次迭代新增和强化的能力包括：链接节点、通过链接访问目录、目录大小统计去重、递归搜索、删除规则、文件/目录/链接之间的覆盖语义，以及按 task 选择测试用例。

## 3. 核心架构

系统按职责拆分为输入分发、路径工具、文件系统核心逻辑和节点模型四部分。

- `Main`：程序入口，创建 `MemFs` 和 `CliParsers`。
- `cli.CliParsers`：读取标准输入，拆分命令参数，分发到 `MemFs`；同时负责打印 `LS`、`INFO`、`FIND` 的结果。命令异常在此处捕获并忽略。
- `util.PathUtil`：负责路径规范化，以及计算父路径和文件名。
- `core.MemFs`：内存文件系统门面，持有根目录，负责命令语义、路径解析、链接跟随、查找、删除和创建。
- `model.Node`：节点抽象接口，定义名称、路径、类型和大小计算。
- `model.FileNode`：文件节点，保存文件大小。
- `model.DirectoryNode`：目录节点，使用映射保存直接子节点。
- `model.LinkNode`：链接节点，保存目标 `Node` 引用。
- `model.SizeContext`：一次 `INFO` 统计中的访问上下文，用于避免链接造成重复计数。

```mermaid
classDiagram
    class Main
    class CliParsers {
        -MemFs fs
        +run()
        +parseLine(line)
    }
    class MemFs {
        -DirectoryNode root
        +mkdir(path)
        +touch(path, size)
        +ls(path)
        +info(path)
        +find(path, name)
        +rm(path)
        +link(srcPath, dstPath)
    }
    class PathUtil {
        +normalize(path)
        +parentPath(path)
        +fileName(path)
    }
    class Node {
        <<interface>>
        +name()
        +path()
        +type()
        +size(ctx)
    }
    class AbstractNode {
        -String name
        -DirectoryNode parent
    }
    class FileNode {
        -long size
    }
    class DirectoryNode {
        -Map~String, Node~ children
        +child(name)
        +putChild(child)
        +removeChild(name)
    }
    class LinkNode {
        -Node target
        +target()
    }
    class SizeContext {
        -Set~Node~ visited
        +visit(node)
    }

    Main --> CliParsers
    CliParsers --> MemFs
    MemFs --> PathUtil
    MemFs --> DirectoryNode
    MemFs --> LinkNode
    AbstractNode ..|> Node
    FileNode --|> AbstractNode
    DirectoryNode --|> AbstractNode
    LinkNode --|> AbstractNode
    DirectoryNode o--> Node
    LinkNode --> Node
    SizeContext --> Node
```

## 4. 关键数据结构

内存文件系统只有一个根目录，保存在 `MemFs.root` 中。根目录是一个 `DirectoryNode`，名称为 `/`，父节点为 `null`。

目录节点使用 `LinkedHashMap<String, Node>` 保存直接子节点，键是目录项名称，值是该目录项指向的节点对象。`putChild` 用相同名称的新节点覆盖旧目录项，因此可以实现文件、目录、链接之间互相替换的语义。`children()` 返回当前子节点快照，供 `LS`、`INFO`、`FIND`、`RM` 使用。

文件节点在 `FileNode.size` 字段中保存创建或覆盖时给定的大小。大小必须为非负数，非法大小会抛出异常并由命令层忽略。

链接节点在 `LinkNode.target` 中保存对目标节点对象的引用。链接不是复制目标，而是共享底层节点。因此，多个目录项可以间接指向同一个文件或目录对象。链接节点自身也有独立名称和父目录，这使得 `/copy` 这种链接到文件的目录项在 `LS /copy` 时可以输出链接自身名称。

当前实现没有为节点分配显式唯一 ID，而是使用 Java 对象身份表示底层节点身份。`SizeContext` 和 `FIND` 的目录展开集合都使用基于 `IdentityHashMap` 的集合，因此判断“同一个底层节点”时看的是对象是否相同，而不是路径字符串是否相同。

## 5. 关键算法与边界处理

### 路径规范化

`PathUtil.normalize` 首先检查路径必须是绝对路径，即以 `/` 开头。随后按连续 `/` 切分路径，忽略空片段和 `.`，遇到 `..` 时弹出上一个普通路径片段；如果已经在根目录，继续处理 `..` 仍停留在根目录。最后重新用 `/` 拼接路径片段；没有片段时返回 `/`。

因此，`/a//b/./c/../` 会被规范化为 `/a/b`。相对路径会抛出 `IllegalArgumentException`，由 `CliParsers` 捕获并忽略，对外表现为命令无输出且不改变文件系统。

### 路径解析与链接

`MemFs.resolve` 从根目录开始按路径片段查找。每次进入下一个片段前会调用 `followLinks`，因此路径中间的目录链接可以被跟随。例如 `/view/b.txt` 中 `/view` 是指向 `/real` 的链接时，后续 `b.txt` 会在 `/real` 对应的底层目录中查找或创建。

最终路径节点如果是链接，`resolve` 会保留链接本身。这一点对 `LS /copy` 很重要：如果 `/copy` 是链接到文件的节点，`LS` 需要输出链接名称 `copy`，而不是目标文件原名。

`followLinks` 会沿着链接链找到最终目标，并用对象身份集合检测循环；出现链接环时抛出异常并忽略对应命令。

### 创建与覆盖

`MKDIR` 和 `TOUCH` 都先规范化路径，并禁止对根目录创建或替换。二者都要求父路径存在且解析后是目录，否则忽略命令。

`MKDIR` 的目标已存在目录时保持不变；目标已存在文件或链接时，用新的空目录替换该目录项。`TOUCH` 总是创建新的文件节点并放入父目录，因此目标已存在文件、目录或链接时都会被新文件替换。

`LINK` 要求源路径存在、目标父目录存在且目标不是根目录。创建链接时，新 `LinkNode` 保存源节点引用，并通过 `putChild` 覆盖目标目录项中原有的文件、目录或链接。

### LS

`LS` 先解析目标路径，再根据节点类型处理：

- 文件：返回文件自身名称。
- 目录：返回直接子节点名称，并按字典序排序。
- 链接：先跟随链接目标；若目标是文件，返回链接自身名称；若目标是目录，返回目标目录的直接子节点名称。

排序在 `MemFs.ls` 中统一完成，`CliParsers` 逐行打印返回的名称。

### INFO

`INFO` 调用 `node.size(new SizeContext())`，每条 `INFO` 命令都会创建新的统计上下文。文件第一次被访问时返回自身大小，再次访问返回 `0`。目录第一次被访问时递归统计子节点，再次访问返回 `0`。链接本身不贡献大小，而是把同一个 `SizeContext` 传给目标节点。

由于 `SizeContext` 用对象身份记录已访问节点，根目录下同时存在 `/data` 和链接 `/alias -> /data` 时，`INFO /` 只会统计 `/data` 的底层目录和其中的文件一次。

### FIND

`FIND` 从起点节点递归查找名称等于给定 `name` 的节点，并使用 `TreeSet<String>` 收集路径结果，因此输出天然按字典序升序排列且不会重复。

文件起点只检查自身名称。目录起点会递归搜索其子树。链接节点自身也会参与名称匹配；如果链接目标是目录，则继续进入目标目录搜索。为避免共享目录被重复展开，`FIND` 使用基于对象身份的 `Set<DirectoryNode>` 记录已经展开过的底层目录。

### RM

`RM` 禁止删除根目录。对其他路径，先解析父目录并查找目标目录项。目标不存在时忽略命令。

删除文件时直接从父目录移除目录项；删除链接时也只移除链接目录项，不影响目标节点；删除目录时只有目录为空才允许删除，非空目录忽略。

### 错误处理

所有命令的失败都通过异常或提前返回表达。`CliParsers.parseLine` 捕获异常但不打印错误，因此未知命令、参数个数不匹配、相对路径、路径不存在、非法大小、非法根目录操作、父目录不存在等情况都会被统一忽略，并保持文件系统状态不变。

## 6. 测试说明

项目使用 `test/run_tests.sh` 执行输入输出对比测试，并支持按 task 或单个 `.in` 文件选择测试范围，例如：

```bash
make test TASK=task2
make test TASK=task2/03_ls_link_and_link_path.in
bash test/run_tests.sh task1 task2
```

第二次迭代的测试位于 `test/task2`，覆盖以下场景：

- 路径规范化：冗余 `/`、`.`、`..`、尾斜杠和相对路径忽略。
- 基础创建和覆盖：`MKDIR`、`TOUCH` 对文件、目录、链接的替换行为。
- `LS`：文件、目录、链接到文件、链接到目录，以及通过目录链接访问子路径。
- `INFO`：链接到文件、链接到目录、多个链接共享同一底层节点时避免重复计数。
- `FIND`：多层目录递归、文件起点、链接自身匹配、链接到目录后的递归搜索、共享目录只展开一次。
- `RM`：删除文件、删除空目录、拒绝删除非空目录、删除链接不影响目标、拒绝删除根目录。
- `LINK`：源路径不存在、目标父目录不存在、目标为根目录、文件/目录/链接互相覆盖。
- 非法输入：未知命令、参数错误、非法大小、不存在路径。

本地已执行 `make test TASK=task2`，第二次迭代测试通过 `9/9`。
