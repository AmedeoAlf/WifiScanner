package io.github.amedeoalf.wifiscanner

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun MergedPersonBubbles(
    @DrawableRes image1: Int,
    @DrawableRes image2: Int,
    count: Int,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, initialVelocity = 0.4f)
    }
    val baseModifier = Modifier
        .size(50.dp)
        .clip(CircleShape)
    Box(
        modifier
            .scale(scale.value)
            .offset((-34).dp, (-50).dp)
            .width((34 + 50).dp)
            .border(2.dp, Color.White, CircleShape)
            .background(Color.LightGray, CircleShape)
    ) {
        Image(
            painterResource(image2),
            null,
            Modifier.offset(34.dp) then baseModifier,
            contentScale = ContentScale.Crop
        )
        Image(painterResource(image1), null, baseModifier, contentScale = ContentScale.Crop)
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .clip(CircleShape)
                .background(Color.Black),
        ) {
            Text(
                "$count",
                Modifier.padding(horizontal = 6.dp),
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Preview
@Composable
fun MergedPersonBubblesPreview() = MergedPersonBubbles(
    R.drawable.patrizio_pfp,
    R.drawable.danny_pfp,
    3,
    Modifier.offset(34.dp, 50.dp)
)

