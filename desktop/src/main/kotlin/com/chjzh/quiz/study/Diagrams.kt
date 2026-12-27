package com.chjzh.quiz.study

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.ui.theme.AppFont
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.T
import com.chjzh.quiz.ui.theme.Ramp

/* ---------------- 通用绘制工具 ---------------- */

private enum class HA { LEFT, CENTER, RIGHT }

/** 跨平台文字测量器：由 DCanvas 在组合时注入，供 DrawScope.txt 在画布上绘制文字。 */
private var measurer: TextMeasurer? = null

@Composable
private fun DCanvas(modifier: Modifier, onDraw: DrawScope.() -> Unit) {
    val m = rememberTextMeasurer()
    measurer = m
    Canvas(modifier) { onDraw() }
}

/** 在画布上绘制单行文字（(x, y) 为文字框中心；ha 控制水平对齐）。 */
private fun DrawScope.txt(text: String, x: Float, y: Float, sizeSp: Float, color: Color, bold: Boolean = false, ha: HA = HA.CENTER) {
    val m = measurer ?: return
    val res = m.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = sizeSp.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontFamily = AppFont,
        ),
        maxLines = 1,
        softWrap = false,
    )
    val w = res.size.width.toFloat()
    val h = res.size.height.toFloat()
    val left = when (ha) { HA.LEFT -> x; HA.RIGHT -> x - w; else -> x - w / 2f }
    drawText(res, topLeft = Offset(left, y - h / 2f))
}

private fun DrawScope.roundBox(cx: Float, cy: Float, w: Float, h: Float, r: Float, bg: Color, border: Color? = null, borderW: Float = 1.5f) {
    drawRoundRect(bg, Offset(cx - w / 2, cy - h / 2), Size(w, h), CornerRadius(r, r))
    if (border != null) drawRoundRect(border, Offset(cx - w / 2, cy - h / 2), Size(w, h), CornerRadius(r, r), style = Stroke(borderW))
}

private fun DrawScope.circleNode(cx: Float, cy: Float, r: Float, bg: Color, border: Color?, borderW: Float = 2f) {
    drawCircle(bg, r, Offset(cx, cy))
    if (border != null) drawCircle(border, r, Offset(cx, cy), style = Stroke(borderW))
}

private fun DrawScope.arrowLine(from: Offset, to: Offset, color: Color, width: Float, dashed: Boolean = false, head: Float = 9f) {
    val dx = to.x - from.x
    val dy = to.y - from.y
    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len; val uy = dy / len
    val end = Offset(to.x - ux * head * 0.7f, to.y - uy * head * 0.7f)
    drawLine(
        color, from, end, strokeWidth = width, cap = StrokeCap.Round,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(9f, 9f), 0f) else null,
    )
    val px = -uy; val py = ux
    val p1 = Offset(end.x - ux * head + px * head * 0.55f, end.y - uy * head + py * head * 0.55f)
    val p2 = Offset(end.x - ux * head - px * head * 0.55f, end.y - uy * head - py * head * 0.55f)
    val path = Path().apply { moveTo(p1.x, p1.y); lineTo(end.x + ux * 2f, end.y + uy * 2f); lineTo(p2.x, p2.y) }
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun bezier(p0: Offset, c: Offset, p1: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(u * u * p0.x + 2 * u * t * c.x + t * t * p1.x, u * u * p0.y + 2 * u * t * c.y + t * t * p1.y)
}

@Composable
private fun StepBtn(text: String, enabled: Boolean, primary: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(R.box),
        color = if (primary) C.primary else C.surface,
    ) {
        Box(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (primary) Color.White else if (enabled) C.ink2 else C.inkFaint)
        }
    }
}

@Composable
private fun DiagramShell(
    canvas: @Composable () -> Unit,
    desc: String,
    step: Int,
    last: Int,
    onNext: () -> Unit,
    onReset: () -> Unit,
    header: @Composable (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        if (header != null) { header(); Spacer(Modifier.height(8.dp)) }
        canvas()
        Spacer(Modifier.height(10.dp))
        Text(desc, style = T.caption.copy(fontSize = 13.sp, lineHeight = 20.sp), color = C.ink2)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            if (step > 0) {
                StepBtn("重来", true) { onReset() }
                Spacer(Modifier.width(8.dp))
            }
            StepBtn(if (step < last) "下一步" else "已完成", step < last, primary = true) { if (step < last) onNext() }
        }
    }
}

/* ================= 1. 折半查找 ================= */

private data class BsStep(val low: Int, val high: Int, val mid: Int, val found: Boolean, val desc: String)
private val bsArr = listOf(3, 7, 11, 15, 18, 23, 27, 31, 35)
private val bsSteps = listOf(
    BsStep(0, 8, 4, false, "初始 low=0，high=8，mid=(0+8)/2=4。a[4]=18，18 < 23，令 low=mid+1=5。"),
    BsStep(5, 8, 6, false, "low=5，high=8，mid=(5+8)/2=6。a[6]=27，27 > 23，令 high=mid−1=5。"),
    BsStep(5, 5, 5, true, "low=5，high=5，mid=5。a[5]=23=key，查找成功，返回下标 5。"),
    BsStep(5, 5, 5, true, "查找成功，共比较 3 次。判定树高度 h=⌈log₂(n+1)⌉=4，为查找成功时的最多比较次数。"),
)

@Composable
fun BinarySearchDiagram() {
    var step by remember { mutableIntStateOf(0) }
    val s = bsSteps[step]
    DiagramShell(
        canvas = {
            DCanvas(Modifier.fillMaxWidth().height(184.dp).clip(RoundedCornerShape(R.box)).background(C.surface)) {
                val w = size.width; val h = size.height
                val margin = 12.dp.toPx()
                val gap = 4.dp.toPx()
                val n = bsArr.size
                val cw = (w - margin * 2 - gap * (n - 1)) / n
                val ch = 46.dp.toPx()
                val top = 58.dp.toPx()
                txt("查找目标：23", margin, 20.dp.toPx(), 13f, C.ink2, bold = true, ha = HA.LEFT)
                txt("有序表，共 ${bsArr.size} 个元素", w - margin, 20.dp.toPx(), 12f, C.inkMuted, ha = HA.RIGHT)
                for (i in 0 until n) {
                    val x = margin + i * (cw + gap)
                    val inRange = i in s.low..s.high
                    val isMid = i == s.mid
                    val bg: Color; val fg: Color; val border: Color?
                    when {
                        isMid && s.found -> { bg = C.successBar; fg = Color.White; border = null }
                        isMid -> { bg = C.warningBar; fg = Color.White; border = null }
                        inRange -> { bg = C.primaryTint; fg = C.primaryInk; border = C.primary }
                        else -> { bg = C.page; fg = C.inkFaint; border = C.line }
                    }
                    drawRoundRect(bg, Offset(x, top), Size(cw, ch), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
                    if (border != null) {
                        drawRoundRect(border, Offset(x, top), Size(cw, ch), CornerRadius(10.dp.toPx(), 10.dp.toPx()), style = Stroke(1.5.dp.toPx()))
                    }
                    txt(bsArr[i].toString(), x + cw / 2, top + ch / 2, 15f, fg, bold = true)
                    txt(i.toString(), x + cw / 2, top + ch + 14.dp.toPx(), 11f, C.inkFaint)
                }
                // mid 标记
                val xm = margin + s.mid * (cw + gap)
                txt("mid", xm + cw / 2, top - 14.dp.toPx(), 11f, if (s.found) C.successBar else C.warningBar, bold = true)
                // low / high 括号
                val yBar = top + ch + 26.dp.toPx()
                val xl = margin + s.low * (cw + gap)
                val xh = margin + s.high * (cw + gap)
                drawRoundRect(C.primaryBar, Offset(xl, yBar), Size(cw, 4.dp.toPx()), CornerRadius(2f, 2f))
                txt("low = ${s.low}", xl + cw / 2, yBar + 15.dp.toPx(), 11f, C.primaryInk, bold = true)
                drawRoundRect(C.infoBar, Offset(xh, yBar), Size(cw, 4.dp.toPx()), CornerRadius(2f, 2f))
                txt("high = ${s.high}", xh + cw / 2, yBar + 15.dp.toPx(), 11f, C.infoInk, bold = true)
            }
        },
        desc = s.desc, step = step, last = bsSteps.lastIndex,
        onNext = { step += 1 }, onReset = { step = 0 },
    )
}

/* ================= 2. 哈希表（链地址法） ================= */

private val htSteps: List<Pair<List<Pair<Int, Int>>, String>> = listOf(
    emptyList<Pair<Int, Int>>() to "初始状态：7 个桶（下标 0~6），散列函数 H(k) = k % 7，冲突处理采用链地址法。",
    listOf(15 to 1) to "插入 15：H(15) = 15 % 7 = 1，桶 1 为空，存入桶 1。",
    listOf(15 to 1, 23 to 2) to "插入 23：H(23) = 23 % 7 = 2，桶 2 为空，存入桶 2。",
    listOf(15 to 1, 23 to 2, 8 to 1) to "插入 8：H(8) = 8 % 7 = 1，桶 1 已登记关键字 15，发生冲突；按链地址法插入桶 1 单链表的末尾。",
    listOf(15 to 1, 23 to 2, 8 to 1, 30 to 2) to "插入 30：H(30) = 30 % 7 = 2，桶 2 已登记关键字 23，发生冲突；插入桶 2 单链表的末尾。",
    listOf(15 to 1, 23 to 2, 8 to 1, 30 to 2, 17 to 3) to "插入 17：H(17) = 17 % 7 = 3，桶 3 为空，存入桶 3。装填因子 α = 5/7 ≈ 0.71。",
)

@Composable
fun HashTableDiagram() {
    var step by remember { mutableIntStateOf(0) }
    val (pairs, desc) = htSteps[step]
    val newest = pairs.lastOrNull()
    DiagramShell(
        canvas = {
            DCanvas(Modifier.fillMaxWidth().height(286.dp).clip(RoundedCornerShape(R.box)).background(C.surface)) {
                val w = size.width; val h = size.height
                val topPad = 34.dp.toPx()
                val rowH = (h - topPad - 6.dp.toPx()) / 7f
                txt("H(k) = k % 7", 12.dp.toPx(), 18.dp.toPx(), 14f, C.ink, bold = true, ha = HA.LEFT)
                txt("冲突处理：链地址法（拉链法）", w - 12.dp.toPx(), 18.dp.toPx(), 11.5f, C.inkMuted, ha = HA.RIGHT)
                for (b in 0..6) {
                    val cy = topPad + b * rowH + rowH / 2
                    val isCurrent = newest != null && newest.second == b
                    if (isCurrent) {
                        drawRoundRect(C.primaryTint, Offset(8.dp.toPx(), cy - rowH / 2 + 3.dp.toPx()), Size(w - 16.dp.toPx(), rowH - 6.dp.toPx()), CornerRadius(12.dp.toPx(), 12.dp.toPx()))
                    }
                    val cx = 26.dp.toPx()
                    circleNode(cx, cy, 12.dp.toPx(), if (isCurrent) C.primary else C.page, if (isCurrent) null else C.line, 1.5.dp.toPx())
                    txt(b.toString(), cx, cy, 12f, if (isCurrent) Color.White else C.ink2, bold = true)
                    // chain nodes
                    val keys = pairs.filter { it.second == b }.map { it.first }
                    var x = 56.dp.toPx()
                    val nw = 46.dp.toPx(); val nh = rowH - 14.dp.toPx()
                    keys.forEachIndexed { idx, key ->
                        if (idx > 0) {
                            arrowLine(Offset(x - 16.dp.toPx(), cy), Offset(x - 3.dp.toPx(), cy), C.inkFaint, 1.6.dp.toPx(), head = 6.dp.toPx())
                        }
                        val isNew = newest != null && newest.first == key && newest.second == b && idx == keys.lastIndex
                        roundBox(x + nw / 2, cy, nw, nh, nh / 2,
                            bg = if (isNew) C.warningBar else C.surface,
                            border = if (isNew) null else C.primary, borderW = 1.5.dp.toPx())
                        txt(key.toString(), x + nw / 2, cy, 13f, if (isNew) Color.White else C.primaryInk, bold = true)
                        x += nw + 18.dp.toPx()
                    }
                    if (keys.isEmpty()) {
                        txt("（空）", 62.dp.toPx(), cy, 11f, C.inkFaint, ha = HA.LEFT)
                    }
                }
            }
        },
        desc = desc, step = step, last = htSteps.lastIndex,
        onNext = { step += 1 }, onReset = { step = 0 },
    )
}

/* ================= 3. 邻接表与邻接矩阵 ================= */

private val almEdges = listOf(0 to 1, 0 to 2, 1 to 2, 2 to 3)
private val almDesc = listOf(
    "初始状态：4 个顶点，0 条边。各顶点的单链表为空，邻接矩阵为 4 阶零矩阵。",
    "插入边 (0,1)：邻接矩阵 A[0][1] = A[1][0] = 1（无向图对称）；顶点 0 的单链表插入 1，顶点 1 的单链表插入 0。",
    "插入边 (0,2)：A[0][2] = A[2][0] = 1；顶点 0 的单链表插入 2，顶点 2 的单链表插入 0。",
    "插入边 (1,2)：A[1][2] = A[2][1] = 1；顶点 1 的单链表插入 2，顶点 2 的单链表插入 1。",
    "插入边 (2,3)：A[2][3] = A[3][2] = 1；顶点 2 的单链表插入 3，顶点 3 的单链表插入 2。4 条边对应矩阵中 8 个 1、邻接表中 8 个边结点（每条边在两端各存一次）。",
)

@Composable
fun AdjListMatrixDiagram() {
    var step by remember { mutableIntStateOf(0) }
    val edges = almEdges.take(step)
    val newest = edges.lastOrNull()
    DiagramShell(
        canvas = {
            DCanvas(Modifier.fillMaxWidth().height(292.dp).clip(RoundedCornerShape(R.box)).background(C.surface)) {
                val w = size.width; val h = size.height
                val leftW = w * 0.47f
                txt("邻接表", 12.dp.toPx(), 18.dp.toPx(), 13f, C.ink, bold = true, ha = HA.LEFT)
                txt("邻接矩阵", leftW + 8.dp.toPx(), 18.dp.toPx(), 13f, C.ink, bold = true, ha = HA.LEFT)

                val top = 40.dp.toPx()
                val rowH = (h - top - 8.dp.toPx()) / 4f
                // 邻接表
                for (v in 0..3) {
                    val cy = top + v * rowH + rowH / 2
                    circleNode(20.dp.toPx(), cy, 12.dp.toPx(), C.primaryTint, C.primary, 1.5.dp.toPx())
                    txt(v.toString(), 20.dp.toPx(), cy, 12f, C.primaryInk, bold = true)
                    val neigh = edges.mapNotNull { (a, b) -> if (a == v) b else if (b == v) a else null }
                    var x = 44.dp.toPx()
                    val nw = 24.dp.toPx(); val nh = 22.dp.toPx()
                    neigh.forEachIndexed { idx, nb ->
                        if (idx > 0) {
                            drawLine(C.inkFaint, Offset(x - 8.dp.toPx(), cy), Offset(x - 1.dp.toPx(), cy), 1.4.dp.toPx(), StrokeCap.Round)
                        }
                        val isNew = newest != null && (newest.first == v || newest.second == v) && nb == (if (newest.first == v) newest.second else newest.first)
                        roundBox(x + nw / 2, cy, nw, nh, 8.dp.toPx(), if (isNew) C.warningBar else C.surface, if (isNew) null else C.line, 1.2.dp.toPx())
                        txt(nb.toString(), x + nw / 2, cy, 12f, if (isNew) Color.White else C.ink, bold = true)
                        x += nw + 8.dp.toPx()
                    }
                    if (neigh.isEmpty()) txt("空", 52.dp.toPx(), cy, 11f, C.inkFaint, ha = HA.LEFT)
                }
                // 邻接矩阵
                val gapM = 12.dp.toPx()
                val mx0 = leftW + 8.dp.toPx() + 18.dp.toPx()
                val cell = ((w - gapM - mx0) / 4f).coerceAtMost(40.dp.toPx())
                val my0 = top + 14.dp.toPx()
                for (j in 0..3) txt(j.toString(), mx0 + j * cell + cell / 2, my0 - 10.dp.toPx(), 11f, C.inkMuted, bold = true)
                for (i in 0..3) {
                    txt(i.toString(), mx0 - 12.dp.toPx(), my0 + i * cell + cell / 2, 11f, C.inkMuted, bold = true)
                    for (j in 0..3) {
                        val has = edges.any { (it.first == i && it.second == j) || (it.first == j && it.second == i) }
                        val isNew = newest != null && ((newest.first == i && newest.second == j) || (newest.first == j && newest.second == i))
                        val bg: Color; val fg: Color; val border: Color?
                        when {
                            isNew -> { bg = C.warningBar; fg = Color.White; border = null }
                            has -> { bg = C.primaryTint; fg = C.primaryInk; border = C.primary }
                            else -> { bg = C.page; fg = C.inkFaint; border = C.line }
                        }
                        val x = mx0 + j * cell; val y = my0 + i * cell
                        val cs = cell - 4.dp.toPx()
                        drawRoundRect(bg, Offset(x, y), Size(cs, cs), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
                        if (border != null) drawRoundRect(border, Offset(x, y), Size(cs, cs), CornerRadius(8.dp.toPx(), 8.dp.toPx()), style = Stroke(1.2.dp.toPx()))
                        txt(if (has) "1" else "0", x + cs / 2, y + cs / 2, 13f, fg, bold = has)
                    }
                }
            }
        },
        desc = almDesc[step], step = step, last = almDesc.lastIndex,
        onNext = { step += 1 }, onReset = { step = 0 },
    )
}

/* ================= 4. 哈夫曼树 ================= */

private data class HfNode(val label: String, val weight: Int, val rx: Float, val ry: Float, val stage: Int, val isLeaf: Boolean)
private data class HfEdge(val from: Int, val to: Int, val stage: Int, val bit: String, val lx: Float, val ly: Float)

private val hfNodes = listOf(
    HfNode("A", 12, 0.22f, 0.40f, 0, true),   // 0
    HfNode("B", 8, 0.50f, 0.64f, 0, true),    // 1
    HfNode("C", 3, 0.72f, 0.88f, 0, true),    // 2
    HfNode("D", 5, 0.88f, 0.88f, 0, true),    // 3
    HfNode("", 8, 0.80f, 0.64f, 1, false),    // 4 合并 C+D
    HfNode("", 16, 0.64f, 0.40f, 2, false),   // 5 合并 B + 8
    HfNode("", 28, 0.50f, 0.14f, 3, false),   // 6 合并 A + 16
)
private val hfEdges = listOf(
    HfEdge(4, 2, 1, "0", 0.70f, 0.78f), HfEdge(4, 3, 1, "1", 0.90f, 0.78f),
    HfEdge(5, 1, 2, "0", 0.54f, 0.53f), HfEdge(5, 4, 2, "1", 0.76f, 0.53f),
    HfEdge(6, 0, 3, "0", 0.33f, 0.26f), HfEdge(6, 5, 3, "1", 0.61f, 0.26f),
)
private val hfDesc = listOf(
    "初始：森林 F 中有 4 棵只有根结点的二叉树，权值分别为 C=3、D=5、B=8、A=12。",
    "合并权值最小的两棵树 3 和 5：新根结点权值为 8，C 为左子树，D 为右子树。",
    "合并权值最小的两棵树 8（B）和 8（新结点）：新根结点权值为 16，B 为左子树，8 结点为右子树。",
    "合并权值最小的两棵树 12（A）和 16：根结点权值为 28。左分支为 0、右分支为 1，得 A=0，B=10，C=110，D=111；WPL = 12×1 + 8×2 + 3×3 + 5×3 = 52，等于每次合并结果之和 8+16+28。",
)

@Composable
fun HuffmanDiagram() {
    var step by remember { mutableIntStateOf(0) }
    DiagramShell(
        canvas = {
            DCanvas(Modifier.fillMaxWidth().height(302.dp).clip(RoundedCornerShape(R.box)).background(C.surface)) {
                val w = size.width; val h = size.height
                val r = 19.dp.toPx()
                val topY = 26.dp.toPx()
                val padX = 16.dp.toPx()
                fun pt(i: Int): Offset {
                    val n = hfNodes[i]
                    return Offset(padX + n.rx * (w - padX * 2), topY + n.ry * (h - topY - 18.dp.toPx()))
                }
                // 已出现的边
                hfEdges.filter { it.stage <= step }.forEach { e ->
                    val a = pt(e.from); val b = pt(e.to)
                    val dx = b.x - a.x; val dy = b.y - a.y
                    val len = kotlin.math.hypot(dx, dy)
                    val start = Offset(a.x + dx / len * r, a.y + dy / len * r)
                    val end = Offset(b.x - dx / len * (r + 2.dp.toPx()), b.y - dy / len * (r + 2.dp.toPx()))
                    val newestEdge = e.stage == step
                    drawLine(if (newestEdge) C.primary else C.inkFaint, start, end, (if (newestEdge) 2.5f else 1.8f) * 1.dp.toPx(), StrokeCap.Round)
                    if (step >= 3) {
                        val mx = padX + e.lx * (w - padX * 2); val my = topY + e.ly * (h - topY - 18.dp.toPx())
                        txt(e.bit, mx, my, 12f, C.primaryInk, bold = true)
                    }
                }
                // 结点
                hfNodes.forEachIndexed { i, n ->
                    if (n.stage > step) return@forEachIndexed
                    val p = pt(i)
                    val bg: Color; val fg: Color; val border: Color?
                    when {
                        n.stage == step && step >= 1 -> { bg = C.warningBar; fg = Color.White; border = null }
                        n.isLeaf -> { bg = C.surface; fg = C.ink; border = C.primary }
                        else -> { bg = C.primaryTint; fg = C.primaryInk; border = C.primary }
                    }
                    circleNode(p.x, p.y, r, bg, border, 2.dp.toPx())
                    txt(n.weight.toString(), p.x, p.y, 14f, fg, bold = true)
                    if (n.isLeaf) txt(n.label, p.x, p.y + r + 10.dp.toPx(), 11.5f, C.inkMuted, bold = true)
                }
                // 顶部提示
                txt(
                    when (step) {
                        0 -> "初始：4 棵单结点二叉树"
                        1 -> "合并 3 与 5，得 8"
                        2 -> "合并 8 与 8，得 16"
                        else -> "合并 12 与 16，得 28"
                    },
                    w / 2, 13.dp.toPx(), 12f, C.ink2, bold = true,
                )
            }
        },
        desc = hfDesc[step], step = step, last = hfDesc.lastIndex,
        onNext = { step += 1 }, onReset = { step = 0 },
    )
}

/* ================= 5. 线索二叉树 ================= */

private val ttDesc = listOf(
    "初始：普通二叉树（二叉链表）。D 无右孩子，E 无左、右孩子，C 无左孩子；这些空的指针域将被改为线索。",
    "中序序列第一个结点 D：rchild 为空，令 rchild 指向后继 B，rtag=1。",
    "结点 E：lchild 为空，令其指向前驱 B（ltag=1）；rchild 为空，令其指向后继 A（rtag=1）。",
    "结点 C：lchild 为空，令其指向前驱 A（ltag=1）。线索化完成，中序序列为 D、B、E、A、C（结点右上角数字为访问次序）。",
)

@Composable
fun ThreadedTreeDiagram() {
    var step by remember { mutableIntStateOf(0) }
    DiagramShell(
        canvas = {
            DCanvas(Modifier.fillMaxWidth().height(262.dp).clip(RoundedCornerShape(R.box)).background(C.surface)) {
                val w = size.width; val h = size.height
                val r = 19.dp.toPx()
                val topY = 30.dp.toPx()
                val padX = 22.dp.toPx()
                fun pt(x: Float, y: Float): Offset = Offset(padX + x * (w - padX * 2), topY + y * (h - topY - 26.dp.toPx()))
                val A = pt(0.50f, 0.12f); val B = pt(0.27f, 0.42f); val Cc = pt(0.73f, 0.42f)
                val D = pt(0.12f, 0.76f); val E = pt(0.42f, 0.76f)
                // 树边
                fun treeEdge(a: Offset, b: Offset) {
                    val dx = b.x - a.x; val dy = b.y - a.y; val len = kotlin.math.hypot(dx, dy)
                    drawLine(Ramp.n400, Offset(a.x + dx / len * r, a.y + dy / len * r), Offset(b.x - dx / len * r, b.y - dy / len * r), 2.dp.toPx(), StrokeCap.Round)
                }
                treeEdge(A, B); treeEdge(A, Cc); treeEdge(B, D); treeEdge(B, E)

                // 结点
                fun node(p: Offset, name: String, order: Int? = null) {
                    circleNode(p.x, p.y, r, C.surface, C.ink2, 2.dp.toPx())
                    txt(name, p.x, p.y, 15f, C.ink, bold = true)
                    if (order != null) {
                        val ox = p.x + r * 0.85f; val oy = p.y - r * 0.85f
                        circleNode(ox, oy, 9.dp.toPx(), C.primary, null)
                        txt(order.toString(), ox, oy, 10f, Color.White, bold = true)
                    }
                }
                val showOrder = step >= 3
                node(A, "A", if (showOrder) 4 else null)
                node(B, "B", if (showOrder) 2 else null)
                node(Cc, "C", if (showOrder) 5 else null)
                node(D, "D", if (showOrder) 1 else null)
                node(E, "E", if (showOrder) 3 else null)

                // 线索（虚线曲线箭头）
                fun thread(from: Offset, mid: Offset, to: Offset, visible: Boolean, newest: Boolean) {
                    if (!visible) return
                    val p = bezier(from, mid, to, 0.26f)
                    val e = bezier(from, mid, to, 0.74f)
                    val c = Offset(2 * mid.x - 0.5f * (from.x + to.x), 2 * mid.y - 0.5f * (from.y + to.y))
                    val pp = bezier(p, c, e, 0.0f)
                    val col = if (newest) C.warningBar else C.primary
                    val path = Path().apply { moveTo(p.x, p.y); quadraticBezierTo(c.x, c.y, e.x, e.y) }
                    drawPath(path, col, style = Stroke((if (newest) 2.6f else 2f) * 1.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)))
                    // 箭头方向：曲线终点切向
                    val before = bezier(p, c, e, 0.90f)
                    val dir = Offset(e.x - before.x, e.y - before.y)
                    val dl = kotlin.math.hypot(dir.x, dir.y).coerceAtLeast(0.01f)
                    arrowLine(e, Offset(e.x + dir.x / dl * 9.dp.toPx(), e.y + dir.y / dl * 9.dp.toPx()), col, 2f * 1.dp.toPx(), dashed = false, head = 8.dp.toPx())
                }
                // D → B（右线索，向左鼓）
                thread(D, Offset((D.x + B.x) / 2 - 34.dp.toPx(), (D.y + B.y) / 2 + 4.dp.toPx()), B, step >= 1, step == 1)
                // E → B（左线索，向下鼓）
                thread(E, Offset((E.x + B.x) / 2 + 10.dp.toPx(), (E.y + B.y) / 2 + 42.dp.toPx()), B, step >= 2, step == 2)
                // E → A（右线索，向右鼓）
                thread(E, Offset((E.x + A.x) / 2 + 46.dp.toPx(), (E.y + A.y) / 2 + 6.dp.toPx()), A, step >= 2, step == 2)
                // C → A（左线索，向右鼓）
                thread(Cc, Offset((Cc.x + A.x) / 2 + 44.dp.toPx(), (Cc.y + A.y) / 2), A, step >= 3, step == 3)
            }
        },
        desc = ttDesc[step], step = step, last = ttDesc.lastIndex,
        onNext = { step += 1 }, onReset = { step = 0 },
    )
}

/* ================= 6. 有向带权图 → 邻接矩阵 ================= */

private data class GmArc(val u: Int, val v: Int, val w: Int)
private val gmArcs = listOf(GmArc(0, 1, 2), GmArc(0, 2, 5), GmArc(1, 3, 3), GmArc(2, 3, 6), GmArc(3, 0, 1))
private val gmDesc = listOf(
    "初始：4 阶邻接矩阵各元素先记为 ∞（表示无弧）。按行考察每个顶点的出弧并填入权值。",
    "第 1 行（顶点 1 的出弧）：<1,2> 权值 2，<1,3> 权值 5，其余为 ∞。第 1 行非 ∞ 元素 2 个，出度为 2。",
    "第 2 行（顶点 2 的出弧）：<2,4> 权值 3，其余为 ∞。出度为 1。",
    "第 3 行（顶点 3 的出弧）：<3,4> 权值 6，其余为 ∞。出度为 1。",
    "第 4 行（顶点 4 的出弧）：<4,1> 权值 1，其余为 ∞。出度为 1。按列统计入度：第 1 列仅 <4,1>，顶点 1 入度为 1；第 4 列有 <2,4>、<3,4>，顶点 4 入度为 2。",
)

@Composable
fun GraphMatrixDiagram() {
    var step by remember { mutableIntStateOf(0) }
    DiagramShell(
        canvas = {
            DCanvas(Modifier.fillMaxWidth().height(282.dp).clip(RoundedCornerShape(R.box)).background(C.surface)) {
                val w = size.width; val h = size.height
                val leftW = w * 0.46f
                txt("有向带权图", 12.dp.toPx(), 18.dp.toPx(), 13f, C.ink, bold = true, ha = HA.LEFT)
                txt("邻接矩阵", leftW + 6.dp.toPx(), 18.dp.toPx(), 13f, C.ink, bold = true, ha = HA.LEFT)

                val top = 46.dp.toPx()
                val bot = 14.dp.toPx()
                fun vp(i: Int): Offset {
                    val nx: Float; val ny: Float
                    when (i) { 0 -> { nx = 0.26f; ny = 0.22f }; 1 -> { nx = 0.80f; ny = 0.18f }; 2 -> { nx = 0.24f; ny = 0.80f }; else -> { nx = 0.80f; ny = 0.80f } }
                    return Offset(10.dp.toPx() + nx * (leftW - 14.dp.toPx()), top + ny * (h - top - bot))
                }
                val r = 16.dp.toPx()
                // 弧
                gmArcs.forEachIndexed { idx, a ->
                    val p = vp(a.u); val q = vp(a.v)
                    val dx = q.x - p.x; val dy = q.y - p.y; val len = kotlin.math.hypot(dx, dy)
                    val ux = dx / len; val uy = dy / len
                    val start = Offset(p.x + ux * (r + 3.dp.toPx()), p.y + uy * (r + 3.dp.toPx()))
                    val end = Offset(q.x - ux * (r + 5.dp.toPx()), q.y - uy * (r + 5.dp.toPx()))
                    val col: Color; val lw: Float
                    when {
                        a.u == step - 1 && step >= 1 -> { col = C.warningBar; lw = 3.2f }
                        a.u < step - 1 -> { col = C.primary; lw = 2.6f }
                        else -> { col = Ramp.n300; lw = 1.8f }
                    }
                    arrowLine(start, end, col, lw * 1.dp.toPx(), head = 8.dp.toPx())
                    val mx = (p.x + q.x) / 2 - uy * 11.dp.toPx()
                    val my = (p.y + q.y) / 2 + ux * 11.dp.toPx()
                    txt(a.w.toString(), mx, my, 12.5f, if (a.u == step - 1 && step >= 1) C.warningDeep else if (a.u < step - 1) C.primaryInk else C.inkMuted, bold = true)
                }
                // 顶点
                for (i in 0..3) {
                    val p = vp(i)
                    circleNode(p.x, p.y, r, C.surface, C.primary, 2.dp.toPx())
                    txt((i + 1).toString(), p.x, p.y, 14f, C.ink, bold = true)
                }

                // 矩阵
                val gapM = 10.dp.toPx()
                val mx0 = leftW + 6.dp.toPx() + 20.dp.toPx()
                val cell = ((w - gapM - mx0) / 4f).coerceAtMost(42.dp.toPx())
                val my0 = top + 12.dp.toPx()
                for (j in 0..3) txt((j + 1).toString(), mx0 + j * cell + cell / 2, my0 - 11.dp.toPx(), 11f, C.inkMuted, bold = true)
                for (i in 0..3) {
                    txt((i + 1).toString(), mx0 - 12.dp.toPx(), my0 + i * cell + cell / 2, 11f, C.inkMuted, bold = true)
                    for (j in 0..3) {
                        val arc = gmArcs.firstOrNull { it.u == i && it.v == j }
                        val cs = cell - 4.dp.toPx()
                        val x = mx0 + j * cell; val y = my0 + i * cell
                        val isCur = i == step - 1 && step >= 1
                        val done = i < step - 1
                        val bg: Color; val fg: Color; val border: Color?
                        when {
                            isCur -> { bg = C.warningTint; fg = if (arc != null) C.warningDeep else C.inkFaint; border = C.warningBar }
                            done -> { bg = C.primaryTint; fg = if (arc != null) C.primaryInk else C.inkFaint; border = C.primary }
                            else -> { bg = C.page; fg = C.inkFaint; border = C.line }
                        }
                        drawRoundRect(bg, Offset(x, y), Size(cs, cs), CornerRadius(8.dp.toPx(), 8.dp.toPx()))
                        if (border != null) drawRoundRect(border, Offset(x, y), Size(cs, cs), CornerRadius(8.dp.toPx(), 8.dp.toPx()), style = Stroke(1.4.dp.toPx()))
                        if (arc != null && (done || isCur)) {
                            txt(arc.w.toString(), x + cs / 2, y + cs / 2, 14f, fg, bold = true)
                        } else {
                            txt("∞", x + cs / 2, y + cs / 2, 15f, fg, bold = false)
                        }
                    }
                }
            }
        },
        desc = gmDesc[step], step = step, last = gmDesc.lastIndex,
        onNext = { step += 1 }, onReset = { step = 0 },
    )
}

/* ================= 7. Prim / Kruskal 最小生成树 ================= */

private data class MstEdge(val u: Int, val v: Int, val w: Int)
private data class MstStep(val chosen: List<Int>, val cur: Int, val rejected: List<Int>, val included: Int, val desc: String)

private val mstEdges = listOf(
    MstEdge(0, 1, 2),  // e0 1-2
    MstEdge(0, 2, 3),  // e1 1-3
    MstEdge(1, 2, 1),  // e2 2-3
    MstEdge(1, 3, 4),  // e3 2-4
    MstEdge(2, 3, 5),  // e4 3-4
    MstEdge(2, 4, 6),  // e5 3-5
    MstEdge(3, 4, 7),  // e6 4-5
)
private val mstPos = listOf(0.13f to 0.30f, 0.42f to 0.18f, 0.38f to 0.60f, 0.68f to 0.42f, 0.72f to 0.80f)

private val primSteps = listOf(
    MstStep(emptyList(), -1, emptyList(), 0b00001, "初始：U={1}（高亮）。连接 U 与 V−U 的候选边为 1–2(2)、1–3(3)。"),
    MstStep(listOf(0), 0, emptyList(), 0b00011, "第 1 步：候选边 1–2(2)、1–3(3) 中权值最小的是 1–2(2)，选入；U={1,2}，总权值 2。"),
    MstStep(listOf(0, 2), 2, emptyList(), 0b00111, "第 2 步：候选边 1–3(3)、2–3(1)、2–4(4)，选权值最小的 2–3(1)；U={1,2,3}，总权值 3。"),
    MstStep(listOf(0, 2, 3), 3, emptyList(), 0b01111, "第 3 步：候选边 1–3(3，两端均在 U 中，不选)、2–4(4)、3–4(5)、3–5(6)，选 2–4(4)；U={1,2,3,4}，总权值 7。"),
    MstStep(listOf(0, 2, 3, 5), 5, emptyList(), 0b11111, "第 4 步：候选边 3–4(5)、3–5(6)、4–5(7)，选 3–5(6)；全部顶点加入 U，算法结束，总权值 2+1+4+6 = 13。"),
)
private val kruskalSteps = listOf(
    MstStep(emptyList(), -1, emptyList(), 0, "全部边按权值升序排列：2–3(1)、1–2(2)、1–3(3)、2–4(4)、3–4(5)、3–5(6)、4–5(7)。依次考察每条边，不形成回路则选入。"),
    MstStep(listOf(2), 2, emptyList(), 0, "考察 2–3(1)：顶点 2 与 3 不在同一连通分量，选入并合并。"),
    MstStep(listOf(2, 0), 0, emptyList(), 0, "考察 1–2(2)：顶点 1 与 2 不在同一连通分量，选入并合并。"),
    MstStep(listOf(2, 0), 1, listOf(1), 0, "考察 1–3(3)：顶点 1 与 3 已连通（1–2–3），加入会形成回路，舍弃（灰色虚线）。"),
    MstStep(listOf(2, 0, 3), 3, listOf(1), 0, "考察 2–4(4)：顶点 2 与 4 不在同一连通分量，选入并合并。"),
    MstStep(listOf(2, 0, 3), 4, listOf(1, 4), 0, "考察 3–4(5)：顶点 3 与 4 已连通（3–2–4），加入会形成回路，舍弃。"),
    MstStep(listOf(2, 0, 3, 5), 5, listOf(1, 4), 0, "考察 3–5(6)：顶点 3 与 5 不在同一连通分量，选入并合并。已选 4 条边（n−1 条），算法结束，总权值 1+2+4+6 = 13。"),
)

@Composable
fun MstDiagram() {
    var mode by remember { mutableIntStateOf(0) }
    var step by remember(mode) { mutableIntStateOf(0) }
    val steps = if (mode == 0) primSteps else kruskalSteps
    val s = steps[step]
    DiagramShell(
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepBtn("Prim（从 1 出发）", true, primary = mode == 0) { mode = 0 }
                Spacer(Modifier.width(8.dp))
                StepBtn("Kruskal（边排队）", true, primary = mode == 1) { mode = 1 }
            }
        },
        canvas = {
            DCanvas(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(R.box)).background(C.surface)) {
                val w = size.width; val h = size.height
                val top = 30.dp.toPx()
                val bot = 10.dp.toPx()
                val padX = 18.dp.toPx()
                fun vp(i: Int): Offset = Offset(padX + mstPos[i].first * (w - padX * 2), top + mstPos[i].second * (h - top - bot))
                val r = 17.dp.toPx()
                val total = s.chosen.sumOf { mstEdges[it].w }

                // 边
                mstEdges.forEachIndexed { i, e ->
                    val p = vp(e.u); val q = vp(e.v)
                    val dx = q.x - p.x; val dy = q.y - p.y; val len = kotlin.math.hypot(dx, dy)
                    val ux = dx / len; val uy = dy / len
                    val start = Offset(p.x + ux * (r + 2.dp.toPx()), p.y + uy * (r + 2.dp.toPx()))
                    val end = Offset(q.x - ux * (r + 2.dp.toPx()), q.y - uy * (r + 2.dp.toPx()))
                    val isCur = i == s.cur
                    val isChosen = i in s.chosen
                    val isRej = i in s.rejected
                    val col = when { isCur -> C.warningBar; isChosen -> C.primary; isRej -> Ramp.n300; else -> Ramp.n400 }
                    val lw = when { isCur -> 4f; isChosen -> 3.4f; isRej -> 1.6f; else -> 1.8f }
                    drawLine(col, start, end, lw * 1.dp.toPx(), StrokeCap.Round,
                        pathEffect = if (isRej) PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) else null)
                    // 权值标签
                    val off = 11.dp.toPx()
                    val mx = (p.x + q.x) / 2 - uy * off
                    val my = (p.y + q.y) / 2 + ux * off
                    val lw2 = 22.dp.toPx()
                    drawRoundRect(C.surface, Offset(mx - lw2 / 2, my - 9.dp.toPx()), Size(lw2, 18.dp.toPx()), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
                    txt(e.w.toString(), mx, my, 12.5f, when { isCur -> C.warningDeep; isChosen -> C.primaryInk; isRej -> C.inkFaint; else -> C.ink2 }, bold = true)
                }
                // 顶点
                for (i in 0..4) {
                    val p = vp(i)
                    val inSet = mode == 0 && (s.included shr i and 1) == 1
                    circleNode(p.x, p.y, r, if (inSet) C.primaryTint else C.surface, if (inSet) C.primary else C.inkFaint, if (inSet) 2.4.dp.toPx() else 1.6.dp.toPx())
                    txt((i + 1).toString(), p.x, p.y, 14f, if (inSet) C.primaryInk else C.ink, bold = true)
                }
                txt(if (mode == 0) "Prim：U 中顶点高亮（从顶点 1 出发）" else "Kruskal：虚线为舍弃的边", 12.dp.toPx(), 16.dp.toPx(), 11.5f, C.inkMuted, ha = HA.LEFT)
                txt("已选边权值之和：$total", w - 12.dp.toPx(), 16.dp.toPx(), 12f, C.primaryInk, bold = true, ha = HA.RIGHT)
            }
        },
        desc = s.desc, step = step, last = steps.lastIndex,
        onNext = { step += 1 }, onReset = { step = 0 },
    )
}
