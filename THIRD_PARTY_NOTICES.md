# 原作与第三方来源

Glass 基于下列项目构建。原作者的版权、许可证和已有声明继续保留；AI 改版说明不改变这些归属。链接均直接指向项目原站。

| 项目 | 原作 / 来源 | 本版使用与改动 | 许可及版本 |
| --- | --- | --- | --- |
| Clash Meta for Android | [MetaCubeX contributors; original Clash for Android contributors](https://github.com/MetaCubeX/ClashMetaForAndroid) | Glass Compose UI, node grid and sorting, appearance persistence, DNS controls and read-only traffic interface; original files and icons otherwise retained. | GPL-3.0；2.11.37.Meta input APK; source ZIP SHA-256 824bc3e61c389c02bb28a54b339829167e154ab568f3d881c503058c2cb699ba |
| mihomo / Clash.Meta native runtime | [MetaCubeX and upstream contributors](https://github.com/MetaCubeX/mihomo) | Native library bytes not modified or rebuilt. This repository does not vendor a complete native source tree. | GPL-3.0 (notices retained from input distribution; not inferred from current branch metadata)；Unmodified libclash.so/libbridge.so from CMFA 2.11.37.Meta; exact native source commit unavailable |
| Miuix | [YuKongA and Miuix contributors](https://github.com/compose-miuix-ui/miuix) | Library unmodified; consumed for cards, switches and themes. | Apache-2.0；0.3.0 |
| AndroidX / Jetpack Compose / Material icons | [Android Open Source Project contributors](https://github.com/androidx/androidx) | Unmodified Maven dependencies. | Apache-2.0；Compose BOM 2024.12.01; activity-compose 1.9.3; resolved artifacts in publication/runtime-dependencies.json |
| Material Components for Android | [Google and Material Components contributors](https://github.com/material-components/material-components-android) | Unmodified Maven dependency. | Apache-2.0；1.6.1 declared; resolved versions archived |
| Kotlin | [JetBrains and Kotlin contributors](https://github.com/JetBrains/kotlin) | Unmodified toolchain and standard-library dependencies. | Apache-2.0；2.1.0 |
| kotlinx.coroutines | [JetBrains and contributors](https://github.com/Kotlin/kotlinx.coroutines) | Unmodified Maven dependency. | Apache-2.0；1.10.1 |
| kotlinx.serialization | [JetBrains and contributors](https://github.com/Kotlin/kotlinx.serialization) | Unmodified Maven dependency. | Apache-2.0；1.3.3 declared; resolved versions archived |
| SnakeYAML | [Andrey Somov, Alexander Maslov and contributors](https://codeberg.org/snakeyaml/snakeyaml) | Unmodified dependency for safe YAML inspection in DNS override logic. | Apache-2.0；2.7 |
| quickie | [Thomas Wirth](https://github.com/G00fY2/quickie) | Unmodified upstream QR scanner dependency. | MIT；1.11.0 |
| RikkaX preference multiprocess | [Rikka](https://github.com/RikkaApps/RikkaX) | Unmodified upstream cross-process preference dependency. | MIT；1.0.0 |
| kaidl | [Kr328](https://github.com/Kr328/kaidl) | Unmodified runtime and build-time Binder interface generator. | MIT；1.15 |
| ZXing | [ZXing authors](https://github.com/zxing/zxing) | Unmodified barcode dependency. | Apache-2.0；3.5.3 |
| Gradle | [Gradle contributors](https://github.com/gradle/gradle) | External build tool; binary distribution not included in source backup. | Apache-2.0；8.10.2 |

## 历史来源

- [Clash for Android 原作：Kr328/ClashForAndroid](https://github.com/Kr328/ClashForAndroid)：保留历史原作地址；核对时 GitHub 返回 404，链接不代表目前仍可访问。
- [Clash.Meta 原地址](https://github.com/MetaCubeX/Clash.Meta)：输入工程原始介绍使用此地址；当前子模块记录指向 [MetaCubeX/mihomo](https://github.com/MetaCubeX/mihomo)。
- [Miuix 发布 0.3.0 时登记的原项目地址](https://github.com/miuix-kotlin-multiplatform/miuix)：现跳转到 [compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix)。

## 许可文件与范围

保留根目录 [LICENSE](LICENSE)、[NOTICE](NOTICE)、原应用中的 [许可资产目录](app/src/main/assets/licenses/) 以及 [额外许可副本](docs/)。原图标与资源沿用上游工程，本次未另行宣称原创。

[THIRD_PARTY.json](THIRD_PARTY.json) 为机器可读清单，[实际 Android 运行时依赖](publication/runtime-dependencies.json) 记录解析后的版本。Go 的 `go.mod` / `go.sum` 随源码保存，但当前构建没有从这些清单重新编译预构建内核；不能据此推断它们构成 APK 内核的完整物料清单。

预编译原生库和地理数据沿用输入的 CMFA 2.11.37.Meta APK，条目哈希在 [运行库记录](app/src/main/assets/licenses/runtime-check.json) 中。原生源码精确提交及地理数据各自的完整来源链未由输入材料提供。本仓库用于私有备份，未将这些限制表述为已完成的公开分发许可核验；公开分发前需补足相应来源及许可条件。
