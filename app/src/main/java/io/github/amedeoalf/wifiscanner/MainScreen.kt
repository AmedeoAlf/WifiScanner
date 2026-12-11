package io.github.amedeoalf.wifiscanner

import android.util.TypedValue
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Devices.PIXEL_9
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.amedeoalf.wifiscanner.map.Map
import io.github.amedeoalf.wifiscanner.map.MapState
import io.github.amedeoalf.wifiscanner.map.toIntOffset
import org.json.JSONObject
import java.io.File

@Composable
fun MainScreen(
    mapState: MapState,
    dumpDir: File,
    networks: List<ScanResult>,
    updateScanner: () -> Unit,
    toast: (msg: String) -> Unit,
    shareFiles: (files: List<File>) -> Unit,
) {
    val crosshairIcon = ImageVector.vectorResource(R.drawable.outline_location_searching_24)
    val crosshairPainter = rememberVectorPainter(crosshairIcon)

    val pinIcon = ImageVector.vectorResource(R.drawable.outline_location_on_24)
    val pinPainter = rememberVectorPainter(pinIcon)

    var pinPosition by remember { mutableStateOf<Offset?>(null) }

    val people by remember {
        mutableStateOf(
            listOf(
                Offset(5010f, 7020f) to R.drawable.paolo_pfp,
                Offset(6020f, 7060f) to R.drawable.mauro_pfp
            )
        )
    }

    val cleared = remember { mutableStateOf(false) }

    var oldScans by remember { mutableStateOf<List<Offset>>(emptyList()) }
    LaunchedEffect(cleared.value) {
        if (cleared.value) oldScans = emptyList()
    }

    LaunchedEffect(Unit) {
        getPreviousScanPositions(dumpDir).let { oldScans = it }
    }

    ForceDarkStatusBarIcons()

    Surface {
        Box(
            contentAlignment = Alignment.BottomCenter
        ) {
            Map(
                mapState,
                Modifier.fillMaxSize()
            )

            Canvas(Modifier.fillMaxSize()) {
                with(crosshairPainter) {
                    translate(
                        left = (mapState.canvasSize.width - crosshairIcon.defaultWidth.toPx()) / 2f,
                        top = (mapState.canvasSize.height - crosshairIcon.defaultHeight.toPx()) / 2f
                    ) {
                        draw(crosshairPainter.intrinsicSize)
                    }
                }

                with(pinPainter) {
                    for (scan in oldScans) {
                        val center = (scan - mapState.position) * mapState.zoom
                        translate(
                            left = center.x - pinIcon.defaultWidth.toPx() / 2,
                            top = center.y - pinIcon.defaultHeight.toPx(),
                        ) {
                            draw(pinPainter.intrinsicSize, alpha = 0.3f)
                        }
                    }
                }

                pinPosition?.let { pinPosition ->
                    with(pinPainter) {
                        val center = (pinPosition - mapState.position) * mapState.zoom
                        translate(
                            left = center.x - pinIcon.defaultWidth.toPx() / 2,
                            top = center.y - pinIcon.defaultHeight.toPx(),
                        ) {
                            draw(pinPainter.intrinsicSize)
                        }
                    }
                }
            }
            people.forEach { (pos, pfp) ->
                // TODO: implement animation logic here
                PersonBubble(
                    pfp, PersonBubbleState() , Modifier
                        .align(Alignment.TopStart)
                        .offset {
                            ((pos - mapState.position) * mapState.zoom).toIntOffset()
                        }
                )
            }
            Row(
                Modifier
                    .safeContentPadding()
                    .padding(bottom = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                var showingSheet by remember { mutableStateOf(false) }

                var openMenuPressed by remember { mutableStateOf(false) }

                val manageSavesAnimation = remember { Animatable(70f) }
                LaunchedEffect(openMenuPressed, pinPosition == null) {
                    manageSavesAnimation.animateTo(
                        when {
                            openMenuPressed && (pinPosition == null) -> 90f
                            !openMenuPressed && (pinPosition == null) -> 70f
                            openMenuPressed -> 70f
                            else -> 40f
                        }
                    )
                }
                IconButtonWithCallback(
                    painterResource(R.drawable.outline_menu_24),
                    "manage saved scans",
                    { showingSheet = true },
                    { openMenuPressed = it },
                    Modifier
                        .height(70.dp)
                        .width(manageSavesAnimation.value.dp)
                )

                if (showingSheet) ManageNetworksSheet(
                    toast,
                    shareFiles,
                    cleared,
                    updateScanner,
                    dumpDir
                ) {
                    showingSheet = false
                }

                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val borderRadius = remember { Animatable(28f) }
                LaunchedEffect(pressed) {
                    borderRadius.animateTo(if (pressed) 10f else 25f)
                }
                Button(
                    {
                        pinPosition =
                            mapState.position + (mapState.canvasSize.toOffset() / mapState.zoom) / 2f
                    },
                    Modifier
                        .height(70.dp)
                        .weight(1f),
                    interactionSource = interactionSource,
                    shape = RoundedCornerShape(borderRadius.value.dp),
                    elevation = ButtonDefaults.elevatedButtonElevation()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy((-10).dp)
                    ) {
                        Text(
                            "Segna posizione",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text("${networks.size} reti trovate")
                    }
                }

                val saveBtnAnimation = remember { Animatable(70f) }
                FunIconButton(
                    painterResource(R.drawable.outline_download_24),
                    "save",
                    saveBtnAnimation,
                    70f,
                    90f,
                    {
                        val filename = saveScan(dumpDir, pinPosition!!, networks)
                        toast("saved '$filename'")
                        cleared.value = false
                        getPreviousScanPositions(dumpDir).let { oldScans = it }
                    },
                    Modifier.height(70.dp),
                    enabled = pinPosition != null,
                )
            }
        }
    }
}

fun getPreviousScanPositions(dumpDir: File) =
    (dumpDir.listFiles() ?: emptyArray())
        .map { file ->
            runCatching {
                JSONObject(file.readText())
                    .getJSONArray("location")
                    .let {
                        Offset(it.getDouble(0).toFloat(), it.getDouble(1).toFloat())
                    }
            }.getOrNull()
        }
        .filterNotNull()
        .also { println("${it.size} posizioni di vecchi report trovate") }

fun Size.toOffset() = Offset(width, height)

@Composable
@Preview(device = PIXEL_9, showSystemUi = true)
fun MainScreenPreview() = MainScreen(
    MapState.previewMapState(),
    dumpDir = File(""),
    networks = emptyList(),
    updateScanner = {},
    toast = {},
    shareFiles = {},
)


@Composable
fun IconButtonWithCallback(
    painter: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    onPressedChange: suspend (pressed: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(pressed) { onPressedChange(pressed) }

    IconButton(
        onClick,
        modifier,
        interactionSource = interactionSource,
        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Icon(painter, contentDescription)
    }
}