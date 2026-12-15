package pl.polsl.mt.compass.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.polsl.mt.compass.R
import pl.polsl.mt.compass.geo.GeoMath
import pl.polsl.mt.compass.notify.MissionNotifier

@Composable
fun CompassScreen(
    viewModel: QuestViewModel,
    notifier: MissionNotifier,
    compassAvailable: Boolean,
    onScan: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    @Suppress("UNUSED_VARIABLE") val view = LocalView.current // needed in Part 8
    val snackbar = remember { SnackbarHostState() }

    // One-off events: snackbar messages, haptics and notifications.
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is QuestEvent.Added -> snackbar.showSnackbar(context.getString(R.string.added, event.name))
                is QuestEvent.Duplicate -> snackbar.showSnackbar(context.getString(R.string.duplicate, event.name))
                is QuestEvent.Invalid -> snackbar.showSnackbar(context.getString(R.string.invalid, event.raw.take(40)))
                is QuestEvent.Found -> {
                    // TODO Part 8: haptic feedback + notification
                }
                is QuestEvent.AllFound -> {
                    // TODO Part 8: notification
                }
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                state.target.destination.name,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            )
            Text(
                state.distanceKm?.let { GeoMath.formatDistance(it) } ?: "…",
                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
            )
            Text(state.directions(context), style = MaterialTheme.typography.bodyMedium)

            CompassDial(
                relative = state.relative,
                lockProgress = state.lockProgress,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )

            Text(state.hint(context), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            if (state.compassUnreliable || !compassAvailable) {
                Text(
                    stringResource(if (compassAvailable) R.string.compass_warning else R.string.no_compass),
                    color = colorResource(R.color.warning),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(state.locationText(context), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                TextButton(onClick = viewModel::refreshLocation) { Text(stringResource(R.string.refresh_location)) }
                TextButton(onClick = viewModel::useDefaultLocation) { Text(stringResource(R.string.use_default)) }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.missions), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = viewModel::resetProgress) { Text(stringResource(R.string.reset)) }
            }
            MissionList(rows = state.rows(context), onSelect = viewModel::select, modifier = Modifier.height(160.dp))

            Button(
                onClick = onScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) { Text(stringResource(R.string.scan_card)) }
        }
    }
}

@Suppress("unused") private const val ALL_FOUND_ID = 1000

/** Arrow inside a lock-progress ring. The arrow angle is "unwrapped" so it never spins the long way round. */
@Composable
private fun CompassDial(relative: Float?, lockProgress: Float, modifier: Modifier = Modifier) {
    // TODO Part 5: rotate the arrow by `relative` (the short way round)
    val arrowAngle = 0f

    Box(modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { lockProgress },
            modifier = Modifier.size(240.dp),
            color = colorResource(R.color.lock_ring),
            strokeWidth = 10.dp,
        )
        Image(
            painter = painterResource(R.drawable.ic_arrow),
            contentDescription = stringResource(R.string.arrow_description),
            modifier = Modifier
                .size(180.dp)
                .rotate(arrowAngle)
                .alpha(if (relative == null) 0.3f else 1f),
        )
    }
}

@Composable
private fun MissionList(rows: List<MissionRow>, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxWidth()) {
        items(rows, key = { it.index }) { row ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (row.selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                    .clickable { onSelect(row.index) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    row.name,
                    fontWeight = if (row.selected) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(row.distance, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
                Text(row.status, textAlign = TextAlign.End, modifier = Modifier.width(72.dp))
            }
        }
    }
}
