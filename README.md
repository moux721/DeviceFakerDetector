# Device Faker Detector

一个用于本地排查设备信息伪造、Root/Zygisk 环境和系统属性不一致的 Android 示例工程。

## 功能

- 对比 `android.os.Build` 与原生系统属性。
- 检查常见 Root、模块、Zygisk、Frida 等路径和内存映射特征。
- 记录屏幕、传感器、CPU ABI 等硬件信息。
- 输出风险评分和证据文本。

## 构建

使用 Android Studio 打开本目录，等待 Gradle 同步完成，然后：

1. `Build`
2. `Generate Signed Bundle / APK`
3. 选择 debug 或 release 签名
4. 生成 APK

命令行构建：

```bash
./gradlew assembleDebug
```

生成位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 重要限制

- Device Faker 默认只修改目标进程，其他进程和 `getprop` 可能仍看到真实值。
- 模块注入完成后可能卸载，因此 `maps` 中不一定存在残留。
- 普通应用可能无法读取 `/data/adb`、部分系统属性或 `/proc` 信息。
- 检测到 Zygisk、Magisk 或属性不一致，不等于一定使用了 Device Faker。
- 客户端检测只能作为风险信号，不能作为唯一封禁依据。
- 生产环境建议接入 Play Integrity、Android Keystore 硬件证明和服务端风控。

## 后续增强

- 增加 `getprop` 子进程与原生属性交叉验证。
- 增加 `mountinfo`、SELinux、文件描述符和异常函数入口检测。
- 增加机型规格数据库，自动比对分辨率、DPI、刷新率、传感器和 CPU。
- 增加报告导出、签名校验、应用完整性校验和服务端上传。
