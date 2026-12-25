# P-X · Orbit 值得解决什么问题？

2026-12-25 启动，基线 [2b7b4e8](https://github.com/zhangqizong6/ai-foundation-orbit/tree/2b7b4e82971e6d9c8dcb914b8f2a0920cdae54dc)。本阶段允许保留、缩小、替换或结束原方案。下文的优先级、周期和门槛均为实验建议，尚未选定产品。

## 01　已有工具能做什么

| 公开资料 | 已覆盖的任务 | 对选题的影响 |
| --- | --- | --- |
| [GitHub Copilot Spaces](https://docs.github.com/en/copilot/concepts/prompting-and-context/spaces) 与 [Memory](https://docs.github.com/en/copilot/concepts/prompting-and-context/copilot-memory) | 跟随 GitHub 来源更新，复用仓库记忆时检查引用 | 项目问答和引用核验已有强对照 |
| [通义灵码](https://help.aliyun.com/zh/lingma/added-memory-ability) | 整理与更新个人、工程和问题相关记忆 | 单靠跨会话记忆难以说明价值 |
| [Graphiti](https://github.com/getzep/graphiti) | 跟踪事实变化、时间与来源 | 有实际历史查询需求时再评估复用 |
| [docdiff](https://github.com/StevenBock/docdiff) | 根据显式关联和代码变更发现待复核文档 | 必须与低成本文件或区域规则比较 |

这是公开能力核对，未实测各工具。不能据此断言它们无法解决下述任务。

## 02　从岗位交付倒推个人产品

2026-12-25 查阅广深招聘材料。下列五个样本涉及四家企业，盈达查阅职位正文，其余采用招聘页公开索引摘要。包含较早职位和校招，未确认仍可投递。样本用于区分工作内容，不能据此估算岗位占比、语言份额或用户付费意愿。

| 招聘材料 | 实际交付 | 可在 GitHub 验证的能力 |
| --- | --- | --- |
| [深圳盈达 · 大模型应用开发，社招](https://idata.zhiye.com/zpdetail/190806713?p=1%5E4) | 企业应用接入、对话与流程控制，涉及 Python 和 Web 全栈 | 完整界面、API、状态管理和异常恢复 |
| [深圳盈峰 · AI 大模型应用，3–5 年](https://infore.zhiye.com/custom/socialxq?hideAll=true&jc=1&jobAdId=adfbd407-07aa-4a3a-b880-1ea8dbfc9fb4) | 检索、工具、Python 服务与效果对照，另有学历要求 | 对照实验、任务成功率与成本 |
| [广州微信小微 · 后台评测，3 年以上](https://careers.tencent.com/jobdesc.html?postId=2130201868272578560) | 自动评测流水线、数据集与结果分析，涉及 Python、Next.js 和后端语言，接受 Java | 固定样本、失败复现、回归报告 |
| [广州中海达 · Agent 开发，校招](https://zhdgps.zhiye.com/zpdetail/151239771?d=-1&r=-1) | 拆解业务，划分程序、工作流、模型与人工职责，强调 Java | 能演示完整任务，并解释每个技术选择 |
| [广州微信小程序 · 智能体算法](https://careers.tencent.com/zh-cn/jobdesc.html?postId=2095418906612248576) | 监督微调、强化学习、执行质量评估 | 训练实验与算法能力，区别于应用工程 |

**定位建议**　先面向能独立交付业务应用、能够验证效果的 AI 应用工程师。训练、评测和应用岗位可能共享 Agent 关键词，筛选时以职责为准。语言跟随目标岗位和实际实现成本选择。暂不迁移现有工程。

### 一个可自用的候选产品 · 岗位研究助手

目标用户每周要决定哪些职位值得投入时间、哪些技能值得补。第一版让用户导入自己收集的岗位正文和一份可公开的项目经历，输出有原句依据的候选清单，标出硬条件、已证明的能力、待核实项和未覆盖要求。保留人工纠正并比较下一周的变化。仅使用合成或获准公开的示例，个人材料默认不进仓库。

- 程序负责去重、日期与明确条件过滤。模型提取职责、证据和不确定项。学历或年限无法核实时保留未知。
- 固定工作流先完成一轮对照。只有需要根据结果动态查证时，才尝试 [Agent 循环](https://www.anthropic.com/research/building-effective-agents)。程序限定可用工具、读取范围、预算和停止条件。候选工具可读取职位原文、查询已授权项目证据、比较历史版本。缺少依据时请求用户补充，禁止自动投递。
- 最先比较手工清单、通用助手一次分析、带证据复核的工作流。用同一批材料统计硬条件误判、无根据结论、总复核时间和调用成本。若固定流程已经足够，就不额外引入 Agent。
- GitHub 首页应提供短演示、可复现样例、运行入口、一次失败回放和实际测量结果。这里尚无实测值，产品题目仍待确认。

## 03–04　早期候选方向与复盘

| 候选 | 使用时刻与产出 | 最便宜的替代方案 | 取舍 |
| --- | --- | --- | --- |
| 项目恢复 | 中断后给出当前进度、阻塞和下一步 | ROADMAP + GitHub 状态 + 现有助手 | 先当对照，已有流程可用 |
| 工程结论复核 | Review 时标出哪句旧结论已失效、哪部分仍可保留，并给出对应版本的证据 | 文件关联规则 + 通用助手阅读 diff | 已回放，暂缺实际返工证据 |
| 个人技术研究助手 | 新技术发布时说明是否值得修改已有项目 | 现有订阅和手工筛选 | 暂缓，实际采用效果需要更长观察期 |

**最大未知**　只有少数决定写进过文档时，维护结论清单的成本可能超过复核收益。若简单规则和现有助手已经足够，交付一份审查模板即可。不要为沿用历史代码而继续造框架。

## 05　首个可验证假设

开发者在 Review 时，能否用更少时间准确判断旧设计结论是否仍然成立？第一版只读一个 PR、相关源码和几条已有陈述。每条输出原句、状态、依据和最小修改建议。状态分为已失效、仍成立、证据不足。禁止用后来的 main 回答历史时点的问题。

### 三次历史变更的人工核对

以下五句为根据历史代码整理的测试陈述，非原文引述。变更前后的链接固定到对应提交。它们用于校准判定标准，不计入盲测。

| 变更 | 待核对陈述 | 人工判定与证据 |
| --- | --- | --- |
| [#5](https://github.com/zhangqizong6/ai-foundation-orbit/pull/5) | 请求创建后追加的消息会进入本轮 | 已失效。构造器改为复制上下文。[变更前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/debd90e9ac891faed6a230f2a7b45cd45210d6b2/ai-llm/src/main/java/com/foundation/ai/llm/chat/ChatRequest.java) / [变更后](https://github.com/zhangqizong6/ai-foundation-orbit/blob/8df35ed96266db42900a68ad53f2fc87c0711cf0/ai-llm/src/main/java/com/foundation/ai/llm/chat/ChatRequest.java) |
| #5 | 构造器保存传入的 ChatOptions 引用 | 仍成立。两版均直接赋值。[变更前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/debd90e9ac891faed6a230f2a7b45cd45210d6b2/ai-llm/src/main/java/com/foundation/ai/llm/chat/ChatRequest.java) / [变更后](https://github.com/zhangqizong6/ai-foundation-orbit/blob/8df35ed96266db42900a68ad53f2fc87c0711cf0/ai-llm/src/main/java/com/foundation/ai/llm/chat/ChatRequest.java) |
| [#6](https://github.com/zhangqizong6/ai-foundation-orbit/pull/6) | 请求发给远端的模型名总等于业务 ID | 已失效。请求映射改用 remoteModel。[变更前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/8df35ed96266db42900a68ad53f2fc87c0711cf0/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatModel.java) / [变更后](https://github.com/zhangqizong6/ai-foundation-orbit/blob/1785f2d927e2be73e3769c2dc07bab19e7cd0aed/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatModel.java) |
| #6 | 响应映射保留业务 modelId | 仍成立。响应映射的实参未改。[变更前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/8df35ed96266db42900a68ad53f2fc87c0711cf0/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatModel.java) / [变更后](https://github.com/zhangqizong6/ai-foundation-orbit/blob/1785f2d927e2be73e3769c2dc07bab19e7cd0aed/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatModel.java) |
| [#8](https://github.com/zhangqizong6/ai-foundation-orbit/pull/8) | 新规划已降低线上问答延迟 | 证据不足。该次变更仅有文档，未给出测量结果。[差异](https://github.com/zhangqizong6/ai-foundation-orbit/pull/8/files) |

**初步发现**　前四条都命中了被修改的文件，只有两条需要改写。若粗略地把文件变更等同于结论失效，会多报两条。该组样例经过挑选，只能说明问题可能发生，不能推断发生频率，也没有测量任何 AI 工具的效果。

### PX-03 · 用真实审查记录检查需求

**结论（2026-12-25）**　先保留复核模板，暂停独立工具开发。历史陈述的适用范围确实会变化。暂未找到两次由误用旧结论引起的错误操作或返工，尚无依据投入盲测和产品化。

**材料与方法**　从 [P1 审查原文](https://github.com/zhangqizong6/ai-foundation-orbit/blob/894ab87294f38fa9e47c550d0156a7d84e880831/docs/P1-architecture-review.md) 选取四处未用作上轮示例的陈述，分别核对文中指定的 `17c4dd2` 和 `2b7b4e8`。另查 #1–#4、#7 的说明、评论和评审记录。下表只列原句片段。静态阅读未计时，未运行服务，未覆盖线下反馈。已读答案的材料不再用于盲测。

| P1 原句片段 | 用于当前代码时 | 版本证据 |
| --- | --- | --- |
| DefaultChatClient 依赖组件扫描 | 已改变。默认客户端改为条件装配，应用可自行提供实现 | [当时](https://github.com/zhangqizong6/ai-foundation-orbit/blob/17c4dd21cb940c0764d911aa94d2e0f6a46fa3b1/ai-llm/src/main/java/com/foundation/ai/llm/client/DefaultChatClient.java) / [当前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/2b7b4e82971e6d9c8dcb914b8f2a0920cdae54dc/ai-llm/src/main/java/com/foundation/ai/llm/client/DefaultChatClient.java) · [#1](https://github.com/zhangqizong6/ai-foundation-orbit/pull/1) |
| 找不到时抛 IllegalArgumentException | 已改变。未知模型是 ChatException 的 MODEL_NOT_FOUND。构造器参数校验仍可能抛 IllegalArgumentException | [当时](https://github.com/zhangqizong6/ai-foundation-orbit/blob/17c4dd21cb940c0764d911aa94d2e0f6a46fa3b1/ai-llm/src/main/java/com/foundation/ai/llm/client/DefaultChatClient.java) / [当前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/2b7b4e82971e6d9c8dcb914b8f2a0920cdae54dc/ai-llm/src/main/java/com/foundation/ai/llm/client/DefaultChatClient.java) · [异常决策](https://github.com/zhangqizong6/ai-foundation-orbit/blob/2b7b4e82971e6d9c8dcb914b8f2a0920cdae54dc/docs/adr/0001-chat-errors.md) |
| 首项为 null 会空指针 | 已改变。转换逻辑移入 Mapper，显式检查空候选并报告 INVALID_RESPONSE | [当时](https://github.com/zhangqizong6/ai-foundation-orbit/blob/17c4dd21cb940c0764d911aa94d2e0f6a46fa3b1/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatModel.java) / [当前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/2b7b4e82971e6d9c8dcb914b8f2a0920cdae54dc/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatMapper.java) |
| 缺失 usage 时三个计数均为 null | 仍成立。映射移到了新类，缺失值语义保留 | [当时](https://github.com/zhangqizong6/ai-foundation-orbit/blob/17c4dd21cb940c0764d911aa94d2e0f6a46fa3b1/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatModel.java) / [当前](https://github.com/zhangqizong6/ai-foundation-orbit/blob/2b7b4e82971e6d9c8dcb914b8f2a0920cdae54dc/ai-llm/src/main/java/com/foundation/ai/llm/provider/openai/OpenAiChatMapper.java) |

P1 已注明审查基线，保留原文才便于追溯当时的决策。上述三处行为变化来自同一份报告，不能算作三次真实误导。若只需复盘学习，可直接复用表格格式，记录当时结论、当前行为和版本证据。

### PX-04 · 已讨论的项目恢复场景（暂缓）

如重启「项目恢复」场景，先用现有 GitHub 与 ROADMAP。恢复任务时只报告主线事实、待审决定和下一步。以 #9 为例，主线仍有 P3 规划，分支提出 P-X，任务负责人已决定暂停 P3 编码。不能把未合并的提案写成已交付功能，也不能忽略已经明确的暂停决定。

后续观察真实接续中是否需要重新解释决定、是否误开任务、是否重复查找依据，记录纠正内容与实际耗时。若现有资料能直接恢复，沿用现有工作方式；若同类问题反复出现，先修正规则或文档，再评估自动化。此项不预设产品方向。

## 06　工程结论复核的两周验证草案（暂缓，满足需求门槛后再启用）

1. **第 1–3 天，检查需求。** 从其他历史 PR 或新任务中找出真实存在的文档、评审意见或交接记录。记录原句、版本和复核耗时。若找不到至少两次值得处理的真实误导，暂停产品化，保留审查清单。
2. **第 4–7 天，建立对照。** 准备至少 12 条未用过的陈述，覆盖三种状态。先由人查证并封存答案。对照 A 使用当前 Review 流程，对照 B 使用同一模型直接读取材料。实验组增加逐条核对前后版本的模板。固定材料、工具权限和模型，记录从准备材料到确认结论的总耗时。测试输入不得包含答案。
3. **第 2 周，决定去留。** 交错分配难度相近的案例，避免同一人连续复看答案。记录正确数、误改仍有效结论数、无依据断言数、每条耗时及维护成本。与准确性达标的较快对照比较。建议继续门槛为至少 10/12 正确、零伪造引用、零误改有效结论、总耗时降低至少 25%，并在下一次真实 Review 中愿意复用。小样本只决定下一轮投入。
4. 若模板已解决问题，保留模板。若取证耗时占主导且经常重复，才试做一个只读工具，输入 PR 与原句，输出 Markdown 复核表。若收益不足，停止此方向并重新选题。

### 可直接试用的复核模板

> 给定 PR 的基线、合并提交和待核实原句，先找变更前的依据，再检查变更后的对应行为。将复合句拆成独立判断。逐条给出原句、已失效／仍成立／证据不足、固定版本链接和最小改写。查不到证据就说明缺什么。不要改动源文件。

## 07　技术选择延后

确认任务价值后再定 JDK、框架和部署方式。继续使用现有模块、调用成熟库、另起最小实现都可以。除非实验出现明确的检索瓶颈，暂不引入向量数据库、记忆服务或独立的 Embedding 模块。P-X 结束时记录继续、转向或停止的依据，再更新总路线。
