package com.chjzh.quiz.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.input.key.KeyEvent

/**
 * 全局键盘路由：窗口级 onPreviewKeyEvent 把按键交给当前页面注册的处理器。
 * 页面用 RegisterKeys 注册（后注册者优先，离开组合时自动注销）。
 */
class KeyRouter {
    var handler: ((KeyEvent) -> Boolean)? = null
}

val LocalKeyRouter = staticCompositionLocalOf { KeyRouter() }

@Composable
fun RegisterKeys(handler: (KeyEvent) -> Boolean) {
    val router = LocalKeyRouter.current
    val latest by rememberUpdatedState(handler)
    DisposableEffect(router) {
        val h: (KeyEvent) -> Boolean = { latest(it) }
        router.handler = h
        onDispose { if (router.handler === h) router.handler = null }
    }
}
