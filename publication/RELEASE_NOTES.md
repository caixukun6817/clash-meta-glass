# Glass.8：恢复节点排序并保留切换时的列表位置

基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid) 的 Glass 改版，原生代理内核来源为 [MetaCubeX/mihomo](https://github.com/MetaCubeX/mihomo)。界面使用 [Miuix](https://github.com/compose-miuix-ui/miuix) 和 [Jetpack Compose](https://github.com/androidx/androidx)。

## 本版改动

- 恢复配置顺序、名称排序、延迟排序三种选择，沿用已有保存值。
- 节点切换完成后仅更新选中标记，保留显示列表的顺序和滚动锚点。
- 保留三列网格、节点搜索、分组、界面缩放、DNS 控制及底栏动画。

## AI 修改与编译说明

Glass 改版的代码修改、构建配置调整和编译打包由 AI 完成。上游软件、原生代理核心、第三方库和素材仍归原作者。此次编译沿用原版预编译内核与地理数据，未重新编译 Go 代理核心。

## 构建与限制

- 版本：`2.11.37.Glass.8.Meta`，版本号 `211046`。
- Android 8.0+，ARM64；使用本地签名，与官方版证书不同。
- 正式版编译、Vital Lint、9 组主机逻辑测试及签名/安装包结构检查通过。
- 尚未进行设备安装、界面、滚动、VPN 或订阅联网功能测试。
- 延迟排序在测速或刷新后可能改变顺序。
- 本安装包为私有备份草稿；原生运行库完整源码复现与数据来源限制见 [开发说明](../DEVELOPMENT.md)。

APK SHA-256：

```text
25170158f5dcf9852758f39dade5c345acad1aecf0402be7c29d0b5c30251153
```

完整改进记录和所有来源链接见仓库 README 与 THIRD_PARTY_NOTICES.md。
