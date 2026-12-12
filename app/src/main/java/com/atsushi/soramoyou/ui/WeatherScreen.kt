package com.atsushi.soramoyou.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.atsushi.soramoyou.data.DailyForecast
import com.atsushi.soramoyou.data.HourlyForecast
import com.atsushi.soramoyou.data.Place
import com.atsushi.soramoyou.data.WeatherBundle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val places by viewModel.places.collectAsState()
    val selectedIndex by viewModel.selectedIndex.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val permissionGranted by viewModel.locationPermissionGranted.collectAsState()

    var permissionAsked by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionAsked = true
        viewModel.onPermissionResult(result.values.any { it })
    }

    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            permissionAsked = true
            viewModel.onPermissionResult(true)
        } else {
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("空模様") },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "更新")
                    }
                    IconButton(onClick = { showSearch = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "お気に入りを追加")
                    }
                    IconButton(onClick = { showAbout = true }) {
                        Icon(Icons.Filled.Info, contentDescription = "このアプリについて")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (places.isNotEmpty()) {
                LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(places) { index, place ->
                        FilterChip(
                            selected = index == selectedIndex,
                            onClick = { viewModel.selectPlace(index) },
                            label = { Text(place.name) },
                            leadingIcon = if (place.isCurrentLocation) {
                                { Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            } else null,
                            trailingIcon = if (!place.isCurrentLocation) {
                                {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "削除",
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { viewModel.removeFavorite(place) }
                                    )
                                }
                            } else null
                        )
                    }
                }
            }

            if (permissionAsked && !permissionGranted) {
                Text(
                    "位置情報の権限が許可されていないため、現在地の天気は表示できません。地点を追加してご利用ください。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val state = uiState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    is UiState.Error -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(state.message, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        TextButton(onClick = { viewModel.refresh() }) { Text("再試行") }
                    }

                    is UiState.Success -> WeatherContent(state.bundle)
                }
            }
        }
    }

    if (showSearch) {
        SearchDialog(
            onSearch = { viewModel.searchPlaces(it) },
            onSelect = {
                viewModel.addFavorite(it)
                showSearch = false
            },
            onDismiss = { showSearch = false }
        )
    }
    if (showAbout) {
        AboutDialog { showAbout = false }
    }
}

@Composable
private fun WeatherContent(bundle: WeatherBundle) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CurrentSection(bundle)
        if (bundle.hourly.isNotEmpty()) HourlySection(bundle.hourly)
        if (bundle.daily.isNotEmpty()) DailySection(bundle.daily)
        DetailSection(bundle)
        Text(
            bundle.sourceLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CurrentSection(bundle: WeatherBundle) {
    val c = bundle.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WeatherLottie(c.iconName, Modifier.size(200.dp))
        Text(bundle.place.name, style = MaterialTheme.typography.titleMedium)
        Text(c.weatherText, style = MaterialTheme.typography.headlineSmall)
        Text(fmtTemp(c.temperature), style = MaterialTheme.typography.displayLarge)
        Text(
            "体感 ${fmtTemp(c.apparentTemperature)}　最高 ${fmtTemp(c.tempMax)} / 最低 ${fmtTemp(c.tempMin)}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "降水確率 ${fmtPop(c.precipitationProbability)}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun WeatherLottie(iconName: String, modifier: Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("lottie/$iconName.json"))
    val progress by animateLottieCompositionAsState(
        composition,
        iterations = LottieConstants.IterateForever
    )
    LottieAnimation(composition = composition, progress = { progress }, modifier = modifier)
}

@Composable
private fun SvgIcon(iconName: String, size: Int) {
    AsyncImage(
        model = "file:///android_asset/icons/$iconName.svg",
        contentDescription = null,
        modifier = Modifier.size(size.dp)
    )
}

@Composable
private fun HourlySection(hourly: List<HourlyForecast>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
                "時間ごとの予報",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(hourly) { h ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(h.timeLabel, style = MaterialTheme.typography.bodySmall)
                        SvgIcon(h.iconName, 40)
                        Text(fmtTemp(h.temperature), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            fmtPop(h.precipitationProbability),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailySection(daily: List<DailyForecast>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("週間予報", style = MaterialTheme.typography.titleSmall)
            daily.forEachIndexed { i, d ->
                if (i > 0) HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(d.dateLabel, modifier = Modifier.width(72.dp), style = MaterialTheme.typography.bodyMedium)
                    SvgIcon(d.iconName, 36)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        d.weatherText,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2
                    )
                    Text(
                        fmtPop(d.precipitationProbability),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(44.dp),
                        textAlign = TextAlign.End
                    )
                    Text(
                        "${fmtTemp(d.tempMax)} / ${fmtTemp(d.tempMin)}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.width(80.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSection(bundle: WeatherBundle) {
    val c = bundle.current
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("詳細", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth()) {
                DetailItem("風速", "%.1f m/s".format(c.windSpeed), Modifier.weight(1f))
                DetailItem("風向", windDirectionName(c.windDirection), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                DetailItem("湿度", "${c.humidity}%", Modifier.weight(1f))
                DetailItem("日の出", c.sunrise ?: "--", Modifier.weight(1f))
                DetailItem("日の入り", c.sunset ?: "--", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun SearchDialog(
    onSearch: suspend (String) -> List<Place>,
    onSelect: (Place) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Place>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun doSearch() {
        val q = query.trim()
        if (q.isEmpty() || searching) return
        searching = true
        message = null
        scope.launch {
            try {
                results = onSearch(q)
                if (results.isEmpty()) message = "見つかりませんでした"
            } catch (e: Exception) {
                results = emptyList()
                message = "検索に失敗しました"
            } finally {
                searching = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("地点を追加") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    label = { Text("地名") },
                    trailingIcon = {
                        IconButton(onClick = { doSearch() }) {
                            Icon(Icons.Filled.Search, contentDescription = "検索")
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { doSearch() }),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                if (searching) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
                message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                Column(
                    modifier = Modifier
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    results.forEach { p ->
                        Text(
                            p.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(p) }
                                .padding(vertical = 12.dp)
                        )
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("閉じる") } }
    )
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("空模様について") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("データ出典", style = MaterialTheme.typography.titleSmall)
                Text("・気象庁 天気予報データ（日本国内）\n・Open-Meteo（https://open-meteo.com/ ）による気象・ジオコーディングデータ")
                Spacer(Modifier.height(12.dp))
                Text("アイコン・アニメーション", style = MaterialTheme.typography.titleSmall)
                Text("Meteocons by Bas Milius（MIT License）\nhttps://github.com/basmilius/weather-icons")
                Spacer(Modifier.height(12.dp))
                Text("ライセンス全文はアプリ内アセット LICENSE-Meteocons.txt に同梱しています。", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("閉じる") } }
    )
}

private fun fmtTemp(value: Double?): String =
    value?.let { "${it.roundToInt()}°" } ?: "--"

private fun fmtPop(value: Int?): String =
    value?.let { "$it%" } ?: "--%"

private val WIND_NAMES = arrayOf(
    "北", "北北東", "北東", "東北東", "東", "東南東", "南東", "南南東",
    "南", "南南西", "南西", "西南西", "西", "西北西", "北西", "北北西"
)

private fun windDirectionName(degrees: Int): String {
    val normalized = ((degrees % 360) + 360) % 360
    val index = ((normalized + 11.25) / 22.5).toInt() % 16
    return WIND_NAMES[index]
}
