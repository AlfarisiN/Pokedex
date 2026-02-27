package com.project.pokedex.data

import com.couchbase.lite.Database
import com.project.pokedex.data.local.CouchbaseProvider
import com.project.pokedex.domain.repository.Repository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Manual DI container (Service Locator) to avoid Hilt issues.
 */
object Graph {

    private val loggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiServices: ApiServices by lazy {
        retrofit.create(ApiServices::class.java)
    }

    private val database: Database
        get() = CouchbaseProvider.database()

    val repository: Repository by lazy {
        RepositoryImpl(
            api = apiServices,
            db = database
        )
    }
}

