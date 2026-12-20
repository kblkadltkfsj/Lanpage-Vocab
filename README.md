# 背单词 · Lanpage Vocab

一款可以离线使用的英语单词自测工具。用 Android 手机或电脑浏览器就能练习，无需注册。

从内置的 816 道题里选出今天要背的词，先按题号过一遍，再打乱顺序检验自己。答错的词会进入错词本，连续答对两次后移出待练列表。

**[下载 Android v1.5 安装包](https://github.com/kblkadltkfsj/Lanpage-Vocab/raw/refs/heads/main/背单词-A56-全屏版-1.5.apk)** · [下载网页版（项目 ZIP）](https://github.com/kblkadltkfsj/Lanpage-Vocab/archive/refs/heads/main.zip) · [查看更新记录](CHANGELOG.md) · [反馈问题](https://github.com/kblkadltkfsj/Lanpage-Vocab/issues)

![从左到右依次为翻卡学习、今日任务和深色模式下的错词本](docs/preview.png)

## 开始使用

| 平台 | 使用方法 |
| --- | --- |
| Android 9 及以上 | 下载上方的 APK，在手机的「下载」文件夹中打开 `背单词-A56-全屏版-1.5.apk`，按系统提示安装。 |
| 电脑浏览器 | 下载并解压项目 ZIP，进入 `web` 文件夹，双击 `index.html`。无需安装开发工具。 |

如果在 GitHub 上点开 `index.html` 看到的是源码，请打开**解压后的本地文件**。练习和查词义都能离线进行，离线朗读需要设备已安装英语语音包。

## 试背前 30 题

1. 打开「学习」，在「今日任务」中点「选词创建」。
2. 选「前 30 题」，点「设为今日任务」，核对词表。
3. 选「按序背」。看到英文后先回想中文，再点「翻开看释义」。想自己输入答案时，切换到「打字」。
4. 完成一轮后点「打乱再背」。这一轮仍然只练刚选的 30 题。

也可以按题号添加多个范围，或逐个勾选单词。一次只保留一份今日任务，第二天还能接着背。换任务会保留错词本和历史记录。

### 按自己的节奏复习

- **固定顺序**按原始题号排列，每页 68 题，方便对照纸质词表。**随机顺序**会合并同一个词的释义，练到一半也能重新打乱剩余词条。
- **错词本**支持手动标记。想长期复习的词可以标星，即使连续答对，也会保留标记，直到你手动取消。
- **每日目标**按实际作答次数统计。可以调整目标题数，也可以在设置中切换浅色、深色或跟随系统。

## 导入自己的词表

在「词库」中点「导入 TXT」，选择文件或直接粘贴文本。每行写一个单词或短语，英文与中文之间用 **Tab 键**分隔，多个释义用 `/` 分隔。

```text
starlight	星光
look forward to	期待/盼望
moonlit	月光照耀的
```

[查看示例词表](examples/sample.txt) · [查看空白模板](examples/template.txt)

导入前可以预览新增数量、重复词和格式有误的行。确认后，新词会追加到词表末尾。支持 UTF-8 和 GBK 编码，推荐 UTF-8。单个 TXT 文件最大为 1 MiB，最多可添加 5,000 个自定义词。

## 换设备后继续学习

学习记录保存在当前浏览器或应用中，设备之间不会自动同步。**卸载应用、清除浏览器数据或移动网页文件前，请先导出记录。**

1. 在最近学习的设备上打开「记录」→「导出记录」，保存 JSON 文件。
2. 把文件传到新设备，打开「记录」→「导入续背」并选择文件。
3. 对照预览中的进度，确认后再导入。今日任务、学习位置、错词本和自定义词表会一起迁移。

> [!IMPORTANT]
> 导入会替换本机记录。如果选错文件，可在「记录」中点「恢复导入前的记录」撤销最近一次导入。JSON 含有个人学习数据，请勿将它上传到公开仓库或附在公开的 Issue 中。

## 本地开发

[网页应用](web/index.html) 使用原生 HTML、CSS 和 JavaScript。Android 版通过 [WebView](android/app/src/main/java/cn/lanpage/vocab/MainActivity.java) 加载网页，并提供语音朗读、文件读写、全屏和振动功能。修改网页后，重新构建 APK 即可将改动带到 Android 端。

在仓库根目录运行以下命令启动本地服务，然后访问 [http://127.0.0.1:8000/](http://127.0.0.1:8000/)。

```sh
python -m http.server 8000 --bind 127.0.0.1 --directory web
```

提交改动前，可用 Python 3.9+ 和 Node.js 20+ 检查词表、示例数据、Android XML 和 JavaScript 语法。

```sh
python scripts/check.py
```

Android 工程使用 JDK 17 和 Gradle 8.9。环境配置、调试包路径和手动测试步骤见 [构建指南](docs/BUILD.md)。推送和拉取请求会触发 [GitHub Actions 检查与构建](https://github.com/kblkadltkfsj/Lanpage-Vocab/actions/workflows/check.yml)。
