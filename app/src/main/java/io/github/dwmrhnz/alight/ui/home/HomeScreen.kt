package io.github.dwmrhnz.alight.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.dwmrhnz.alight.data.model.Station
import io.github.dwmrhnz.alight.ui.components.LineDotIndicator
import io.github.dwmrhnz.alight.ui.components.StationCodeBadge
import io.github.dwmrhnz.alight.ui.components.WarningBanner
import io.github.dwmrhnz.alight.ui.theme.AlightSpacing
import io.github.dwmrhnz.alight.ui.theme.parseHexColor

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onSearchQueryChange: (String) -> Unit,
    onLineSelected: (String?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onStationClick: (Station) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBatteryBanner: Boolean = true,
    onBatteryBannerClick: () -> Unit = {},
    activeTrackingLabel: String? = null,
    onTrackingBarClick: () -> Unit = {},
) {
    val lineColors = uiState.lines.associate { it.id to it.colorHex }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            HomeTopBar(onSettingsClick)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = AlightSpacing.pageMargin,
                    end = AlightSpacing.pageMargin,
                    bottom = AlightSpacing.gutterXl,
                ),
            ) {
                if (activeTrackingLabel != null) {
                    item(key = "tracking_bar") {
                        TrackingResumeBar(
                            label = activeTrackingLabel,
                            onClick = onTrackingBarClick,
                            modifier = Modifier.padding(bottom = AlightSpacing.gutterMd),
                        )
                    }
                }
                if (showBatteryBanner) {
                    item(key = "banner") {
                        WarningBanner(
                            text = "Battery optimization is active",
                            subtext = "Tap to set Unrestricted so alarms stay reliable",
                            onClick = onBatteryBannerClick,
                            modifier = Modifier.padding(bottom = AlightSpacing.gutterMd),
                        )
                    }
                }
                item(key = "search") {
                    SearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                    )
                }
                item(key = "chips") {
                    LineFilterRow(
                        uiState = uiState,
                        onLineSelected = onLineSelected,
                        modifier = Modifier.padding(vertical = AlightSpacing.gutterMd),
                    )
                }
                if (uiState.favoriteStations.isNotEmpty() && uiState.searchQuery.isEmpty()) {
                    item(key = "favorites") {
                        Column(Modifier.padding(bottom = AlightSpacing.gutterMd)) {
                            Text(
                                text = "Favorites",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = AlightSpacing.gutterSm),
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(AlightSpacing.gutterSm)) {
                                items(uiState.favoriteStations, key = { it.id }) { station ->
                                    FavoriteCard(
                                        station = station,
                                        dotColors = dotColors(station, lineColors),
                                        onClick = { onStationClick(station) },
                                    )
                                }
                            }
                        }
                    }
                }
                if (!uiState.isLoading && uiState.filteredStations.isEmpty()) {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = AlightSpacing.gutterXl),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No stations found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                items(uiState.filteredStations, key = { it.id }) { station ->
                    StationRow(
                        station = station,
                        dotColors = dotColors(station, lineColors),
                        isFavorite = station.id in uiState.favoriteIds,
                        onClick = { onStationClick(station) },
                        onToggleFavorite = { onToggleFavorite(station.id) },
                    )
                }
            }
        }
    }
}

private fun dotColors(station: Station, lineColors: Map<String, String>): List<String> =
    station.lineIds.mapNotNull { lineColors[it] }

@Composable
private fun HomeTopBar(onSettingsClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AlightSpacing.pageMargin, end = AlightSpacing.gutterSm)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Alight",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onSettingsClick, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(start = AlightSpacing.gutterLg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(AlightSpacing.gutterMd))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search destination station...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        inner()
                    }
                },
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Spacer(Modifier.width(AlightSpacing.gutterLg))
            }
        }
    }
}

@Composable
private fun LineFilterRow(
    uiState: HomeUiState,
    onLineSelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AlightSpacing.gutterSm),
    ) {
        FilterChip(
            label = "All",
            selected = uiState.selectedLineId == null,
            onClick = { onLineSelected(null) },
        )
        uiState.lines.forEach { line ->
            FilterChip(
                label = line.name,
                selected = uiState.selectedLineId == line.id,
                dotColorHex = line.colorHex,
                onClick = { onLineSelected(line.id) },
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    dotColorHex: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainer,
        contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
        border = BorderStroke(1.dp, if (selected) scheme.primary else scheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(horizontal = AlightSpacing.gutterLg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (dotColorHex != null) {
                LineDotIndicator(listOf(dotColorHex))
                Spacer(Modifier.width(AlightSpacing.gutterSm))
            }
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun FavoriteCard(
    station: Station,
    dotColors: List<String>,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(160.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .heightIn(min = 72.dp)
                .padding(AlightSpacing.gutterMd),
            verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterSm),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StationCodeBadge(station.code)
                Spacer(Modifier.width(AlightSpacing.gutterSm))
                LineDotIndicator(dotColors)
            }
            Text(
                text = station.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StationRow(
    station: Station,
    dotColors: List<String>,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StationCodeBadge(station.code)
            Spacer(Modifier.width(AlightSpacing.gutterMd))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterXs),
            ) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                LineDotIndicator(dotColors)
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TrackingResumeBar(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(horizontal = AlightSpacing.gutterLg, vertical = AlightSpacing.gutterMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tracking aktif \u2192 Kembali",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
