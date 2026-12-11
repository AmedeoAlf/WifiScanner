package io.github.amedeoalf.wifiscanner

import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import io.github.amedeoalf.wifiscanner.map.toIntOffset

@Composable
fun Bubbles(people: List<Person>, mapPosition: Offset, zoom: Float) {
    val worldToScreen = { world: Offset -> ((world - mapPosition) * zoom).toIntOffset() }
    val [freeBubbles, groups] = remember(zoom) { bubbleArrangement(people, zoom) }

    val freeBubbleState = remember { mutableStateMapOf<Int, PersonBubbleState>() }

    val peopleMap = remember(people) { people.associate { [_, k, v] -> k to v } }

    freeBubbles.forEach { [_, pfp, position] ->
        val state = freeBubbleState.getOrPut(pfp) {
            PersonBubbleState()
        }
        LaunchedEffect(state) {
            state.scaleUp()
        }
        PersonBubble(
            pfp,
            state,
            Modifier.offset { worldToScreen(position) }
        )
    }

    groups.forEach {
        val iter = it.bubbles.iterator()
        val a = iter.next()
        val b = iter.next()
        MergedPersonBubbles(
            a,
            b,
            it.bubbles.size,
            Modifier.offset { worldToScreen(it.pos) }
        )
    }

    val currFreeBubbles = freeBubbles.map { it.icon }.toSet()
    val toRemove = freeBubbleState.entries.filter { [pfp] -> pfp !in currFreeBubbles }
    toRemove.forEach { [pfp, state] ->
        PersonBubble(pfp, state, Modifier.offset { worldToScreen(peopleMap[pfp]!!) })
        LaunchedEffect(state) {
            state.scaleDown()
            freeBubbleState.remove(pfp)
        }
    }

// Marker for correct position of a bubble on screen
//    Box(Modifier
//        .offset { worldToScreen(Offset(18871f, 6449f)) }
//        .size(5.dp)
//        .background(Color.Red))
}

data class ComputedGroup(var pos: Offset, var bubbles: List<Int>)

fun bubbleArrangement(
    people: List<Person>,
    zoom: Float
): Pair<List<Person>, List<ComputedGroup>> {
    data class Group(val id: Int, var sumOfPos: Offset, var count: Int = 1)

    // free bubbles are not present in this map
    val pfpToGroup = mutableMapOf<Int, Group>().also { pfpToGroup ->
        people.forAllPairs { [_, pfpA, posA], [_, pfpB, posB] ->
            if ((posB - posA).getDistance() < 200f / zoom) {
                if (pfpB in pfpToGroup && pfpA in pfpToGroup) {
                    val groupA = pfpToGroup[pfpA]!!
                    val groupB = pfpToGroup[pfpB]!!

                    pfpToGroup.entries.mapNotNull { [k, v] -> if (v === groupB) k else null }
                        .forEach {
                            pfpToGroup[it] = groupA
                        }

                    groupA.sumOfPos += groupB.sumOfPos
                    groupA.count += groupB.count
                } else {
                    val [inGroup, notInGroup] = when {
                        pfpA in pfpToGroup -> pfpA to pfpB
                        pfpB in pfpToGroup -> pfpB to pfpA
                        else -> {
                            pfpToGroup[pfpA] = Group(pfpA, posA)
                            pfpA to pfpB
                        }
                    }
                    val group = pfpToGroup[inGroup]!!
                    assert(notInGroup !in pfpToGroup)
                    pfpToGroup[notInGroup] = group
                    // avg is somehow still fucked up
                    group.sumOfPos += posB
                    group.count++
                }
//                    println(
//                        pfpToGroup.entries
//                            .groupBy { it.value }
//                            .map { (a, b) -> a to b.map { it.key } }
//                            .joinToString("\n  ") { (k, v) ->
//                                "$k: $v"
//                            })
            }
        }
    }


    return people.filter { [_, k] -> k !in pfpToGroup.keys }.sortedBy { [_, k] -> k } to
            pfpToGroup.entries.groupBy {
                it.value
            }
                .map { [group, entries] ->
                    ComputedGroup(
                        group.sumOfPos / group.count.toFloat(),
                        entries.map { [k] -> k }.sorted()
                    )
                }
                .sortedBy { it.bubbles.first() }
}

