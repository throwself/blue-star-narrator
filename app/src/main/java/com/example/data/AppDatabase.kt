package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [PlaceEntity::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun placeDao(): PlaceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chicago_treasure_map_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(database.placeDao())
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun populateInitialData(dao: PlaceDao) {
            val defaultPlaces = listOf(
                PlaceEntity(name = "Gale Street Inn", ns = 4914, ew = -5400, acronym = "GSI", industryHours = "Mondays 11:00 PM – 1:00 AM"),
                PlaceEntity(name = "Timothy O'Toole's", ns = 622, ew = 250, acronym = "TOT", industryHours = "Sundays & Mondays 9:00 PM – Close"),
                PlaceEntity(name = "Moretti's (Edison Park)", ns = 6727, ew = -7400, acronym = "MEP", industryHours = "Tuesdays 8:00 PM – Close"),
                PlaceEntity(name = "Scofflaw", ns = 2000, ew = -3200, acronym = "SCO", industryHours = "Wednesdays 10:00 PM – Close"),
                PlaceEntity(name = "Big City Tap", ns = 3200, ew = -1010, acronym = "BCT", industryHours = "Thursdays 9:00 PM – Close")
            )
            for (p in defaultPlaces) {
                dao.insertPlace(p)
            }
        }
    }
}
