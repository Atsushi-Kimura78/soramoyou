package com.atsushi.soramoyou.ui

import android.Manifest
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.atsushi.soramoyou.data.FavoritesStore
import com.atsushi.soramoyou.data.LocationProvider
import com.atsushi.soramoyou.data.Place
import com.atsushi.soramoyou.data.WeatherBundle
import com.atsushi.soramoyou.data.WeatherRepository
import com.atsushi.soramoyou.widget.WeatherWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

sealed interface UiState {
    data object Loading : UiState
    data class Success(val bundle: WeatherBundle) : UiState
    data class Error(val message: String) : UiState
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository()
    private val store = FavoritesStore(application)
    private val locationProvider = LocationProvider(application)

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _places = MutableStateFlow<List<Place>>(emptyList())
    val places: StateFlow<List<Place>> = _places.asStateFlow()

    private val _selectedIndex = MutableStateFlow(0)
    val selectedIndex: StateFlow<Int> = _selectedIndex.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _locationPermissionGranted = MutableStateFlow(hasLocationPermission())
    val locationPermissionGranted: StateFlow<Boolean> = _locationPermissionGranted.asStateFlow()

    private var currentPlace: Place? = null
    private var fetchJob: Job? = null
    private var initJob: Job? = null

    init {
        initialize()
    }

    private fun hasLocationPermission(): Boolean {
        val ctx = getApplication<Application>()
        return ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    private fun same(a: Place, b: Place): Boolean =
        abs(a.latitude - b.latitude) < 0.01 && abs(a.longitude - b.longitude) < 0.01

    private fun buildPlaces(): List<Place> {
        val favorites = store.loadFavorites()
        val current = currentPlace
        val list = ArrayList<Place>()
        if (current != null) {
            list.add(current)
            favorites.forEach { f -> if (!same(f, current)) list.add(f) }
        } else {
            list.addAll(favorites)
            val last = store.loadLastPlace()?.copy(isCurrentLocation = false)
            if (last != null && list.none { same(it, last) }) list.add(last)
        }
        if (list.isEmpty()) list.add(Place("東京", 35.6895, 139.6917))
        return list
    }

    private fun initialize() {
        initJob?.cancel()
        initJob = viewModelScope.launch {
            _uiState.value = UiState.Loading
            currentPlace = try {
                locationProvider.currentLocation()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            val list = buildPlaces()
            _places.value = list
            _selectedIndex.value = 0
            load(list[0], showLoading = true)
        }
    }

    fun onPermissionResult(granted: Boolean) {
        val changed = _locationPermissionGranted.value != granted
        _locationPermissionGranted.value = granted
        if (granted && (changed || currentPlace == null)) {
            initialize()
        }
    }

    fun selectPlace(index: Int) {
        val list = _places.value
        if (index !in list.indices) return
        _selectedIndex.value = index
        load(list[index], showLoading = true)
    }

    fun refresh() {
        val list = _places.value
        val place = list.getOrNull(_selectedIndex.value) ?: return
        load(place, showLoading = false)
    }

    private fun load(place: Place, showLoading: Boolean) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            if (showLoading) _uiState.value = UiState.Loading else _isRefreshing.value = true
            try {
                val bundle = repository.fetch(place)
                _uiState.value = UiState.Success(bundle)
                persist(bundle)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (showLoading || _uiState.value !is UiState.Success) {
                    _uiState.value = UiState.Error("天気情報を取得できませんでした。通信状況を確認してください。")
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private fun persist(bundle: WeatherBundle) {
        store.saveLastPlace(bundle.place)
        store.saveWidgetWeather(
            bundle.place.name,
            bundle.current.weatherText,
            bundle.current.temperature,
            bundle.current.iconName
        )
        val ctx = getApplication<Application>()
        val manager = AppWidgetManager.getInstance(ctx)
        val component = ComponentName(ctx, WeatherWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                setComponent(component)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            ctx.sendBroadcast(intent)
        }
    }

    suspend fun searchPlaces(query: String): List<Place> = repository.searchPlaces(query)

    fun addFavorite(place: Place) {
        val favorites = store.loadFavorites()
        val target = place.copy(isCurrentLocation = false)
        if (favorites.none { same(it, target) }) {
            store.saveFavorites(favorites + target)
        }
        val list = buildPlaces()
        _places.value = list
        val idx = list.indexOfFirst { same(it, target) }.coerceAtLeast(0)
        _selectedIndex.value = idx
        load(list[idx], showLoading = true)
    }

    fun removeFavorite(place: Place) {
        val selected = _places.value.getOrNull(_selectedIndex.value)
        store.saveFavorites(store.loadFavorites().filterNot { same(it, place) })
        val list = buildPlaces()
        _places.value = list
        val removedSelected = selected == null || same(selected, place)
        if (removedSelected) {
            _selectedIndex.value = 0
            load(list[0], showLoading = true)
        } else {
            _selectedIndex.value = list.indexOfFirst { same(it, selected!!) }.coerceAtLeast(0)
        }
    }
}
