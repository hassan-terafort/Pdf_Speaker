package com.example.pdfspeaker.data.repository

import android.content.Context
import androidx.datastore.dataStore
import androidx.datastore.dataStoreFile
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.pdfspeaker.data.local.User
import com.example.pdfspeaker.data.local.UserDao
import com.example.pdfspeaker.data.repository.UserRepositoryImpl.Companion.USER_PREFERENCE
import com.example.pdfspeaker.domain.repository.UserRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.lang.Exception
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    @ApplicationContext private val context: Context
): UserRepository {

    companion object{

        val USER_ENTRY: Preferences.Key<String> = stringPreferencesKey("user_entry")
        const val USER_PREFERENCE = "user_preferences"
    }


    override fun addUser(user: User) {

        try {
            userDao.addUser(user)
        }catch (e: Exception){
            e.printStackTrace()
        }

    }

    override fun deleteUser(user: User) {

        try {
            userDao.deleteUser(user)
        }catch (e: Exception){
            e.printStackTrace()
        }
    }

    override suspend fun saveUserEntry(name: String) {
        context.dataStore.edit {
            val currentValue = it[USER_ENTRY] ?:""
            it[USER_ENTRY] = currentValue
        }

    }

    override fun getUserEntry() : Flow<String>{

        return context.dataStore.data.map { preferences ->
            preferences[USER_ENTRY] ?: ""
        }
    }

}
private val Context.dataStore by preferencesDataStore(name = USER_PREFERENCE)
