package com.example.betwise.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [UserEntity::class, CategoryEntity::class, SessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class BetWiseDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categorySessionsDao(): CategorySessionDao


    companion object {
        @Volatile
        private var INSTANCE: BetWiseDatabase? = null

        fun getDatabase(context: Context): BetWiseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BetWiseDatabase::class.java,
                    "betwise_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                super.onCreate(db)
                // Coroutine to insert data on creation
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = getDatabase(context).categorySessionsDao()
                    val defaultCategories = listOf(
                        CategoryEntity(
                            name = "Slots",
                            description = "Classic and Video Slots",
                            imageUri = ""
                        ),
                        CategoryEntity(
                            name = "Poker",
                            description = "Texas Hold'em and Omaha",
                            imageUri = ""
                        ),
                        CategoryEntity(
                            name = "Roulette",
                            description = "European and American Tables",
                            imageUri = ""
                        ),
                        CategoryEntity(
                            name = "Blackjack",
                            description = "Beat the dealer to 21",
                            imageUri = ""
                        ),
                        CategoryEntity(
                            name = "Lucky Wheel",
                            description = "Spin for prizes",
                            imageUri = ""
                        )
                    )
                    defaultCategories.forEach { dao.insertCategory(it) }


                }

            }
        }
    }
}