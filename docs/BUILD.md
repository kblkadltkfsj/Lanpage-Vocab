# 构建和验证

## 环境

- 网页直接打开即可。运行静态检查需要 Python 3.9 及以上、Node.js 20 及以上。
- Android 构建使用 JDK 17、Gradle 8.9、Android Gradle Plugin 8.7.3、Android SDK Platform 35 和 Build Tools 35.0.0。
- 最低版本为 Android 9（API 28）。建议使用最新版 Android System WebView。

## 本地构建

1. 在 Android Studio 的 SDK Manager 安装所需平台和构建工具。配置 ANDROID_HOME 或在 android/local.properties 设置本机 SDK 路径。
2. 使用本机 Gradle 8.9。工程未附带 Gradle Wrapper。首次构建需联网下载依赖。
3. 在仓库根目录运行以下命令。

~~~sh
python scripts/check.py
gradle -p android :app:assembleDebug
~~~

调试包位于 `android/app/build/outputs/apk/debug/app-debug.apk`。也可以在 GitHub 的 Actions 页面打开成功的「Check and build」任务，在 Artifacts 下载 lanpage-vocab-debug 并解压。构建配置见 [check.yml](../.github/workflows/check.yml)。

调试签名与正式签名通常不同。已安装正式版的设备建议使用另一台设备或模拟器测试。不同签名的同包名 APK 不能直接覆盖安装。卸载应用会移除本地数据，请先导出记录。

## 维护要点

- 只需修改 `web/index.html`，构建时 Gradle 会将 web 目录和原生 android.js 合并为应用资源。请保持 web 目录只含公开资源。
- 发布更新时递增 versionCode，同时更新 versionName。保持正式版包名和签名一致，才能覆盖安装。
- 发行 APK 可作为 GitHub Release 的附件单独发布。不要把密钥、密码、本机配置、个人记录提交进仓库。

## 手动回归检查

1. 固定顺序前四题依次为 reunite、practical、paint、deserve。切换翻卡和打字，题号应保持不变。
2. 选择前 30 题建立任务。打乱重背两轮，检查题号始终在 1～30 内。退出后检查普通学习的位置。
3. 导入 examples/sample.txt。全新词库应新增 3 条，再次导入应提示重复。
4. 标记一个词、答错一题，导出记录。换浏览器导入后检查进度、任务及错词本，再测试恢复导入前的记录。
5. Android 设备上检查键盘收起后的全屏、语音、震动开关和系统文件选择器。
