# 番茄时钟（Fanqie Shizhong）

一个用 **Java Swing + MySQL** 做的桌面番茄钟应用，从需求分析、数据库设计、UI 设计一路做到打包成 Windows 可执行文件。

市面上的番茄钟工具要么是网页版、离线用不了，要么没有用户系统和数据持久化。这个项目就是想自己动手做一个能离线运行、带登录注册的桌面版，同时把 Java 桌面开发的完整流程走一遍。

## 功能

- **三种计时模式**：专注（默认 25 分钟）、短休息（5 分钟）、长休息（15 分钟），时长都可以自己调
- **圆形进度环**：自定义绘制的进度环、圆角按钮、径向渐变背景，温暖亮色系、日式极简风格，手机比例窗口（1260×2340）
- **登录 / 注册**：账号存在 MySQL 里，密码用 SHA-256 加盐哈希存储，不存明文
- **结束提醒**：计时结束播放提示音（C5–E5–G5–C6 四个音）
- **快捷键**：空格开始/暂停，`R` 重置，`S` 跳过，`1` / `2` / `3` 切换专注/短休息/长休息
- **专注轮次统计**：记录已完成的专注轮数

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 语言 | Java 8 |
| 界面 | Java Swing（自定义绘制组件） |
| 数据库 | MySQL（JDBC，mysql-connector-java 5.1.49） |
| 构建 | Maven（Shade Plugin 打 Fat JAR） |
| 打包 | Launch4j（生成 Windows `.exe`） |
| 设计模式 | 观察者模式（`PropertyChangeSupport` 解耦模型与界面） |

## 项目结构

```text
src/main/java/com/fanqieshizhong/
├── FanqieShizhongApp.java   # 程序入口，先显示登录窗口
├── ui/
│   ├── LoginPanel.java      # 登录 / 注册界面
│   ├── MainFrame.java       # 主窗口、快捷键、计时调度
│   ├── TimerPanel.java      # 圆形进度环绘制
│   └── ControlPanel.java    # 模式切换、时长设置、控制按钮
├── model/
│   └── TimerModel.java      # 计时状态模型（观察者模式）
├── db/
│   ├── DatabaseManager.java # MySQL 连接管理
│   └── UserDAO.java         # 用户注册 / 登录校验（SHA-256 加盐）
└── audio/
    └── AlarmPlayer.java     # 结束提示音
```

## 运行方式

### 环境要求

- JDK 8 或更高版本
- Maven 3.x
- MySQL 5.7 / 8.0（本地运行即可）

### 1. 准备数据库

先在 MySQL 里建库和用户表：

```sql
CREATE DATABASE fanqieshizhong CHARACTER SET utf8;
USE fanqieshizhong;
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);
```

然后把 `src/main/java/com/fanqieshizhong/db/DatabaseManager.java` 里的连接地址、用户名、密码改成你自己的 MySQL 配置。

### 2. 编译打包

```bash
mvn clean package
```

打包产物是 `target/fanqieshizhong-1.0.0.jar`，MySQL 驱动已经打进 jar 里了（Fat JAR）。

### 3. 运行

```bash
java -jar target/fanqieshizhong-1.0.0.jar
```

也可以用仓库里的 `launch4j-config.xml` 把 jar 包装成 Windows 的 `番茄时钟.exe`。

## 开发过程

这个项目是借助 AI 编程工具（Claude Code）长链协作完成的，完整闭环包括：

1. 读取已有的 HTML 番茄钟代码，理解功能逻辑
2. 按“温暖亮色系、日式极简、手机比例”的设计方向，用 Swing 自定义绘制组件实现界面
3. 数据模型层用观察者模式解耦，界面只监听状态变化
4. 集成 MySQL，实现登录注册
5. 处理 Java 8 兼容性（新语法降级为传统写法）
6. Maven Shade 打 Fat JAR，Launch4j 生成 exe

更详细的记录见仓库里的 `项目说明.txt`。

## 说明

这是一个学习项目，主要目的是练习 Java 桌面开发、数据库集成和打包发布。数据库连接信息目前写在代码里，正式使用前建议改成配置文件或环境变量。
