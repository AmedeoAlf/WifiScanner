package io.github.amedeoalf.wifiscanner

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.AndroidPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.amedeoalf.wifiscanner.map.Map
import io.github.amedeoalf.wifiscanner.map.MapState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch


data class Person(val name: String, @DrawableRes val icon: Int, val pos: Offset)

@Composable
fun DemoScreen(
    mapState: MapState,
) {
    val people = remember {
        listOf(
            Person("Paolo", R.drawable.paolo_pfp, Offset(21331.273f, 9921.658f)),
            Person("Mauro", R.drawable.mauro_pfp, Offset(21655.639f, 8434.461f)),
            Person("Patrizio", R.drawable.patrizio_pfp, Offset(19011.36f, 6577.4243f)),
            Person("Thomas", R.drawable.thomas_pfp, Offset(18698.375f, 6461.8887f)),
            Person("Jeff", R.drawable.jeff_pfp, Offset(18905.686f, 6310.5625f)),
            Person("Danny", R.drawable.danny_pfp, Offset(21827.738f, 9243.869f)),
            Person("Murry", R.drawable.murry_pfp, Offset(21586.91f, 8822.042f)),
            Person("Giuse", R.drawable.giuse_pfp, Offset(19214.258f, 3325.626f)),
            Person("Sandrino", R.drawable.sandrino_pfp, Offset(19165.984f, 10261.521f)),
            Person("Alberto", R.drawable.alberto_pfp, Offset(19032.5f, 3325.6394f)),
            Person("Rolli", R.drawable.rolli_pfp, Offset(19116.889f, 4070.3027f)),
        )
    }
    val places = remember {
        listOf(
            "Aula 155/5-6" to Offset(19050f, 3900f),
            "Aula 155/4" to Offset(19250f, 5200f),
            "Aula 155/2-3" to Offset(19050f, 6070f)
        )
    }

    val nodes = remember {
        listOf(
            Offset(20900f, 3900f),
            Offset(19600f, 3900f),
            Offset(19600f, 4700f),
            Offset(18600f, 4700f),
            Offset(19600f, 5200f),
            Offset(19600f, 6000f),
            Offset(19600f, 6800f),
            Offset(19600f, 7800f),
            Offset(20076f, 8000f),
            Offset(20069f, 9000f),
            Offset(20255f, 10000f),
            Offset(21500f, 10000f),
            Offset(21500f, 9000f)
        )
    }
    val edges: Map<Int, List<Int>> = remember {
        mutableMapOf<Int, MutableList<Int>>().also { edges ->
            listOf(
                0 to 1,
                1 to 2,
                2 to 3,
                2 to 4,
                4 to 5,
                5 to 6,
                6 to 7,
                7 to 8,
                8 to 9,
                9 to 10,
                10 to 11,
                11 to 12,
            ).forEach { [a, b] ->
                edges.getOrPut(a) { mutableListOf() } += b
                edges.getOrPut(b) { mutableListOf() } += a
            }
        }
    }

    var computedPath by remember { mutableStateOf<Path?>(null) }
    val computePath = { from: Offset, to: Offset ->
        val startNode =
            nodes.map { (it - from).getDistanceSquared() }.withIndex().minBy { it.value }.index
        val endNode =
            nodes.map { (it - to).getDistanceSquared() }.withIndex().minBy { it.value }.index

        val path = dfs(edges, startNode, endNode)

        computedPath = if (path == null) null
        else {
            AndroidPath().apply {
                moveTo(from.x, from.y)
                path.slice(1..<path.size).map { nodes[it] }.forEach {
                    lineTo(it.x, it.y)
                }
                lineTo(to.x, to.y)
            }
        }
    }

    ForceDarkStatusBarIcons()

    val searchBoxState = rememberTextFieldState()
    val possibleResults = remember {
        people.map {
            SearchResult(it.name, SearchResult.Type.Person, it.pos)
        } + places.map { [name, pos] ->
            SearchResult(name, SearchResult.Type.Location, pos)
        }
    }
    var results by remember {
        mutableStateOf(possibleResults)
    }
    Box(Modifier.fillMaxSize()) {
        Map(mapState, Modifier.fillMaxSize())
        computedPath?.let { TraversalPath(mapState, it) }
        Bubbles(people, mapState.position, mapState.zoom)
        MySearchBar(
            searchBoxState,
            { query ->
                results = possibleResults.filter { it.name.contains(query, true) }
            },
            results,
            {
                with(CoroutineScope(currentCoroutineContext())) {
                    launch { computePath(Offset(19050f, 3700f), results[it].position) }
                    launch {
                        mapState.animateTo(
                            results[it].position,
                            1f
                        )
                    }
                }
            },
            Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(5.dp)
        )
//        nodes.forEachIndexed { index, offset ->
//            Text("$index", Modifier.offset {
//                (mapState.worldToScreen(offset)).toIntOffset()
//            })
//        }
    }
}

@Composable
@Preview
fun DemoScreenPreview() = DemoScreen(MapState.previewMapState())

@Composable
fun TraversalPath(mapState: MapState, currPath: Path, modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        scale(mapState.zoom) {
            translate(left = -mapState.position.x, top = -mapState.position.y) {
                drawPath(currPath, primaryColor, style = Stroke(width = 20f / mapState.zoom))
            }
        }
    }
}

fun dfs(
    graph: Map<Int, List<Int>>,
    from: Int,
    to: Int,
    visited: Set<Int> = emptySet()
): List<Int>? {
    if (to in graph[from]!!) return listOf(to)
    for (path in graph[from]!!) {
        if (path in visited) continue
        val result = dfs(graph, path, to, visited + path) ?: continue
        return listOf(path) + result
    }
    return null
}
