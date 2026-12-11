package io.github.amedeoalf.wifiscanner.map

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalResources
import io.github.amedeoalf.wifiscanner.roundTo
import io.github.amedeoalf.wifiscanner.toOffset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch

typealias OffsetAnimatable = Animatable<Offset, AnimationVector2D>
typealias FloatAnimatable = Animatable<Float, AnimationVector1D>

class MapState(val tileDb: TileDb, initialPosition: Offset, initialZoom: Float) {
    var position by mutableStateOf(initialPosition)
        private set
    var zoom by mutableFloatStateOf(initialZoom)
        private set
    var canvasSize by mutableStateOf(Size.Zero)
        private set

    var animatedPosition: OffsetAnimatable? = null
        private set
    var animatedZoom: FloatAnimatable? = null
        private set


    private fun cancelAnimation() {
        animatedPosition = null
        animatedZoom = null
    }

    fun addToPos(offset: Offset) {
        cancelAnimation()
        position += offset
    }

    fun setPos(newPos: Offset) {
        cancelAnimation()
        position = newPos
    }

    fun centerToPosition(center: Offset, zoom: Float = this.zoom) = center - canvasSize.toOffset() / 2f / zoom
    fun worldToScreen(world: Offset) = (world - position) * zoom

    suspend fun animateTo(
        newCenter: Offset,
        newZoom: Float,
        onUpdate: (OffsetAnimatable, FloatAnimatable) -> Unit = { _, _ -> }
    ) {
        val posAnim = Animatable(position, Offset.VectorConverter)
        animatedPosition = posAnim
        val zoomAnim = Animatable(zoom)
        animatedZoom = zoomAnim
        val newPos = centerToPosition(newCenter, newZoom)
        with(CoroutineScope(currentCoroutineContext())) {
            launch {
                posAnim.animateTo(newPos) {
                    if (animatedPosition !== this) return@animateTo
                    position = value
                    onUpdate(posAnim, zoomAnim)
                }
                if (animatedPosition === posAnim) animatedPosition = null
            }
            launch {
                zoomAnim.animateTo(newZoom) {
                    if (animatedZoom !== this) return@animateTo
                    zoom = value
                    onUpdate(posAnim, zoomAnim)
                }
                if (animatedPosition === zoomAnim) animatedPosition = null
            }
        }
    }

    suspend fun animateDecay(
        initialVelocity: Offset,
        animationSpec: DecayAnimationSpec<Offset>,
        onUpdate: OffsetAnimatable.() -> Unit = {}
    ) {
        val anim = Animatable(position, Offset.VectorConverter)
        animatedPosition = anim
        anim.animateDecay(initialVelocity, animationSpec) {
            if (animatedPosition !== this) return@animateDecay
            position = value
            onUpdate()
        }
        if (animatedPosition === anim) animatedPosition = null
    }

    fun zoomBy(zoomFactor: Float, screenPos: Offset = canvasSize.center) {
        zoom *= zoomFactor
        val clamped = zoom.coerceIn(0.05f..4f)
        if (zoomFactor != 1f && zoom == clamped) {
            position += (screenPos / zoom) * (zoomFactor - 1)
        }
        zoom = clamped
    }

    fun setCanvasSizeFrom(canvas: DrawScope) {
        canvasSize = canvas.size
    }

    internal fun requiredTiles(): MutableList<TileReq> {
        val ret = mutableListOf<TileReq>()

        val reqSize = computeRequestedSize(zoom, canvasSize.minDimension)

        val xPos = position.x.toInt()
        val yPos = position.y.toInt()

        val size = canvasSize / zoom
        for (x in 0..(size.width.toInt() + reqSize) step reqSize) {
            for (y in 0..(size.height.toInt() + reqSize) step reqSize) {
                ret.add(
                    TileReq(
                        (x + xPos).toUInt().roundTo(reqSize),
                        (y + yPos).toUInt().roundTo(reqSize),
                        reqSize,
                        tileDb
                    )
                )
            }
        }

        CoroutineScope(Dispatchers.IO).launch {
            ret.parallelStream().forEach { launch { it.doReq() } }
        }

        return ret
    }

    companion object {
        @Composable
        fun previewMapState() = rememberMapState(DummyTileDb(LocalResources.current))
    }
}
