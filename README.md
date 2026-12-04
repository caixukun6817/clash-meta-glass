# Clash Meta Glass

基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid) 的 Android 客户端改版，重新设计了界面，加入三列节点卡片、主题切换、界面缩放和 DNS 模式控制。当前版本为 **2.11.37.Glass.8.Meta**，支持 **Android 8.0+ / ARM64**。

**[下载 Glass.8 安装包](https://github.com/caixukun6817/clash-meta-glass/releases/download/v2.11.37-glass.8/ClashMeta-2.11.37-Glass.8-node-sort-arm64.apk)** · [查看版本更新](https://github.com/caixukun6817/clash-meta-glass/releases/tag/v2.11.37-glass.8)

## 原作与源码

- **[Clash Meta for Android · MetaCubeX](https://github.com/MetaCubeX/ClashMetaForAndroid)**：本改版基于的 Android 客户端，继续使用原有 VPN、订阅和设置体系。
- **[mihomo / Clash.Meta · MetaCubeX](https://github.com/MetaCubeX/mihomo)**：代理核心来源；保留 [Clash.Meta 历史地址](https://github.com/MetaCubeX/Clash.Meta)。
- **[Clash for Android · Kr328](https://github.com/Kr328/ClashForAndroid)**：客户端的历史原作地址。此前核对时该仓库无法访问，保留链接用于注明来源。
- **[Miuix · YuKongA 与贡献者](https://github.com/compose-miuix-ui/miuix)**：卡片、开关和主题组件；保留 [0.3.0 版本登记的项目地址](https://github.com/miuix-kotlin-multiplatform/miuix)。
- **[Jetpack Compose / AndroidX · Android Open Source Project](https://github.com/androidx/androidx)**：声明式界面、动画与 Android 组件。

其他依赖、作者和许可证见 [第三方来源说明](THIRD_PARTY_NOTICES.md) 与 [来源清单](THIRD_PARTY.json)。[上游原始介绍](docs/UPSTREAM_README.md) 也保留在仓库中。

## 主要改进

| 范围 | Glass 改版内容 |
| --- | --- |
| 主界面 | 使用 Jetpack Compose 重做首页、节点、订阅、设置四页，接入原有跨进程管理接口。 |
| 节点列表 | 三列卡片、节点搜索、分组切换，按配置与分组保存滚动状态。 |
| 外观 | 提供 Miuix / Material 3 选择、明暗主题、玻璃效果和可保存的界面缩放。 |
| 底栏 | 调整浮动胶囊、选中反馈和页面切换动画。 |
| 流量 | 增加只读实时流量采样与统计展示。 |
| DNS | 提供 Fake-IP、Redir-Host、跟随配置三种模式及服务侧配置处理。 |
| Glass.8 排序 | 补回配置顺序、名称排序、延迟排序，沿用原先保存的排序选择。 |
| Glass.8 节点切换 | 选择后回读实际结果，只更新选中标记，保留当前显示顺序和滚动位置。 |

原有订阅、VPN、日志、应用访问控制与高级设置继续使用上游实现。代理原生库和内置地理数据沿用 CMFA 2.11.37.Meta 原包，未修改其内容。

## 安装与使用

在 [Releases](https://github.com/caixukun6817/clash-meta-glass/releases/tag/v2.11.37-glass.8) 下载 APK，安装后从订阅页导入配置。连接时需要授予系统 VPN 权限，仓库不提供订阅或节点凭据。

- 支持 Android 8.0 / API 26 及以上的 ARM64 设备。
- 包名为 `com.github.metacubex.clash.meta`。
- 安装包使用本地签名，与上游官方版证书不同，是否可以覆盖安装以设备提示为准。

APK SHA-256：

```text
25170158f5dcf9852758f39dade5c345acad1aecf0402be7c29d0b5c30251153
```

## AI 修改与编译

**Glass 改版的代码修改、构建配置调整、编译打包和配套文档均由 AI 完成。** 原软件、代理内核、第三方库、图标和素材的版权与贡献仍归原作者。

这里的 AI 修改与编译指 Glass 改版部分。本版使用上游预编译原生运行库，没有从 Go 源码重新编译代理内核。

## 测试状态与已知问题

- 已完成 Meta Release 编译、Vital Lint、9 组节点选择主机逻辑测试，以及 APK 签名和结构检查。
- 原生库和内置地理数据已与 CMFA 2.11.37.Meta 原包核对，内容一致。
- 尚未进行真机安装、界面、滚动、VPN 连接或订阅联网测试。
- 测速或刷新后，延迟排序可能重新排列列表。
- 原生内核的精确源码提交和内置地理数据的完整来源记录仍待补充；全新环境下的完整重建尚未验证。

后续优先检查节点切换、排序保存、滚动位置与 DNS / VPN 功能。详细进展见 [开发说明](DEVELOPMENT.md)、[更新记录](CHANGELOG.md) 和 [构建说明](docs/BUILDING.md)。欢迎通过 Issues 反馈问题。

## 许可证与署名

保留上游 [GNU GPLv3 许可证](LICENSE)、[NOTICE](NOTICE) 和各第三方许可副本。本项目是个人改版，与上游项目及其维护者没有官方发布或背书关系。

第三方组件及内置数据的来源、许可范围和待补充事项见 [第三方来源说明](THIRD_PARTY_NOTICES.md)；使用范围见 [使用说明](DISCLAIMER.md)。
