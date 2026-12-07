# BUILD-NOTES（个人自用 fork）

## 构建方式

CI 出 unsigned APK，本地签名（密钥不入库、不进 CI）。

`.github/workflows/build.yml`：

- runner：`ubuntu-latest` + JDK 21（temurin）
- **不用 `android-actions/setup-android`**：v3 会去装已废弃的 `tools` 包，直接 `Failed to find package 'tools'` 失败
- 直接用镜像自带 SDK（`/usr/local/lib/android/sdk`），`sdkmanager` 装 `platforms;android-37.0` + `build-tools;37.0.0`
- ★ 镜像只装 `platforms/android-37.0`，而 AGP 找 `android-37`（[actions/runner-images#13859](https://github.com/actions/runner-images/issues/13859)）⇒ 建软链 `android-37 -> android-37.0`
- 产物：`FA4TB_<versionName>_arm64-v8a.apk`，artifact 名 `FA4TB-unsigned`

## 取产物并签名

```bash
TOK=$(grep -v '^#' /root/.gh_token_rikkahub | tr -d ' \r\n')
# 取最近一次 run 的 artifact
curl -sL -H "Authorization: Bearer $TOK" \
  "https://api.github.com/repos/Alice-ark/ForbidAd4TieBa/actions/artifacts/<ARTIFACT_ID>/zip" -o art.zip
unzip -o art.zip

bash /workspace/tools/sign/export_key.sh              # /tmp/key.der /tmp/cert.der
bash /workspace/tools/sign/official_sign.sh FA4TB_*.apk out_signed.apk 26 v2
bash /workspace/tools/sign/apkverify out_signed.apk   # 期望 verified=true V2=true 276147b8…
```

## 已知 SNAG

- **`verify_apk.py` 对这类包一律误报「1 段全零区」**：那段零区是 `classes.dex`（压缩数据结束）与 `lib/arm64-v8a/libdexkit.so`（4096 对齐起点）之间的 padding，属正常。判完整看 `unzip -t` 与 dex LFH 声明的 `usize` 是否一致。
- `apkverify` 的 `verify_apk.py` 头部也会报「不是 zip 本地头」——因为 APK 有前置签名块解析逻辑，正常。

## 验证改动是否真的编进去（编译器级证据）

对比原包与 CI 包的 smali：

| 检查点 | 原始 26111701 | CI 构建 |
|---|---|---|
| `n40.smali` 含「当前环境不支持」 | 有 | **消失**（恒 false 被折叠，UI 分支整段删除） |
| `y10.b(Context)Z`（isBlocked） | 完整锁判定 | **方法不存在**（被内联） |
| `restrictedBoolean(...)` 调用形态 | `(restrictedUnlocked, setting)` 两参 | `rj.y(o6Var, kVar, z.b)` 单参（父开关已折叠成常量） |

⇒ 判据：**改动生效后代码反而变少**（R8 折叠常量分支）。不要拿「类还在不在」当唯一依据，`n40` 本身仍然存在（只是那段分支没了）。

## 装机验证（2026-12-07，已通过）

产物 `FA4TB_26112401_arm64-v8a-mod.apk` 在 NPatch 集成模式（local）下安装启用成功：

- 设置页版本行：`22.15.1.0正式版 26112401release` —— 与 `TARGET_TIEBA_VERSION_NAME` / `versionName` 一致
- `runtimeEnvironment`：`environmentRatingLevel: 2`、`patchMode: "local"`、`xposedFrameworkName: "NPatch"` v1.0.7(833)、`xposedApiVersion: "102"`
- **level 2 本应触发 `lockHiddenFeatures=true`，实际未锁** —— 解锁补丁按预期生效
- 功能开关全部可操作（非灰显），底部计数 `已拦截 广告:612 帖子:395` ⇒ hook 实际在跑

### 版本适配是硬精确匹配（易踩）

`host/.../HookSymbolResolver.kt`：

```kotlin
const val TARGET_TIEBA_VERSION_NAME = "22.15.1.0"
private const val MIN_TIEBA_VERSION_CODE = 370082048L
private const val MAX_TIEBA_VERSION_CODE = 370082048L   // 上下限同一个值
```

`MIN == MAX` ⇒ 贴吧 `longVersionCode` 不等于 `370082048` 就判 `UNSUPPORTED_VERSION`，全部功能停用、设置页提示未适配。
所以：**发布版 26111701 适配 22.14.1.0，`main`(26112401) 适配 22.15.1.0**，装错版本会「功能全废」而不是「部分失效」。换贴吧版本时必须同步改这两个常量和版本名，且符号扫描规则也跟着版本走，不能只放宽上下限。

