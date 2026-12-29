# 从 290-Fix 构建 Fix9 Mixed

此目录包含 Fix9 改版的 Java 源码、按顺序应用的字节码补丁、中文标签和测试。构建从原始 290-Fix 开始，不需要中间版本，也不会从 `downloads/` 提取已编译的类。

## 准备文件

使用 JDK 17（`java` 和 `javac` 均在 PATH 中）及 Python 3.10 或更新版本。脚本只使用 Python 标准库。

- 原始输入为 [C-H716 版本](https://github.com/C-H716/AE2-Auto-Pattern-Upload) 的 `ae2_auto_pattern_upload-2.0.0-GTNH_290-Fix.jar`，SHA-256 为 `666527c2e55b9b2e98158f03f24cdc0824ef1209b2c86f8c7e18e80cf2e51b63`。脚本会在修改前检查，其他版本的类结构可能不同。
- 从 GTNH 2.9.3 的 `mods` 目录读取下列依赖。不要用仓库上游 `libs/` 中的 2.9.2 版本替换。

| 依赖 | 文件名 |
| --- | --- |
| AE2 | `appliedenergistics2-rv3-beta-1104-GTNH.jar` |
| GregTech | `gregtech-5.09.54.279.jar` |
| GTNHLib | `gtnhlib-0.11.60.jar` |
| NEI | `NotEnoughItems-2.8.178-GTNH.jar` |
| UniMixins | `+unimixins-all-1.7.10-0.3.1.jar` |

## 构建与测试

在仓库根目录运行，将示例中的 `input/` 路径换成本机文件位置。

```sh
python fix9/build.py input/ae2_auto_pattern_upload-2.0.0-GTNH_290-Fix.jar input/mods
```

输出位于 `fix9/build/`。脚本使用临时目录，不改动输入文件或游戏目录。默认用 ASM BasicVerifier 检查所有类。要同时运行界面测试并与本仓库成品逐项比较，额外提供本机 Minecraft 1.7.10 客户端和 Gson。

```sh
python fix9/build.py input/ae2_auto_pattern_upload-2.0.0-GTNH_290-Fix.jar input/mods --test input/minecraft-1.7.10-client.jar input/gson-2.10.1.jar --compare downloads/ae2_auto_pattern_upload-2.0.0-GTNH_293-Fix9-CN2-UI-LayoutExp2-Mixed.jar
```

`--test` 使用模拟界面和客户端字体数据。它不启动游戏，也不验证真实服务器上的网络同步。`--compare` 只读取参考包进行检查，比较解压后的每个文件，便于区分打包工具差异和实际内容变动。

## 代码位置

- [src](src/com/gali/ae2_auto_pattern_upload/) 包含接口定位与排序、书签数量、终端滚轮和列表渲染等运行时代码。自定义名称的混合解析见 [SuffixLabels.java](src/com/gali/ae2_auto_pattern_upload/client/gui/SuffixLabels.java)。
- [tools](tools/) 使用 JDK 17 内置 ASM 修改原版类。执行顺序见 [build.py](build.py)。早期修复先调整签名，后续补丁再接入新版界面。
- [labels.txt](labels.txt) 保存中文名称映射。[stubs](stubs/) 和 [tests](tests/) 只用于编译和测试，不会打入成品。
