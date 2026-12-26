# 精选500题

老师发的题库和去年的期末复习题应该都有了，数据库用的是咱们平时的作业题以及这次的测试题，还把思维导图整理成了一些题；另外把题库里的填空题和简答题都改成单选或多选了，希望各位能爽刷
## 下载安装

**直接下载 APK：**

> ### 👉 [Chulaoshi500-v1.2.0.apk](https://github.com/MachinAAA/chulaoshi-500/releases/latest/download/Chulaoshi500-v1.2.0.apk)

- 全部版本与更新记录：[Releases](https://github.com/MachinAAA/chulaoshi-500/releases)
- 安装方式：下载后传到手机点开安装，按提示允许「安装未知来源应用」即可；无任何权限申请、无需联网。
- 包信息：`com.chjzh.quiz`，versionName 1.2.0，约 1.24 MB（平板、手机通用）。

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

## 功能

- **首页**：5 科（数据库 100 / 数据结构与算法 111 / 物联网 126 / 线代 100 / 计算机网络 100），显示题量与错题数，右上角音效开关。
- **开始刷题**：每科随机抽 32 题（25 单选 + 7 多选）。单选点选即判，多选勾完点「确定」。
  - 计分：单选 1 分；多选全对 2 分、漏选得 1 分、错选 0 分。原始分满分 39，成绩 = 原始分 ÷ 39 × 100，**85 分及格**。
  - 答对：绿色高亮 + 音效；答错：红色高亮 + 正确答案绿色 + 解析 + 自动进错题本。
- **顺序刷题**：按题库顺序一次刷完该科全部客观题（数据库 98 / 数据结构 99 / 物联网 126 / 线代 89 / 计网 96）；计分规则同上；退出自动保存进度与得分，下次进入从下一题继续；页头「重来」可清零从头刷。
- **题目总览**：一页按序看该科全部题目——题号、题型、题干、全部选项（正确项标绿打勾）、逐项解析、正确答案、整题解析、简答答案；顶部可按「全部 / 单选 / 多选 / 简答」筛选。
- **逐项解析**：全部 508 道选择/多选题、1945 个选项都写了「为什么对 / 为什么错」；判完题在反馈卡逐项列出并标注「（你选的）」，错题本详情、题目总览同步展示。
- **刷错题**：从本科目历史错题随机抽 32 题（不足全刷），结果展示**正确率**；答对只标「已订正」，不自动移除。
- **错题本**：Room(SQLite) 持久化，显示错误次数、最后答错时间、已订正/未订正，可按状态筛选、查看解析、移出、清空。
- **简答题特训**：卡片式只展示「题目 + 答案」，左右滑动切换（共 29 张；物联网无简答题，显示空状态）。
- **学习页**：各科专题按教材 / 网课的标准定义整理（定义 + 性质 / 步骤 / 对比，来源见 [`docs/03-学习页资料来源.md`](docs/03-学习页资料来源.md)）。其中「数据结构与算法」含 7 个专题，均配 Canvas 手绘矢量示意图，支持单步点击：折半查找、哈希表、邻接表与邻接矩阵、哈夫曼树与哈夫曼编码、线索二叉树、图的存储与邻接矩阵（有向带权图）、最小生成树 Prim / Kruskal。
- **平板适配**：按屏幕宽度自动切换（<600dp 手机 / 600–839dp 小平板·折叠屏 / ≥840dp 大平板），支持横竖屏旋转。宽屏首页与科目页 2 列、学习页「左列表 + 右正文」、错题本「左列表 + 右详情」，答题/总览/简答居中限宽不拉行。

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
  bank/optnotes/*.txt          逐项解析源（508 题）
  build_bank.py                合并校验并生成 questions.json
docs/                          设计走查、学习页资料来源、截图
```

## 题库说明

- 题目来自老师发的复习题，和课上讲的题，以及去年的期末复习题，还有自己从思维导图里抽出来的，经解析、改写、去重后入库。
- 五科题量：数据库 100、数据结构与算法 111、物联网 126、线代 100、计算机网络 100，合计 537；每科均满足单选≥25、多选≥7。
- `optionNotes`（v1.2 新增）：每题逐选项的对错原因，共 1945 条，可在 `tools/bank/optnotes/` 查看。

## 源码

环境：JDK 17+（本工程用 JDK 21 验证）、Android SDK（platform android-34、build-tools 34.0.0）、Gradle 8.11.1。

```bash
cd android
# 若 SDK 不在默认位置，先写 android/local.properties：sdk.dir=/path/to/Android/sdk
gradle :app:assembleRelease     # 产物：app/build/outputs/apk/release/app-release.apk
# 或 gradle :app:assembleDebug → app/build/outputs/apk/debug/app-debug.apk
```

或用 Android Studio 直接打开 `android/` 目录运行。`release` 构建开启了 R8 压缩与资源压缩，并复用 debug 签名，方便直接安装。

## 更新记录

- **v1.2.0（2026-12-26）**：新增顺序刷题（可续刷）、题目总览、逐项解析（1945 条）；平板自适应（宽屏双列/双栏）。
- **v1.1.0（2026-12-24）**：改名「褚老师精选500题」、大拇指图标；清理说明性文案；学习页按教材定义重写；R8 压缩（10.1MB→1.18MB）等性能优化。
- **v1.0.0（2026-12-24）**：首版（随机 32 题、错题本、刷错题、简答题特训、学习页 7 个示意图）。
