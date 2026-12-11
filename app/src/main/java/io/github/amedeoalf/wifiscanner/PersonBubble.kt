package io.github.amedeoalf.wifiscanner

import androidx.annotation.DrawableRes
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun PersonBubble(@DrawableRes resource: Int, state: PersonBubbleState, modifier: Modifier = Modifier) {
    Box(modifier.offset(x = (-25).dp, y = (-25).dp).scale(state.currScale)) {
        Box(
            Modifier
                .size(50.dp)
                .offset(y = (-30).dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
                .shadow(5.dp)
        ) {
            Image(
                painterResource(resource),
                contentDescription = "Profile pic",
            )
        }
        Box(
            Modifier
                .size(4.dp)
                .align(Alignment.Center)
                .background(Color.White)
                .clip(CircleShape)
                .border(1.dp, Color.LightGray, CircleShape)
                .shadow(10.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PersonBubblePreview() = PersonBubble(
    R.drawable.paolo_pfp,
    PersonBubbleState.previewState,
    Modifier.offset(25.dp, 50.dp)
)

class PersonBubbleState {
    private var scale = Animatable(0f)
    suspend fun scaleUp() {
        scale.animateTo(1f, initialVelocity = 2f)
    }
    suspend fun scaleDown() {
        scale.animateTo(0f, initialVelocity = 2f)
    }
    val currScale: Float
        get() = scale.value

    companion object {
        val previewState = PersonBubbleState().apply { scale = Animatable(1f) }
    }
}