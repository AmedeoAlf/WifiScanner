package io.github.amedeoalf.wifiscanner

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

fun <T, R> onChange(v: MutableState<T>, newVal: T, cb: (T) -> R): R? {
    if (newVal == v.value) return null
    return cb(newVal).also {
        v.value = newVal
    }
}

fun UInt.roundTo(n: Int) = this / n.toUInt() * n.toUInt()

@Composable
fun ForceDarkStatusBarIcons() {
    val view = LocalView.current

    SideEffect {
        val window = (view.context as Activity).window

        WindowCompat.getInsetsController(
            window,
            view
        ).isAppearanceLightStatusBars = true
    }
}

inline fun <reified T> List<T>.forAllPairs(toRun: (a: T, b: T) -> Unit) {
    val array = toTypedArray()
    for (i in array.indices) {
        for (j in (i + 1)..<array.size) {
            toRun(array[i], array[j])
        }
    }
}