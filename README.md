# Java Speech Recognizer Demo

这是一个使用 Google Cloud Speech-to-Text API 实现实时语音转录的 Java 示例项目。
它通过麦克风捕获音频，流式传输到 Google Cloud，并实时输出转录结果。

## 前置要求

1.  **Java JDK 11** 或更高版本。
2.  **Maven** 构建工具。
3.  **Google Cloud Platform (GCP) 账号**，并启用了 **Speech-to-Text API**。
4.  GCP 服务账号的 **JSON 密钥文件**。

## 配置步骤

### 1. 获取 GCP 凭证

1.  在 Google Cloud Console 中创建一个项目。
2.  启用 "Cloud Speech-to-Text API"。
3.  进入 "IAM 和管理" -> "服务账号"，创建一个新的服务账号。
4.  为该账号生成一个 JSON 格式的密钥，并下载到本地（例如命名为 `key.json`）。

### 2. 设置环境变量

在运行代码之前，你需要设置 `GOOGLE_APPLICATION_CREDENTIALS` 环境变量指向你的 JSON 密钥文件。

**Linux/macOS:**
```bash
export GOOGLE_APPLICATION_CREDENTIALS="/path/to/your/key.json"
```

**Windows (CMD):**
```cmd
set GOOGLE_APPLICATION_CREDENTIALS="C:\path\to\your\key.json"
```

**Windows (PowerShell):**
```powershell
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\path\to\your\key.json"
```

## 编译和运行

### 编译项目

在项目根目录下运行：

```bash
mvn clean package
```

### 运行 Demo

确保已连接麦克风，并且环境变量已配置。

使用 Maven 运行：

```bash
mvn exec:java
```

或者直接运行生成的 JAR 文件（需要确保依赖在 classpath 中，或者使用 IDE 运行）：

由于本项目未打包所有依赖到单一 JAR (Fat Jar)，推荐使用 `mvn exec:java` 运行，或者在 IntelliJ IDEA / Eclipse 中直接运行 `SpeechRecognizerDemo.java` 的 `main` 方法。

## 代码结构

- `src/main/java/com/example/speech/SpeechRecognizerDemo.java`: 主程序，处理麦克风录音和 API 调用。
- `pom.xml`: Maven 项目配置文件。

## 注意事项

- **音频设备**: 此 Demo 需要访问本地麦克风。如果在没有音频输入的服务器（如云服务器、Docker 容器）上运行，程序会提示未找到支持的设备并退出。
- **费用**: 使用 Google Cloud API 可能会产生费用，请参考 GCP 定价页面。
- **中文支持**: 代码默认配置为识别简体中文 (`zh-CN`)。你可以在代码中修改 `setLanguageCode` 来支持其他语言。
