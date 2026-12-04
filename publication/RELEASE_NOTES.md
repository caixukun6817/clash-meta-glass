# Glass.8：恢复节点排序，保留列表位置

这版补回了配置顺序、名称和延迟三种排序，并调整了节点选择流程。切换节点后保留当前显示顺序和滚动位置，方便继续查看列表。

## 更新内容

- 恢复三种节点排序方式，沿用原先保存的排序选择。
- 节点选择与结果回读串行执行，确认切换结果后更新选中标记。
- 切换时保留显示列表，减少节点重新排列对浏览的影响。
- 继续保留三列网格、节点搜索、分组切换、界面缩放、DNS 模式控制和底栏动画。

## 下载与安装

[下载 Glass.8 ARM64 安装包](https://github.com/caixukun6817/clash-meta-glass/releases/download/v2.11.37-glass.8/ClashMeta-2.11.37-Glass.8-node-sort-arm64.apk)

- 版本：`2.11.37.Glass.8.Meta`，版本号 `211046`。
- 支持 Android 8.0 及以上的 ARM64 设备。
- 使用本地签名，与上游官方版不同，是否可以覆盖安装以设备提示为准。

## 测试状态与后续计划

已完成 Meta Release 编译、Vital Lint、9 组节点选择主机逻辑测试，以及 APK 签名和结构检查。尚未进行真机安装、界面、滚动、VPN 或订阅联网测试。

测速或刷新后，延迟排序可能重新排列列表。后续优先检查排序保存、节点切换时的滚动位置和 DNS / VPN 功能。原生核心的源码提交、数据来源与重建限制见 [开发说明](https://github.com/caixukun6817/clash-meta-glass/blob/main/DEVELOPMENT.md) 和 [第三方来源说明](https://github.com/caixukun6817/clash-meta-glass/blob/main/THIRD_PARTY_NOTICES.md)。

## 原作与 AI 编译说明

基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid)，代理核心来源为 [mihomo / Clash.Meta](https://github.com/MetaCubeX/mihomo)，界面使用 [Miuix](https://github.com/compose-miuix-ui/miuix) 和 [Jetpack Compose](https://github.com/androidx/androidx)。其他原作链接与许可信息见 [项目首页](https://github.com/caixukun6817/clash-meta-glass)。

Glass 改版的代码修改、构建配置、编译打包和配套文档均由 AI 完成。上游软件、代理内核、第三方库及素材仍归原作者。本版沿用未修改的上游预编译内核和地理数据，没有重新编译 Go 核心，继续保留上游 GPLv3 与第三方许可声明。

APK SHA-256：

```text
25170158f5dcf9852758f39dade5c345acad1aecf0402be7c29d0b5c30251153
```
