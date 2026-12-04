# Glass.8 构建说明

## 已有构建环境

- JDK 21、Gradle 8.10.2、Android Gradle Plugin 8.8.0。
- Kotlin 2.1.0、KSP 2.1.0-1.0.29、Android SDK 35。
- 当前 APK：Android 8.0 / API 26 起，`arm64-v8a`，目标 API 35。
- Compose BOM 2024.12.01、Miuix Android 0.3.0、SnakeYAML 2.7。

本次在 Android ARM64 上的 Ubuntu proot 中完成构建。以下为恢复源码的必要前提；没有在全新机器上重新验证整套流程。

## 源码范围

仓库包含六个 Android 模块的源码、资源、Gradle 配置、依赖版本目录和许可证。签名材料、个人配置、机器 SDK 路径、Gradle 缓存、依赖 JAR、原生库和地理数据二进制未包含在源码中。编译好的安装包见 [Glass.8 Release](https://github.com/caixukun6817/clash-meta-glass/releases/tag/v2.11.37-glass.8)。

恢复构建需要自行配置 SDK 与构建工具，不应把本机私钥或订阅写入仓库。

## 准备 Gradle 和 SDK

安装 Gradle 8.10.2，或从 [Gradle 官方发行页](https://gradle.org/releases/) 获取该版本的 wrapper。备份未附带 wrapper JAR 二进制；已有 `gradlew` 脚本需配合正确的 wrapper JAR 才能使用。

按当前环境生成本地 `local.properties`，设置 SDK 路径。`gradle.properties` 中的 `android.aapt2FromMavenOverride` 是本次 ARM64 构建主机使用的工具路径；换主机时应使用对应平台的 AAPT2 或去掉该覆盖项。

## 原生运行库与地理数据

Glass.8 沿用输入的 Clash Meta for Android `2.11.37.Meta` APK 中的原生运行库和地理数据；它们没有由此次 AI 构建从 Go 源码重新生成。

输入 APK SHA-256：

```text
84be4f17a166a966828f1674a5e9a063211e855c6d066d660c72fc7489b053a4
```

使用 [准备构建输入脚本](../tools/prepare-build-inputs.py) 显式传入该版本 APK，脚本验证原生库与地理数据的条目哈希后恢复到源码期望的位置：

```bash
python3 tools/prepare-build-inputs.py original.apk
```

只会新建缺失文件或复用完全相同的文件，不覆盖不同内容。脚本不会下载上游原包、修改代理核心或收集本机配置。上游内核入口为 [MetaCubeX/mihomo](https://github.com/MetaCubeX/mihomo)，输入快照未记录与预编译库严格对应的内核提交，不能将任意分支当成可复现版本。

## SnakeYAML

服务模块使用本地固定的 `glass-build/dependencies/snakeyaml-2.7.jar`。从 [Maven Central 的 2.7 版本](https://repo.maven.apache.org/maven2/org/yaml/snakeyaml/2.7/) 获取并放入该路径，预期 SHA-256：

```text
2e194eba45a67dee19a4e272f4a04b18de8054e9f598b094382f6dae0b0e4b5e
```

其余依赖由 Gradle 配置解析。已归档的 [运行时依赖版本](../publication/runtime-dependencies.json) 来自成功构建后的实际依赖树。

## 编译与签名

使用自己的签名材料。现有 Gradle 脚本读取本地 `signing.properties` 和 `release.keystore`；没有私有 release 配置时会使用 debug 签名，不应把这种输出误当作与当前发行包同证书的版本。

```bash
gradle :app:assembleMetaRelease
```

依赖已预先缓存时，本次实际使用的任务为：

```bash
bash ./gradlew :app:assembleMetaRelease --offline
```

本地证书 SHA-256 为 `832ac3ef70cdb38964d228eb584d42494a2b08ec6e822a134e6724adfe15a239`。证书指纹是公开校验信息；私钥未包含在备份中。
