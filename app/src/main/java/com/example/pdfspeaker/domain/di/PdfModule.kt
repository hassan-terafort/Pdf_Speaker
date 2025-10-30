package com.example.pdfspeaker.domain.di


import android.content.Context
import androidx.room.AutoMigration
import androidx.room.ProvidedAutoMigrationSpec
import androidx.room.Room
import androidx.room.migration.AutoMigrationSpec
import com.example.pdfspeaker.data.local.CacheDao
import com.example.pdfspeaker.data.local.UserDao
import com.example.pdfspeaker.data.local.UserDatabase
import com.example.pdfspeaker.data.remote.CloudTTSApi
import com.example.pdfspeaker.data.repository.UserRepositoryImpl
import com.example.pdfspeaker.domain.repository.UserRepository
import com.example.pdfspeaker.domain.tts.TTSProvider
import com.example.pdfspeaker.data.tts.TTSProviderImpl
import com.example.pdfspeaker.ui.utils.API_KEY
import com.example.pdfspeaker.ui.utils.BASE_URL
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PdfModule {


    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): UserDatabase {
        return Room.databaseBuilder(context, UserDatabase::class.java, "user-database")
            .fallbackToDestructiveMigration() // This will reset on any version change
            .build()
    }


    @Provides
    fun provideUserDao(userDatabase: UserDatabase): UserDao {
        return userDatabase.userDao()
    }


    @Provides
    fun provideCacheDao(userDatabase: UserDatabase): CacheDao {
        return userDatabase.cacheDao()
    }


    @Provides
    @Singleton
    fun provideUserRepository(
        userDao: UserDao,
        @ApplicationContext context: Context
    ): UserRepository {
        return UserRepositoryImpl(userDao = userDao, context = context)
    }


    @Provides
    @Singleton
    fun provideTtsEngine(
        @ApplicationContext context: Context,
        cloudTTSApi: CloudTTSApi,
        cacheDao: CacheDao
    ): TTSProvider {
        return TTSProviderImpl(context, cloudTTSApi,cacheDao)
    }


    @Singleton
    @Provides
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()

                val originalHttpUrl = originalRequest.url

                // Add API key as query parameter
                val newUrl = originalHttpUrl.newBuilder()
                    .addQueryParameter("key", API_KEY)
                    .build()

                val newRequest = originalRequest.newBuilder()
                    .url(newUrl)
                    .header("Content-Type", "application/json")
                    .build()

                chain.proceed(newRequest)

            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    fun provideRetrofit(httpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder().baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(httpClient)
            .build()
    }

    @Singleton
    @Provides
    fun provideCloudTTSApi(retrofit: Retrofit): CloudTTSApi {
        return retrofit.create(CloudTTSApi::class.java)
    }
}