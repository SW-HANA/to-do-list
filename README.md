# 任务

「任务」是一款离线 Android 任务管理应用。完成任务可获得金币和经验，长期任务可累计徽章进度。应用无需账号，数据保存在本机。

[下载 v1.3.1 APK](https://github.com/SW-HANA/to-do-list/releases/download/v1.3.1/todos-v1.3.1-debug.apk) · [最新发行版](https://github.com/SW-HANA/to-do-list/releases/latest) · [更新记录](CHANGELOG.md)

## 安装与升级

支持 Android 6.0 及以上版本。下载并打开 `todos-v1.3.1-debug.apk`，按系统提示安装。仓库发布的 APK 使用 Debug 签名，包名为 `com.todos.app`。

**升级前请在「管理 → 设置 → 导出备份」保存 JSON 文件。** 卸载应用或清除应用数据会删除本机存档。

- **v1.2.1 及以后**使用同一签名时可直接覆盖安装。若提示签名冲突，请保留原应用，先确认备份可用。自行构建的 Debug APK 可能使用不同的证书。
- **v1.2 及以前**使用包名 `com.zilv.app`。从旧应用导出备份，安装新版，在「管理 → 设置 → 导入备份」选择文件。核对任务、余额和物品后再卸载旧应用。

## 使用说明

- **任务**按所有、今日内（含逾期）、一周内（未来 1–7 天）和长期（更远或无截止日期）筛选。交付后可领奖或在卡片上撤回。周期任务支持每天、每周、每月和每隔若干天重复，截止次日换期，未领取的奖励作废。也可在编辑窗口立即换期。
- **商店**按人民币金额记账，最低 0.01 元对应 1 金币，不涉及实际支付。可查看背包、累计支出和最近 300 条兑换流水。徽章仅能关联长期任务，兑换后奖励物品进入背包，徽章及关联的长期任务一并删除。
- **管理**可创建任务、专注计时、管理徽章、查看交付历史和备份数据。设置可调整每日金币上限、三档奖励及竖屏锁定。默认锁定竖屏，关闭后跟随系统。

交付历史从 v1.3.0 起记录最近 100 次领奖。撤回会恢复任务，按实际到账回退金币、升级奖励、经验、等级和徽章进度。同日撤回会恢复当日额度。余额不足、周期已换期或徽章关联冲突时，应用会提示原因。

## 架构与数据

HTML、CSS、JavaScript 和图标集中在 [app/index.html](app/index.html)。Capacitor 7 将网页打包到 Android WebView，原生代码处理系统返回键、屏幕方向和文件保存。

`localStorage` 中的 `todos_app_v1` 保存任务、等级、余额、徽章、物品、兑换流水、专注状态和设置。`history` 记录周期换期，`claims` 记录领奖。新键不存在时，应用尝试迁移同一来源的 `zilv_app_v1`。旧存档中的一次性和周期任务会解除徽章关联，任务、徽章及进度保留。

浏览器与 Android 应用的存档相互独立。导入会替换当前数据，请先导出备份。Android 通过系统文件选择器保存备份。

## 本地预览

在仓库根目录使用任意静态服务器。已安装 Python 3 时可运行以下命令，再打开 [本地页面](http://127.0.0.1:8080/)。

```powershell
python -m http.server 8080 --bind 127.0.0.1 --directory app
```

预览无需安装 npm 依赖。系统返回键、竖屏锁定和原生文件选择器需在 Android 上验证。

## 构建 Android APK

Windows 构建需要 Node.js 20 及以上、npm、JDK 21、Android SDK Platform 35 和 Build Tools 35。脚本优先查找 `%LOCALAPPDATA%\AndroidTools\jdk21` 和 `%LOCALAPPDATA%\AndroidTools\sdk`，也可设置 `JAVA_HOME` 和 `ANDROID_HOME`。首次构建需要下载 Gradle 8.11.1 和依赖，已有缓存时可复用。

```powershell
cd apk
npm ci
npm run apk
```

脚本检查版本，复制网页到 `public/`，执行 `cap sync android` 和 `gradlew.bat assembleDebug`，再比对 APK 内网页与源码的 SHA-256。通过后输出 `dist/todos-debug.apk` 和 `dist/todos-v1.3.1-debug.apk`。使用 `npm run apk:release` 前需自行配置 Release 签名。

## 目录

| 路径 | 用途 |
| --- | --- |
| `app/index.html` | 网页源码，版本常量为 `APP_VER` |
| `apk/package.json`、`apk/package-lock.json` | npm 脚本、版本和依赖 |
| `apk/capacitor.config.json` | 应用标识、网页目录和 Android 配置 |
| `apk/tools/` | 网页同步和 PowerShell 构建脚本 |
| `apk/android/app/build.gradle` | Android 包名、`versionCode` 和 `versionName` |
| `apk/android/app/src/main/java/com/todos/app/` | Android 入口和原生插件 |
| [docs/screenshots/](docs/screenshots/) | v1.2 历史截图，界面与当前版本有差异 |

请直接修改网页源码。同步和构建会更新生成目录。APK 通过 GitHub Releases 分发，生成文件、依赖和缓存不提交到 Git。
