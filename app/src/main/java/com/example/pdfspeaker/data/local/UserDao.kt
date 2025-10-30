package com.example.pdfspeaker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert

@Dao
interface UserDao {

    @Insert
    fun addUser(user: User)

    @Delete
    fun deleteUser(user: User)
}