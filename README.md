# 精选500题

老师发的题库和去年的期末复习题应该都有了，数据库用的是咱们平时的作业题以及这次的测试题，还把思维导图整理成了一些题；另外把题库里的填空题和简答题都改成单选或多选了，希望各位能爽刷
## 下载安装

**Android 手机（APK）：**

> ### 👉 [Chulaoshi500-v1.3.0.apk](https://github.com/MachinAAA/chulaoshi-500/releases/latest/download/Chulaoshi500-v1.3.0.apk)

- 安装：下载后传到手机点开，按提示允许「安装未知来源应用」即可；无任何权限申请、无需联网。
- 包信息：`com.chjzh.quiz`，versionName 1.3.0，约 1.28 MB（手机、平板通用）。

**Windows 电脑（桌面版安装包 MSI）：**

> ### 👉 [Chulaoshi500-1.0.0.msi](https://github.com/MachinAAA/chulaoshi-500/releases/latest/download/Chulaoshi500-1.0.0.msi)

- 适用于 Windows 10 / 11（x64），约 60 MB。双击安装按向导完成即可（默认按当前用户安装，无需管理员权限），开始菜单与桌面会生成「褚老师精选500题」快捷方式。
- 与手机端同一个题库、同一套计分与错题规则，功能一致；界面按桌面重新设计：左侧导航（首页 / 学习页 / 错题本 / 设置）、宽屏两栏答题 + 右侧答题卡、可点击跳题。
- 键盘快捷键：`1~4` 选择选项、`← / →` 上一题 / 下一题（可回看已答题、跳过未答题）、`Enter` 确定 / 下一题 / 查看结果、`Esc` 退出练习。
- 错题本与顺序刷题进度保存在 `%APPDATA%\Chulaoshi500\data.json`，与手机互不相通。

**iPhone / iPad（网页版 PWA，免安装）：**

> ### 👉 [https://machinaaa.github.io/chulaoshi-500/](https://machinaaa.github.io/chulaoshi-500/)

- 用 **Safari** 打开上面的链接即可直接刷题，功能与 App 版对齐：666 题、随机 32 题、顺序刷题（按题存档可续刷）、刷错题、错题本、简答题特训、题目总览、学习页 7 个可单步演示的示意图、逐项解析、音效开关。
- 像 App 一样使用：Safari 底部「分享」→「添加到主屏幕」，之后从桌面图标全屏打开；首次打开后题库会离线缓存，**没有网络也能刷题**。
- 数据（错题本、顺序刷题存档）只保存在这台设备的浏览器里；清理 Safari 的网站数据会清空记录。
- 安卓手机同样可以用浏览器打开这个链接使用。

- 全部版本与更新记录：[Releases](https://github.com/MachinAAA/chulaoshi-500/releases)

## 截图

| 首页 | 答题（判对反馈） | 成绩页 |
|---|---|---|
| ![首页](docs/screens/v11-01-home.png) | ![答题](docs/screens/v11-05-quiz-correct.png) | ![成绩](docs/screens/v11-07-result.png) |

| 学习页（折半查找） | 简答题特训 | 应用图标 |
|---|---|---|
| ![学习页](docs/screens/v11-09-study-bs.png) | ![简答](docs/screens/v11-11-short.png) | ![图标](docs/screens/v11-02-launcher.png) |

| 顺序刷题 · 逐项解析 | 题目总览 | 平板学习页（双栏） |
|---|---|---|
| ![顺序刷题](docs/screens/v12-03-seq-feedback.png) | ![题目总览](docs/screens/v12-06-overview.png) | ![平板学习页](docs/screens/v12-12-tablet-study.png) |

| 平板首页（2 列） | 平板错题本（双栏） | 平板科目页（2 列） |
|---|---|---|
| ![平板首页](docs/screens/v12-10-tablet-home.png) | ![平板错题本](docs/screens/v12-13-tablet-wrongbook.png) | ![平板科目页](docs/screens/v12-11-tablet-subject.png) |

| 右滑回看已答题（只读） | 顺序刷题续刷后回看 | 新导入题的代码简答卡 |
|---|---|---|
| ![右滑回看](docs/screens/v13-04-swipe-back-q1.png) | ![续刷回看](docs/screens/v13-08-seq-resumed-back.png) | ![代码简答卡](docs/screens/v13-10-iot-short-code.png) |

### Windows 桌面版

| 首页 | 答题（答对 · 逐项解析） | 本次成绩 |
|---|---|---|
| ![桌面首页](docs/screens/desk-01-home.png) | ![桌面答题](docs/screens/desk-03-quiz.png) | ![桌面成绩](docs/screens/desk-05-result.png) |

| 多选题判错 | 学习页（最小生成树） | 简答题特训（代码等宽） |
|---|---|---|
| ![桌面多选](docs/screens/desk-04-multi.png) | ![桌面学习页](docs/screens/desk-06-study-mst.png) | ![桌面简答](docs/screens/desk-07-short-code.png) |

### iPhone 网页版（PWA）

| 首页 | 答题（答错反馈） | 错题详情 |
|---|---|---|
| ![网页首页](docs/screens/web-01-home.png) | ![网页答题](docs/screens/web-03-quiz.png) | ![网页错题详情](docs/screens/web-04-wrong-detail.png) |

| 简答题（代码等宽） | 学习页示意图（Kruskal） | 设置 |
|---|---|---|
| ![网页简答](docs/screens/web-05-short-code.png) | ![网页学习页](docs/screens/web-06-study-mst.png) | ![网页设置](docs/screens/web-07-settings.png) |

## 功能

- **首页**：5 科（数据库 100 / 数据结构与算法 111 / 物联网 216 / 线代 100 / 计算机网络 139，共 666 题），显示题量与错题数，右上角音效开关。
- **开始刷题**：每科随机抽 32 题（25 单选 + 7 多选）。单选点选即判，多选勾完点「确定」。
  - 计分：单选 1 分；多选全对 2 分、漏选得 1 分、错选 0 分。原始分满分 39，成绩 = 原始分 ÷ 39 × 100，**85 分及格**。
  - 答对：绿色高亮 + 音效；答错：红色高亮 + 正确答案绿色 + 解析 + 自动进错题本。
- **顺序刷题**：按题库顺序一次刷完该科全部客观题（数据库 98 / 数据结构 99 / 物联网 196 / 线代 89 / 计网 126）；计分规则同上；按题保存进度与得分，退出再进自动落在第一道未答题，已答题可回看；页头「重来」可清零从头刷；全部刷完后再进直接显示成绩页，成绩页「重新刷一遍」可无限次重刷。
- **左右滑动作答**：所有模式（随机 32 题 / 刷错题 / 顺序刷题）都支持滑动切题——向右滑看上一题、向左滑看下一题（无任何滑动提示文案）。已答过的题只读回看（保留你的选项、对错、正确答案、逐项解析，不能改答案）；未答题可正常作答，也允许先跳过未答题；多选题勾选未提交时滑走，回来仍保留已勾选项。**必须全部题目答完，底部按钮才变成「查看结果」**，之前绝不提前出分。
- **题目总览**：一页按序看该科全部题目——题号、题型、题干、全部选项（正确项标绿打勾）、逐项解析、正确答案、整题解析、简答答案；顶部可按「全部 / 单选 / 多选 / 简答」筛选。
- **逐项解析**：全部 608 道选择/多选题、2285 个选项都写了「为什么对 / 为什么错」；判完题在反馈卡逐项列出并标注「（你选的）」，错题本详情、题目总览同步展示。
- **刷错题**：从本科目历史错题随机抽 32 题（不足全刷），结果展示**正确率**；答对只标「已订正」，不自动移除。
- **错题本**：Room(SQLite) 持久化，显示错误次数、最后答错时间、已订正/未订正，可按状态筛选、查看解析、移出、清空。
- **简答题特训**：卡片式只展示「题目 + 答案」，左右滑动切换（共 29 张；物联网无简答题，显示空状态）。
- **学习页**：各科专题按教材 / 网课的标准定义整理（定义 + 性质 / 步骤 / 对比，来源见 [`docs/03-学习页资料来源.md`](docs/03-学习页资料来源.md)）。其中「数据结构与算法」含 7 个专题，均配 Canvas 手绘矢量示意图，支持单步点击：折半查找、哈希表、邻接表与邻接矩阵、哈夫曼树与哈夫曼编码、线索二叉树、图的存储与邻接矩阵（有向带权图）、最小生成树 Prim / Kruskal。
- **平板适配**：按屏幕宽度自动切换（<600dp 手机 / 600–839dp 小平板·折叠屏 / ≥840dp 大平板），支持横竖屏旋转。宽屏首页与科目页 2 列、学习页「左列表 + 右正文」、错题本「左列表 + 右详情」，答题/总览/简答居中限宽不拉行。
- **Windows 桌面版（v1.0.0）**：Kotlin + Compose Multiplatform 原生程序，功能与 Android 版一致。左侧导航（首页 / 学习页 / 错题本 / 设置），首页科目 2 列卡片、科目页主操作 + 其他练习 3 列、答题页「左题目 + 右答题卡 / 统计」、成绩页「左成绩卡 + 右错题清单」、学习页「左专题 + 右正文」、错题本双栏详情；鼠标悬停提示，键盘 `1~4` / `←→` / `Enter` / `Esc` 全流程可用；设置页可查看数据文件位置、清空错题与顺序刷题存档、查看快捷键。
- **iPhone / 安卓 网页版 PWA（v1.0.0）**：手机优先的网页应用，可「添加到主屏幕」独立窗口运行；Service Worker 离线缓存题库与页面；返回手势可逐级返回（先关弹层再返回上一页）；其余规则、界面语言与 App 版一致，数据只存浏览器本地。

## 项目结构

```
android/                       
  app/src/main/assets/questions.json   
  app/src/main/java/com/chjzh/quiz/
    MainActivity.kt             单 Activity + 手写导航栈 + AnimatedContent
    data/                       Bank(题库解析)、WrongRepo(Room)、SoundFx(SoundPool)
    ui/                         Components / HomeScreens / QuizScreen / OverviewScreen / ReviewScreens / StudyScreens / theme
    study/                      StudyContent、Diagrams
  app/src/main/res/raw/         合成音效 sfx_correct.wav / sfx_wrong.wav
tools/                         
  bank/*.tsv                   五科题库源
  bank/optnotes/*.txt          逐项解析源（608 题）
  build_bank.py                合并校验并生成 questions.json
desktop/                       Windows 桌面版源码（Kotlin 2.0.21 + Compose Multiplatform 1.7.3，JVM 21）
  src/main/kotlin/com/chjzh/quiz/desktop/   Main（侧栏 + 导航栈 + 按键路由）、Store（本地数据 + 音效）、Model、Keys
  src/main/kotlin/com/chjzh/quiz/ui/        HomeScreens / QuizScreen / ReviewScreens / StudyScreens / OverviewScreen / Components / theme
  src/main/kotlin/com/chjzh/quiz/study/     StudyContent、Diagrams（Canvas 示意图，跨平台文字测量）
  icons/app.ico                安装包与窗口图标；build.gradle.kts 用 jpackage 生成 MSI
web/                           网页版 PWA 源文件（index.html / app.js / style.css / diagrams.js / study.js / sw.js / manifest）
docs/                          设计走查、学习页资料来源、截图；同时是 GitHub Pages 站点根目录（网页版即 docs/ 下的静态文件）
```

## 题库说明

- 题目来自老师发的复习题，和课上讲的题，以及去年的期末复习题，还有自己从思维导图里抽出来的，经解析、改写、去重后入库。
- 五科题量：数据库 100、数据结构与算法 111、物联网 216、线代 100、计算机网络 139，合计 666；每科均满足单选≥25、多选≥7。
- v1.3.0 新导入：`物联网补考题库.docx`（单选20/判断15/简答3/编程3/设计1 → 42 题）、`物联网技术及应用-题库.docx`（选择10/填空10/判断15/简答3/程序4/论述6 → 实际 48 题）、`2026年《计算机网络》复习题.docx`（填空15/单选15/综合分析4/综合应用5 → 39 题，原文件无答案，已逐题解答）。
- `optionNotes`（v1.2 新增，v1.3 扩充）：每题逐选项的对错原因，共 2285 条，可在 `tools/bank/optnotes/` 查看。

## 源码

环境：JDK 17+（本工程用 JDK 21 验证）、Android SDK（platform android-34、build-tools 34.0.0）、Gradle 8.11.1。

```bash
cd android
# 若 SDK 不在默认位置，先写 android/local.properties：sdk.dir=/path/to/Android/sdk
gradle :app:assembleRelease     # 产物：app/build/outputs/apk/release/app-release.apk
# 或 gradle :app:assembleDebug → app/build/outputs/apk/debug/app-debug.apk
```

或用 Android Studio 直接打开 `android/` 目录运行。`release` 构建开启了 R8 压缩与资源压缩，并复用 debug 签名，方便直接安装。

Windows 桌面版（需 JDK 21）：

```bash
cd desktop
gradle run            # 本地运行
gradle packageMsi     # 生成 build/compose/binaries/main/msi/Chulaoshi500-1.0.0.msi（jpackage 需要 WiX 3.11）
# 离线或下载慢时：把 WiX 3.11 解压到任意目录，设环境变量 WIX_PATH 指向其中的 bin 目录再执行
```

网页版为纯静态文件（无构建步骤）：开发时 `cd web && python -m http.server 8000`，发布时把 `web/` 下全部文件复制到 `docs/`（已复制好的就是当前线上版本）。修改了缓存文件后请把 `web/sw.js` 里的 `CACHE` 版本号 +1，用户下次打开自动更新。

## 更新记录

- **桌面版 v1.0.0 / 网页版 v1.0.0（2026-12-27）**：新增 Windows 桌面版安装包（Kotlin + Compose Multiplatform：左侧导航、宽屏两栏答题 + 答题卡、成绩页双栏、学习页双栏、键盘快捷键、音效与本地数据）和 iPhone / 安卓通用网页版 PWA（添加到主屏幕、离线可用、与 App 版功能对齐）；两端与 Android v1.3.0 使用同一份 666 题题库与同一套计分、错题本、顺序刷题规则，数据各自保存在本机。
- **v1.3.0（2026-12-27）**：新导入三份 docx 题库（共 129 题：100 客观题 + 29 简答卡），题库 537→666 题、逐项解析 1945→2285 条；答题页支持左右滑动切换（已答只读回看、可跳过未答、多选暂存），全部答完才能查看结果；顺序刷题改为按题存档（可回看已答题，全刷完后可反复「重新刷一遍」）。
- **v1.2.0（2026-12-26）**：新增顺序刷题（可续刷）、题目总览、逐项解析（1945 条）；平板自适应（宽屏双列/双栏）。
- **v1.1.0（2026-12-24）**：改名「褚老师精选500题」、大拇指图标；清理说明性文案；学习页按教材定义重写；R8 压缩（10.1MB→1.18MB）等性能优化。
- **v1.0.0（2026-12-24）**：首版（随机 32 题、错题本、刷错题、简答题特训、学习页 7 个示意图）。
