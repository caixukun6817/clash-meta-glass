# Clash Meta Glass

基于 [Clash Meta for Android 原作](https://github.com/MetaCubeX/ClashMetaForAndroid) 的 Android 界面改版。当前备份版本为 **2.11.37.Glass.8.Meta**，支持 **Android 8.0+ / ARM64**。

## 原作与源码链接

点击项目名称即可直接打开原作者的仓库：

- **[Clash Meta for Android · MetaCubeX](https://github.com/MetaCubeX/ClashMetaForAndroid)**：本改版直接基于的 Android 客户端，保留原有 VPN、订阅和设置体系。
- **[mihomo / Clash.Meta · MetaCubeX](https://github.com/MetaCubeX/mihomo)**：原生代理核心来源；[Clash.Meta 历史地址](https://github.com/MetaCubeX/Clash.Meta) 也一并保留。
- **[Clash for Android · Kr328](https://github.com/Kr328/ClashForAndroid)**：客户端的历史原作地址。核对时该仓库返回 404，保留链接用于注明来源，不保证其仍可访问。
- **[Miuix · YuKongA 与贡献者](https://github.com/compose-miuix-ui/miuix)**：卡片、开关和主题组件；[0.3.0 发布时登记的项目地址](https://github.com/miuix-kotlin-multiplatform/miuix) 会跳转到当前仓库。
- **[Jetpack Compose / AndroidX · Android Open Source Project](https://github.com/androidx/androidx)**：声明式界面、动画与 Android 组件。

其他直接依赖、原站链接、许可证与使用范围见 [第三方来源说明](THIRD_PARTY_NOTICES.md) 和 [机器可读来源清单](THIRD_PARTY.json)。上游原始介绍保存在 [UPSTREAM_README](docs/UPSTREAM_README.md)。

## 基于原软件改进了哪些

| 范围 | Glass 改版内容 |
| --- | --- |
| 主界面 | 使用 Jetpack Compose 重做首页、节点、订阅、设置四页，连接原有跨进程管理接口。 |
| 节点列表 | 三列卡片、节点搜索、分组切换，按配置与分组保留滚动状态。 |
| 外观 | 提供 Miuix / Material 3 选择、明暗主题、玻璃效果和可保存的界面缩放。 |
| 底栏 | 调整浮动胶囊、选中反馈和页面切换动画。 |
| 流量 | 接入只读实时流量采样与统计展示。 |
| DNS | 提供 Fake-IP、Redir-Host、跟随配置控制和服务侧配置处理。 |
| Glass.8 排序 | 恢复配置顺序、名称排序、延迟排序入口，复用上游已有的持久化排序设置。 |
| Glass.8 节点切换 | 选择后回读实际结果，只更新选中标记，保留当前显示顺序和滚动锚点。 |

原有订阅、VPN、日志、应用访问控制与高级设置继续复用上游实现。此次构建沿用输入原包的原生库与地理数据，未修改其字节。

## 纯 AI 修改与编译说明

**Glass 改版的代码修改、构建配置调整、编译打包和配套文档由 AI 完成。** 需求与使用反馈由维护者提出。

“纯 AI 修改与编译”仅描述此次改版流程。原软件、代理内核、第三方库、图标与素材的版权和贡献仍归原作者。本次没有从 Go 源码重新编译代理内核，使用的是输入 CMFA 2.11.37.Meta 安装包中的未改动预编译运行库。

## 安装包与使用

- 当前备份 APK：`ClashMeta-2.11.37-Glass.8-node-sort-arm64.apk`，放在本仓库 Releases 的 **Glass.8 私有备份草稿**资产中；需有仓库访问权限才能查看。
- 支持 Android 8.0 / API 26 起的 ARM64 设备，包名为 `com.github.metacubex.clash.meta`。
- 使用本地签名，证书与上游官方版不同，系统可能不允许直接覆盖官方版。
- 按 Android 常规方式安装后，可通过订阅页导入配置，连接时需系统 VPN 授权。仓库不提供个人订阅或节点凭据。

APK SHA-256：

```text
25170158f5dcf9852758f39dade5c345acad1aecf0402be7c29d0b5c30251153
```

## 实际验证与限制

- 已通过 Meta Release 编译、Vital Lint、9 组节点选择主机逻辑测试和 APK 签名/结构检查。
- 已核对原生库及地理数据与输入原包保持一致。
- **未做设备安装、真机界面、滚动、VPN 连接或订阅联网测试。** 主机测试通过不代表真机功能均已验证。
- 延迟排序在主动刷新、分组测速或其他刷新事件后仍可能调整顺序。
- 源码来自 ZIP 快照，未包含原始 Git 历史和精确内核构建提交；全新环境完整重建与字节级复现尚未验证。

详细状态见 [开发说明](DEVELOPMENT.md)、[更新记录](CHANGELOG.md) 和 [构建说明](docs/BUILDING.md)。

## 许可证与署名

保留上游 [GNU GPLv3 许可证](LICENSE)、[原有 NOTICE](NOTICE) 及各第三方许可副本。此仓库用于私有备份；没有将输入预编译内核与地理数据的来源限制表述为已完成公开分发许可核验。

更多归属与边界见 [第三方来源说明](THIRD_PARTY_NOTICES.md) 和 [使用说明](DISCLAIMER.md)。欢迎通过本仓库 Issues 反馈具体问题。
