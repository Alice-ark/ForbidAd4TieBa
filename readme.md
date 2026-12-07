# ForbidAd4TieBa

> **个人 fork · 自用仓库 · 不对外发布**
>
> 本仓库 fork 自 [aikavvak12una/ForbidAd4TieBa](https://github.com/aikavvak12una/ForbidAd4TieBa)，
> 仅为**本人自用**而修改（解除 NPatch 集成模式下的隐藏功能锁）。
> **不提供 Releases、不分发 APK、不接受 issue/PR、不保证可用性。**
> 构建产物仅存于本人设备。请勿基于本仓库内容做任何再分发或商业用途。

<a href="https://github.com/Xposed-Modules-Repo/com.forbidad4tieba.hook/releases/latest"><img alt="GitHub latest release" src="https://img.shields.io/github/v/release/Xposed-Modules-Repo/com.forbidad4tieba.hook"></a>
<a href="https://t.me/+JHa8ARb5mlRlYjYx"><img alt="Telegram Group" src="https://img.shields.io/badge/Telegram-群组-blue.svg?logo=telegram"></a><br>

ForbidAd4TieBa 是一个贴吧净化 Xposed 模块，用于自定义信息流推荐内容

## 安装&使用

[下载](https://github.com/Xposed-Modules-Repo/com.forbidad4tieba.hook/releases)<br>
在支持现代 libxposed api102 的框架中启用模块<br>
我的-长按右上角齿轮图标/首页-长按侧边栏齿轮图标打开模块设置界面

## 本 fork 的修改

改动收敛在 `features/src/main/java/com/forbidad4tieba/hook/config/` 两个文件，标记 `[FA4TB-PATCH]`：

- `RemoteEnvironmentState.isRestrictedFeaturesUnlocked()` → 恒 `true`
- `RemoteEnvironmentState.isRestrictedFeatureUnlockBlocked()` → 恒 `false`
- `initialize()` / `applyRemoteEnvironmentControls()` 不再回写 `restricted_features_unlocked` 与远端锁
- `EffectiveSettingsPolicy.derive()` 的 `restrictedUnlocked` → 恒 `true`

效果：NPatch 集成模式（level 2）下所有隐藏功能直接可用，设置页不再显示锁定、不再弹「当前环境不支持」。
副作用：远端的账号黑名单/环境警告弹窗对本人不再生效。

构建：GitHub Actions（`workflow_dispatch` / push `features/**`）出 unsigned APK，本地用自有证书 V2 签名后安装。

## 致谢

自动签到功能实现参考：[LuoSue/TiebaSignIn-1](https://github.com/LuoSue/TiebaSignIn-1)

悬浮底栏与液态玻璃的代码来源及参考：[miuix 0.9.4](https://github.com/compose-miuix-ui/miuix/tree/39c40f99844227b853f0049a0933b1f3ae6c00ba) [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) [KernelSU](https://github.com/tiann/KernelSU/blob/0c0fdb960178fa12d80d6cbcfdcb6ad8be6a865d/manager/app/src/main/java/me/weishu/kernelsu/ui/component/FloatingBottomBar.kt) 


## 免责声明

本仓库为**个人自用 fork**，仅供本人学习与技术研究使用，不构成任何形式的分发或服务。

- 原始项目版权归原作者 [aikavvak12una](https://github.com/aikavvak12una/ForbidAd4TieBa) 所有，本项目沿用其 GPL-3.0 许可。
- 本仓库的修改**仅供个人使用**，不对任何第三方提供支持、更新或保证。他人若基于本仓库内容使用，风险与后果自负。
- 使用 Xposed 类模块可能导致应用卡顿、闪退、账号受限或封禁等问题；使用前请自行审查全部[源代码](https://github.com/Alice-ark/ForbidAd4TieBa)，确认已知晓模块功能与行为。
- 请勿将本项目用于任何违反所在地法律法规、平台用户协议或侵害他人权益的用途。因使用本仓库内容产生的任何直接或间接后果，由使用者自行承担，仓库所有者不承担任何责任。
- 如权利人认为本仓库内容不当，请通过 GitHub 联系删除，无需事先通知。

