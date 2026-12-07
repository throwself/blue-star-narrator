package com.example.data

import kotlinx.coroutines.flow.Flow

class PlaceRepository(private val placeDao: PlaceDao) {
    val allPlaces: Flow<List<PlaceEntity>> = placeDao.getAllPlaces()

    suspend fun insert(place: PlaceEntity) {
        placeDao.insertPlace(place)
    }

    suspend fun deleteById(id: Long) {
        placeDao.deletePlaceById(id)
    }

    suspend fun resetToDefault() {
        placeDao.deleteAllPlaces()
        val defaultPlaces = listOf(
            PlaceEntity(name = "Gale Street Inn", ns = 4914, ew = -5400, acronym = "GSI", industryHours = "Mondays 11:00 PM – 1:00 AM"),
            PlaceEntity(name = "Timothy O'Toole's", ns = 622, ew = 250, acronym = "TOT", industryHours = "Sundays & Mondays 9:00 PM – Close"),
            PlaceEntity(name = "Moretti's (Edison Park)", ns = 6727, ew = -7400, acronym = "MEP", industryHours = "Tuesdays 8:00 PM – Close"),
            PlaceEntity(name = "Scofflaw", ns = 2000, ew = -3200, acronym = "SCO", industryHours = "Wednesdays 10:00 PM – Close"),
            PlaceEntity(name = "Big City Tap", ns = 3200, ew = -1010, acronym = "BCT", industryHours = "Thursdays 9:00 PM – Close")
        )
        for (p in defaultPlaces) {
            placeDao.insertPlace(p)
        }
    }
}
