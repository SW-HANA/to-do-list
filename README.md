# 任务

个人自用的安卓自律 App。三个页面：**任务 / 商店 / 管理**。

单文件网页（`app/index.html`，CSS/JS 全内联、图标 base64 内嵌）用 Capacitor 封装成 APK，**没有后端、没有账号**，数据全部存在手机本地的 `localStorage` 里。

**[下载任务 v1.3.0 APK](https://github.com/SW-HANA/to-do-list/releases/download/v1.3.0/todos-v1.3.0-debug.apk)** · [发行说明](https://github.com/SW-HANA/to-do-list/releases/tag/v1.3.0) · Android 6.0 及以上 · debug 签名

## 历史截图（v1.2）

以下为旧版界面。当前版本使用四档筛选，商店直接输入人民币金额。

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/1-tasks.jpg" width="240" alt="任务页"></td>
    <td align="center"><img src="docs/screenshots/2-create-task.jpg" width="240" alt="创建任务"></td>
    <td align="center"><img src="docs/screenshots/3-shop.jpg" width="240" alt="商店页"></td>
  </tr>
  <tr>
    <td align="center"><b>任务</b><br>五档筛选 · 卡片 ☰ 可改可删</td>
    <td align="center"><b>管理</b><br>创建任务 · 类型 / 描述 / 档位</td>
    <td align="center"><b>商店</b><br>金币兑换 · 徽章进度 · 流水</td>
  </tr>
</table>

## 功能

- **任务**支持一次性、周期和徽章任务。筛选有所有、今日内（含逾期）、一周内（未来 1–7 天）、长期（更远或无截止日期）。已交付时可撤回或领奖，其他状态用 ☰ 编辑、✕ 删除。
- **周期任务**支持每天、每周、每月和每 N 天。截止次日换期，已交付未领取的奖励作废。编辑弹窗可立即换期。
- **徽章**只绑定长期任务。商店兑换后会删除徽章和绑定的长期任务，奖励物品放入背包。升级会解除原有的一次性或周期任务关联，保留任务、徽章和进度。可在管理页重新绑定。
- **商店**直接输入人民币金额，最低 0.01 元，最多两位小数。1 金币对应 0.01 元，仅作本地记账。显示背包、累计支出和最近 300 条兑换流水。
- **管理**可创建任务、专注计时、管理徽章、查看交付历史、调整每日上限与三档奖励、导入导出 JSON。Android 竖屏锁定默认开启，关闭后跟随系统。
- **交付历史**从升级后开始记录最近 100 次领奖，旧版没有完整的到账明细，无法补录。撤回会恢复任务，扣回实际所得金币（含升级奖励）和经验，调整等级、徽章进度及当日额度。跨日不扣今天的额度。余额不足、已换期、徽章已兑换或关联发生冲突时会提示原因。未领奖仍在任务卡撤回。

## 下载安装

到 [Releases](https://github.com/SW-HANA/to-do-list/releases) 页下载最新的 `todos-v1.3.0-debug.apk`（**debug 签名**，自用装机够用）。

- 包名 `com.todos.app`，`minSdkVersion 23`（Android 6.0+）

> **v1.2.1 换了包名**（`com.zilv.app` → `com.todos.app`），所以它不是覆盖升级，而是另一个 App：
> 旧版「设置 → 导出备份」→ 装新版 → 新版「导入备份」→ 确认无误后卸载旧版。
> 使用本仓库同一证书签名的 v1.2.1 及后续版本可覆盖安装。建议先导出备份，若系统提示签名冲突，请勿直接卸载。

> 想用 release 签名的话需要自己先配好签名，见 `apk/tools/build-apk.ps1` 的 `-Release` 分支。

## 目录结构

```
app/index.html                唯一的网页源码（全部页面/样式/脚本都在这里）
apk/capacitor.config.json     Capacitor 配置（appId com.todos.app，appName 任务）
apk/package.json              依赖与打包脚本
apk/tools/sync-web.js         把 app/index.html 复制到 apk/public/
apk/tools/build-apk.ps1       一键打包（同步网页 → cap sync → gradlew assembleDebug）
apk/android/                  Capacitor 生成的安卓工程
apk/android/app/src/main/java/com/todos/app/SaveFilePlugin.java   自写原生插件：调系统「保存到」对话框写文件
docs/screenshots/             README 用的应用截图
```

`apk/public/`、`apk/dist/`、`apk/node_modules/`、`apk/android/**/build/`、`apk/android/.gradle/` 都是产物或缓存，已在 `.gitignore` 里忽略。**APK 不进 git，只作为 Release 附件发布。**

## 自行构建

需要 Node.js、JDK 21、Android SDK 35。Gradle Wrapper 当前指向原构建机的本地 Gradle 8.11.1 压缩包，换机请先将 apk/android/gradle/wrapper/gradle-wrapper.properties 中的 distributionUrl 指向可用的同版本分发包。脚本默认从 `%LOCALAPPDATA%\AndroidTools\jdk21` 和 `%LOCALAPPDATA%\AndroidTools\sdk` 找，缺了会直接报错。

```bash
cd apk
npm ci
npm run apk            # debug
npm run apk:release    # release，需先配签名
```

产物落在 `apk/dist/`，脚本会额外复制一份带版本号的 `todos-v<versionName>-debug.apk`。

**改版本号时同步更新 package-lock.json 的根版本及以下三处**：`apk/android/app/build.gradle` 的 `versionCode`（每次 +1）和 `versionName`；`apk/package.json` 的 `version`；以及 `app/index.html` 里的 `APP_VER`（管理页底部显示的就是它）。

## 版本历史

见 [CHANGELOG.md](CHANGELOG.md)。

- **v1.3.0** — 交付历史和领奖撤回、竖屏锁定、按分兑换、限制徽章关联、改进备份保护和 Android 安全区。

- **v1.2.3** — 删掉字号调节（设置回到 3 张卡）；交付后隐藏 ☰ / ✕，「已交付 / 撤回 / 领取奖励」按自然宽度排列且「领取奖励」靠右；开屏加标语「进度，看得见」与底部版本号；管理页版本号挪到「任务」右侧；筛选去掉「一月内」（剩 4 项）
- **v1.2.2** — 修好导出备份（改走系统「保存到」对话框，不再退化成复制文本）；删掉底部隐私提示与字号「预览」框；出厂任务描述改为「点击交付，领取奖励！」
- **v1.2.1** — 英文标识 zilv → todos（包名 `com.todos.app`、APK 名、备份文件名、存储 key）；设置里加**字号调节**（滑杆四档 92% / 100% / 112% / 124%）；管理页底部显示版本号与作者
- **v1.2** — 筛选加「今日内」、删历史入口、任务卡片 ☰ 编辑、描述独立成行、删「周期任务」面板、徽章改「徽章管理」、刘海屏适配、背景改纯白、出厂只留一条示例任务
- **v1.1** — 换期逻辑重做、设置面板、徽章并入创建任务、兑换历史、蓝白配色改版、应用名改为「任务」
- **v1.0** — 首个可用版本（2026-12-10 打包）。产物已被 v1.1 覆盖，未保留独立安装包，源码也没有快照

## 数据与隐私

所有数据只在手机上：`localStorage` 的 `todos_app_v1` 一个 key（v1.2 及更早是 `zilv_app_v1`，仅同源存储可自动迁移，跨包请导出再导入）。卸载 App 或清除应用数据会丢档，App 本身不联网、不上传任何东西。
