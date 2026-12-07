package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.PlaceEntity
import com.example.data.PlaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PlaceRepository

    val places: StateFlow<List<PlaceEntity>>

    private val _selectedDay = MutableStateFlow<DayOfWeek>(LocalDate.now().dayOfWeek)
    val selectedDay: StateFlow<DayOfWeek> = _selectedDay.asStateFlow()

    init {
        val placeDao = AppDatabase.getDatabase(application).placeDao()
        repository = PlaceRepository(placeDao)
        places = repository.allPlaces.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Ensure all default places are present
        viewModelScope.launch {
            val currentPlaces = repository.allPlaces.first()
            val defaultPlaces = listOf(
                PlaceEntity(name = "Gale Street Inn", ns = 4914, ew = -5400, acronym = "GSI", industryHours = "Mondays 11:00 PM – 1:00 AM"),
                PlaceEntity(name = "Timothy O'Toole's", ns = 622, ew = 250, acronym = "TOT", industryHours = "Sundays & Mondays 9:00 PM – Close"),
                PlaceEntity(name = "Moretti's (Edison Park)", ns = 6727, ew = -7400, acronym = "MEP", industryHours = "Tuesdays 8:00 PM – Close"),
                PlaceEntity(name = "Scofflaw", ns = 2000, ew = -3200, acronym = "SCO", industryHours = "Wednesdays 10:00 PM – Close"),
                PlaceEntity(name = "Big City Tap", ns = 3200, ew = -1010, acronym = "BCT", industryHours = "Thursdays 9:00 PM – Close")
            )
            for (defaultPlace in defaultPlaces) {
                if (currentPlaces.none { it.name.equals(defaultPlace.name, ignoreCase = true) }) {
                    repository.insert(defaultPlace)
                }
            }
        }
    }

    fun setSelectedDay(day: DayOfWeek) {
        _selectedDay.value = day
    }

    fun addPlace(name: String, ns: Int, ew: Int, acronym: String, industryHours: String) {
        viewModelScope.launch {
            repository.insert(PlaceEntity(name = name, ns = ns, ew = ew, acronym = acronym, industryHours = industryHours))
        }
    }

    fun deletePlace(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun resetPlaces() {
        viewModelScope.launch {
            repository.resetToDefault()
        }
    }
}
