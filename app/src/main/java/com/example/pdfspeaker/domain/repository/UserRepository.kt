package com.example.pdfspeaker.domain.repository

import com.example.pdfspeaker.data.local.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    fun addUser(user: User)
    fun deleteUser(user: User)


    suspend fun  saveUserEntry(name: String)

    fun getUserEntry(): Flow<String>
}