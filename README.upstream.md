# AE2 Auto Pattern Upload (GTNH 1.7.10 / 2.9.2)

专为 GT New Horizons 1.7.10（2.9.2 环境）打造的 AE2 自动样板上传模组：在 NEI/NEE 中查看配方时自动抓取配方名称，并支持将编码样板上传到网络中的 AE2 / GT 供应器。

当前版本：`1.1.4-GTNH-2.9.2`

## 功能

1. **样板终端上传按钮**：在 AE2 标准与扩展样板终端注入上传按钮，直接把当前 NEI 配方推送至服务器。
2. **网络协议**：自定义数据包同步配方输入、输出以及名称，确保客户端与服务器保持一致。
3. **Provider 选择与自动安装**：支持 ME 接口、GT 样板输入仓等供应器；可通过 GUI 选择目标，并在需要时自动安装容量卡。
4. **GTNH 2.9.2 适配**：通过 `CraftingProviderResolver` 解包 GT `BaseMetaTileEntity`，适配 AE2 2.9.2 的 `IInterfaceViewable`、流体样板、容量卡与 NEI 接口。

## 依赖

构建所需依赖已放在 `libs/` 中（GTNH 2.9.2 环境）：

- Applied Energistics 2 Unofficial `rv3-beta-1104-GTNH`
- AE2 Fluid Craft Rework `1.6.0-gtnh`
- Not Enough Items `2.8.176-GTNH`
- CodeChicken Core `1.4.24`
- GTNHLib `0.11.58`（已移除 `META-INF/versions` 的编译副本，兼容 RFG）
- GT5-Unofficial `5.09.54.277`（已移除 `META-INF/versions` 的编译副本，兼容 RFG）
- Wireless Crafting Terminal `1.12.17`
- Not Enough Characters `1.6.1`
- Not Enough Energistics `1.8.0`
- Programmable Hatches `0.2.1p11`
- ModularUI `1.3.4`、ModularUI2 `2.3.97-1.7.10`

## 构建

```bash
./gradlew clean build
```

产物位于：

```text
build/libs/ae2_auto_pattern_upload-1.1.4-GTNH-2.9.2.jar
```

## GitHub Actions

推送到 `1.7.10-GTNH` 分支或手动触发 `Build` 工作流后，可在 Actions 运行页面下载 artifact：`ae2_auto_pattern_upload-1.1.4-GTNH-2.9.2`。

推送版本标签（如 `v1.1.4-GTNH-2.9.2`）时，工作流还会创建 GitHub Release 并附带可公开下载的 jar。

## 许可证

本项目采用 **MITNC-1.0（MIT + No Claude License 1.0）**，完整文本见 [`LICENSE`](LICENSE)。上游原始 MIT 许可与署名保留在 [`LICENSE-MIT`](LICENSE-MIT)。

MITNC-1.0 是 source-available 许可而非 OSI 开源许可；其中 `NC` 指 No Capture / No Claude，不是 NonCommercial。

## 目录速览

- `src/main/java/com/gali/...`：核心逻辑、网络包、mixin
- `src/main/resources/mixins.ae2_auto_pattern_upload.json`：mixin 注册表
- `gradle/scripts/dependencies.gradle`：vendored 依赖配置
- `.github/workflows/build.yml`：Actions 构建与 Release 工作流
