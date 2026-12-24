<div align="center">

# OneKey USB Debug

![Android](https://img.shields.io/badge/Platform-Android%208.0+-3DDC84?style=flat-square&logo=android&logoColor=white)
![Zero Deps](https://img.shields.io/badge/Dependencies-None-2563eb?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-16a34a?style=flat-square)

<p>免 Root 的轻量 Android 调试开关工具，一次 ADB 授权后即可通过应用、快捷磁贴或广播一键切换开发者选项、USB 调试与常见系统限制。</p>
<p>不用每次先开开发者选项、翻找 USB 调试、再等上十几秒风险提示倒计时，减少寿命浪费。</p>

<p>
  <a href="#features">主要功能</a> ·
  <a href="#setup">授权步骤</a> ·
  <a href="#usage">使用方式</a> ·
  <a href="#broadcast">广播接口</a> ·
  <a href="#structure">目录结构</a> ·
  <a href="#license">开源协议</a>
</p>

</div>

---

<div align="center">
<h2 id="features">主要功能</h2>

| 功能 | 说明 |
| :---: | :--- |
| **免 Root 切换** | 仅需通过 ADB 授予一次 `WRITE_SECURE_SETTINGS` 权限，重启后依然保留 |
| **快捷磁贴** | 可添加到系统下拉面板，不用打开应用直接开关 |
| **广播控制** | 支持 Tasker、MacroDroid 等自动化工具通过广播触发 |
| **解除系统限制** | 可同步关闭安装验证、权限监控及小米/OPPO 等定制系统的安全输入限制 |
| **跟随系统** | 自动适配浅色/深色主题及中英文系统语言 |
| **零依赖** | 纯原生 Android SDK 实现，体积小、无多余后台 |

</div>

---

<div align="center">
<h2 id="setup">授权步骤</h2>
</div>

1. 安装编译好的 APK（`minSdk 26`，支持 Android 8.0 及以上）。
2. 打开手机的 **开发者选项** 和 **USB 调试**。小米/红米机型同时打开 **USB 调试（安全设置）**。
3. 使用数据线连接电脑，执行以下命令：

```bash
adb shell pm grant com.onekey.usbdebug android.permission.WRITE_SECURE_SETTINGS
```

> [!NOTE]
> 已 Root 的设备可直接点击应用内的「通过 Root 授权」按钮完成授权。

---

<div align="center">
<h2 id="usage">使用方式</h2>

| 方式 | 操作 |
| :---: | :--- |
| **快捷磁贴** | 下拉通知栏编辑快捷开关，将「一键调试」拖入常用区域，点击即可切换 |
| **应用内操作** | 打开 OneKey USB Debug，可单独控制各项开关，或点击底部按钮一键开启/一键关闭 |
| **自动化广播** | 在 Tasker / MacroDroid 中发送广播触发，详见下方参数说明 |

</div>

---

<div align="center">
<h2 id="broadcast">广播接口</h2>

| 参数 | 值 | 说明 |
| :---: | :--- | :--- |
| **Action** | `com.onekey.usbdebug.action.TOGGLE` | 必填 |
| **Target** | `Broadcast Receiver` | 静态注册，支持外部直接调用 |
| **Extra: `enable`** | `true` / `false`（Boolean） | 可选，不传时自动在开启/关闭之间切换 |

</div>

示例（通过 ADB 调试广播）：

```bash
# 开启
adb shell am broadcast -a com.onekey.usbdebug.action.TOGGLE --ez enable true

# 关闭
adb shell am broadcast -a com.onekey.usbdebug.action.TOGGLE --ez enable false

# 切换当前状态
adb shell am broadcast -a com.onekey.usbdebug.action.TOGGLE
```

---

<div align="center">
<h2 id="structure">目录结构</h2>

| 路径 | 说明 |
| :--- | :--- |
| `app/` | 应用源码、布局与资源文件 |
| `build.gradle` / `settings.gradle` | Gradle 构建配置 |

</div>

---

<div align="center">
<h2 id="license">开源协议</h2>

<p>本项目基于 <a href="./LICENSE">MIT License</a> 开源。</p>

</div>
