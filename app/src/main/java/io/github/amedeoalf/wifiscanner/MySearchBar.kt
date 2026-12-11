package io.github.amedeoalf.wifiscanner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun MySearchBar(
    textFieldState: TextFieldState,
    onSearch: (String) -> Unit,
    searchResults: List<SearchResult>,
    onSelect: suspend (idx: Int) -> Unit,
    modifier: Modifier = Modifier.Companion
) {
    val searchBarState = rememberSearchBarState()
    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState,
            searchBarState,
            onSearch,
            placeholder = { Text("Cerca sulla mappa") },
            leadingIcon = {
                Icon(painterResource(R.drawable.search_24px), "Search icon")
            },
        )
    }
    val scope = rememberCoroutineScope()
    Box(modifier) {
        ExpandedFullScreenSearchBar(searchBarState, inputField) {
            LazyColumn() {
                itemsIndexed(
                    searchResults,
                    key = { _, it -> it.name }
                ) { idx, it ->
                    if (idx != 0) HorizontalDivider(Modifier.padding(horizontal = 10.dp))
                    it.ResultRow {
                        scope.launch {
                            searchBarState.animateToCollapsed()
                            onSelect(idx)
                        }
                    }
                }
            }
        }
        SearchBar(searchBarState, inputField)
    }
}

data class SearchResult(val name: String, val type: Type, val position: Offset) {
    enum class Type {
        Person,
        Location
    }

    @Composable
    fun ResultRow(onClick: () -> Unit) {
        val [icon, desc] = when (type) {
            Type.Person -> painterResource(R.drawable.person_24px) to "Person icon"
            Type.Location -> painterResource(R.drawable.outline_location_on_24) to "Location icon"
        }
        val interactionSource = remember { MutableInteractionSource() }
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(interactionSource, indication = ripple(), onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                icon, desc, Modifier
                    .size(60.dp)
                    .padding(15.dp)
            )
            Column() {
                Text(name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    type.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

