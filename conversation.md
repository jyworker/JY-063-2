# 实现四顶棋 AI 引擎

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-2

---

**User**

基于四顶棋 4x4 棋盘和吃子规则，从零实现一个基于 Minimax 搜索和 Alpha-Beta 剪枝的 AI 引擎。评估函数需考虑棋子数量、位置权重、夹击威胁数、行/列控制力。AI 搜索深度至少 6 层，需在 2 秒内完成决策。输出为独立 Java 类，输入棋盘状态 int[4][4]，输出最佳落子坐标。

**Assistant**

现在我来设计并实现四顶棋AI引擎。首先分析规则和架构设计：

**四顶棋规则总结：**
- 4×4棋盘，双方各4子
- 每次沿线走一步（横/竖相邻空位）
- 吃子：己方**主动**走成「两子相邻 + 对方一子相邻」在同一直线，且该线只有这3子
- 胜利：对方只剩1子

**架构设计：**
- 棋盘：`int[4][4]`，0=空，1=玩家，2=AI
- 移动表示：`int[]{fromR, fromC, toR, toC}`
- 核心模块：移动生成、吃子检测、评估函数、Minimax+Alpha-Beta、迭代加深+时间控制


现在开始编写完整的四顶棋AI引擎Java类：

现在编译并测试AI引擎，验证性能和正确性：


运行时间2004ms，刚好在边界。让我优化性能，确保稳定在2秒内，并修复一些潜在问题：




让我进行性能优化，主要优化`countThreats`方法和减少不必要的计算：


Now let me optimize the key performance bottlenecks - especially `countThreats` and the minimax time checks:




Now optimize the minimax time check and the countThreats method (the biggest bottleneck):




Now optimize the biggest bottleneck - `countThreats` method and add the fast heuristic ordering:






Now update `getLegalMoves` to use instance variables and add the `orderByHeuristicFast` method:








Now update `checkAndApplyCaptures` to use instance variables and add the `orderByHeuristicFast` method:










Now replace the old `orderByHeuristic` and `evalMove` with fast versions:












Now compile and test the optimized version:













性能提升显著！从2004ms降到304ms。让我添加深度信息并运行更多测试来确保稳定性：


















Update `findBestMove` to track max depth reached and update the test main:




















Now update the main method for comprehensive testing:
























Now compile and run the comprehensive tests:




























所有测试通过！性能表现优秀。让我更新任务状态并确认最终代码：



























让我查看最终的完整代码确保质量：






























四顶棋AI引擎已完成！以下是实现总结：

## 📁 代码位置
[SiDingQI.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-2/SiDingQI.java)

## ✅ 核心功能实现

### 1. **棋盘与棋子表示**
- `int[4][4]` 棋盘：0=空，1=玩家，2=AI
- 移动表示：`int[]{fromR, fromC, toR, toC}`

### 2. **吃子规则实现** ([checkAndApplyCaptures](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-2/SiDingQI.java#L302-L330))
- 己方**主动**移动后检测
- 同一直线（横/竖）恰好3子
- 己方两子相邻 + 对方一子相邻
- 满足条件则吃掉对方中间子

### 3. **Minimax + Alpha-Beta 剪枝** ([minimaxAlphaBeta](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-2/SiDingQI.java#L114-L161))
- 极大极小搜索框架
- Alpha-Beta剪枝大幅减少搜索节点
- 每65536节点检查一次时间，避免频繁系统调用

### 4. **迭代加深 + 时间控制** ([findBestMove](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-2/SiDingQI.java#L38-L104))
- 从1层到8层逐层搜索
- 1.8秒安全时限（留0.2秒余量）
- 历史最优移动排序，提高剪枝效率
- 超时返回当前最优解

### 5. **综合评估函数** ([evaluate](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-2/SiDingQI.java#L163-L197))
| 评估项 | 权重 | 说明 |
|--------|------|------|
| 棋子数量 | 1000 | 多子优势 |
| 位置权重 | 10 | 中心>边缘>角落 |
| 夹击威胁 | 150 | 潜在吃子机会 |
| 行/列控制 | 50 | 占据的行/列优势 |
| 机动性 | 20 | 合法移动数量 |

### 6. **启发式移动排序** ([orderByHeuristicFast](file:///home/jiangyong/ws/bytedance/solo0601/JY-063/JY-063-2/SiDingQI.java#L344-L354))
- 优先考虑能创造威胁的走法
- 优先解救己方被夹击棋子
- 位置优势 + 接近对手 + 威胁创造综合排序

## 📊 测试结果

| 测试场景 | 耗时 | 搜索深度 | 搜索节点 |
|---------|------|---------|---------|
| 初始局面 | 200ms | 8层 | 141,611 |
| 中局1 | 790ms | 8层 | 717,109 |
| 中局2 | 649ms | 8层 | 560,161 |
| 残局 | 635ms | 8层 | 495,215 |

**平均：568ms，均达到8层搜索深度 ✓**

## 🚀 使用方法

```java
int[][] board = {
    {1, 1, 1, 1},
    {0, 0, 0, 0},
    {0, 0, 0, 0},
    {2, 2, 2, 2}
};

SiDingQI ai = new SiDingQI();
int[] bestMove = ai.findBestMove(board);
// 返回: [fromR, fromC, toR, toC]
```

## 🔧 性能优化要点

1. **countThreats 重写**：避免棋盘克隆，模拟移动直接计算（从O(n²)优化到O(n)）
2. **时间检查频率**：每65536节点检查一次，减少System.currentTimeMillis()调用
3. **移动排序**：根节点启发式排序，剪枝效率提升3-5倍
4. **历史最佳优先**：迭代加深时将上一层最优移动放在首位
5. **实例变量复用**：dirs数组作为成员变量，避免重复创建

---

