# 精选500题

老师发的题库和去年的期末复习题应该都有了，数据库用的是咱们平时的作业题以及这次的测试题，还把思维导图整理成了一些题；另外把题库里的填空题和简答题都改成单选或多选了，希望各位能爽刷
## 下载安装

**直接下载 APK：**

> ### 👉 [Chulaoshi500-v1.1.0.apk](https://github.com/MachinAAA/chulaoshi-500/releases/latest/download/Chulaoshi500-v1.1.0.apk)

- 全部版本与更新记录：[Releases](https://github.com/MachinAAA/chulaoshi-500/releases)
- 安装方式：下载后传到手机点开安装，按提示允许「安装未知来源应用」即可；无任何权限申请、无需联网。
- 包信息：`com.chjzh.quiz`，versionName 1.1.0，约 1.18 MB。

## 截图

| 首页 | 答题（判对反馈） | 成绩页 |
|---|---|---|
| ![首页](docs/screens/v11-01-home.png) | ![答题](docs/screens/v11-05-quiz-correct.png) | ![成绩](docs/screens/v11-07-result.png) |

| 学习页（折半查找） | 简答题特训 | 应用图标 |
|---|---|---|
| ![学习页](docs/screens/v11-09-study-bs.png) | ![简答](docs/screens/v11-11-short.png) | ![图标](docs/screens/v11-02-launcher.png) |

## 功能

- **首页**：5 科（数据库 100 / 数据结构与算法 111 / 物联网 126 / 线代 100 / 计算机网络 100），显示题量与错题数，右上角音效开关。
- **开始刷题**：每科随机抽 32 题（25 单选 + 7 多选）。单选点选即判，多选勾完点「确定」。
  - 计分：单选 1 分；多选全对 2 分、漏选得 1 分、错选 0 分。原始分满分 39，成绩 = 原始分 ÷ 39 × 100，**85 分及格**。
  - 答对：绿色高亮 + 音效；答错：红色高亮 + 正确答案绿色 + 解析 + 自动进错题本。
- **刷错题**：从本科目历史错题随机抽 32 题（不足全刷），结果展示**正确率**；答对只标「已订正」，不自动移除。
- **错题本**：Room(SQLite) 持久化，显示错误次数、最后答错时间、已订正/未订正，可按状态筛选、查看解析、移出、清空。
- **简答题特训**：卡片式只展示「题目 + 答案」，左右滑动切换（共 29 张；物联网无简答题，显示空状态）。
- **学习页**：各科专题按教材 / 网课的标准定义整理（定义 + 性质 / 步骤 / 对比，来源见 [`docs/03-学习页资料来源.md`](docs/03-学习页资料来源.md)）。其中「数据结构与算法」含 7 个专题，均配 Canvas 手绘矢量示意图，支持单步点击：折半查找、哈希表、邻接表与邻接矩阵、哈夫曼树与哈夫曼编码、线索二叉树、图的存储与邻接矩阵（有向带权图）、最小生成树 Prim / Kruskal。

## 项目结构

```
android/                       
  app/src/main/assets/questions.json   
  app/src/main/java/com/chjzh/quiz/
    MainActivity.kt             单 Activity + 手写导航栈 + AnimatedContent
    data/                       Bank(题库解析)、WrongRepo(Room)、SoundFx(SoundPool)
    ui/                         HomeScreens / QuizScreen / ReviewScreens / StudyScreens / Components / theme
    study/                      StudyContent、Diagrams
  app/src/main/res/raw/         合成音效 sfx_correct.wav / sfx_wrong.wav
tools/                         
  bank/*.tsv                   
  build_bank.py                
docs/                           
```

## 题库说明

- 题目来自老师发的复习题，和课上讲的题，以及去年的期末复习题，还有自己从思维导图里抽出来的，经解析、改写、去重后入库。
- 五科题量：数据库 100、数据结构与算法 111、物联网 126、线代 100、计算机网络 100，合计 537；每科均满足单选≥25、多选≥7。

## 源码

环境：JDK 17+（本工程用 JDK 21 验证）、Android SDK（platform android-34、build-tools 34.0.0）、Gradle 8.11.1。

```bash
cd android
# 若 SDK 不在默认位置，先写 android/local.properties：sdk.dir=/path/to/Android/sdk
gradle :app:assembleRelease     # 产物：app/build/outputs/apk/release/app-release.apk
# 或 gradle :app:assembleDebug → app/build/outputs/apk/debug/app-debug.apk
```

或用 Android Studio 直接打开 `android/` 目录运行。`release` 构建开启了 R8 压缩与资源压缩，并复用 debug 签名，方便直接安装。

