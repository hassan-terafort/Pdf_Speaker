package com.example.pdfspeaker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.pdfspeaker.data.local.converters.Converters
import com.example.pdfspeaker.data.models.Voice

@Database(entities = [User::class, Voice::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class UserDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun cacheDao(): CacheDao

}