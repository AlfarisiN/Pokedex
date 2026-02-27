package com.project.pokedex.data.local

import android.content.Context
import com.couchbase.lite.CouchbaseLite
import com.couchbase.lite.Database

object CouchbaseProvider {

    private const val DB_NAME = "pokedex-db"

    private var database: Database? = null

    fun init(context: Context) {
        if (database != null) return
        CouchbaseLite.init(context)
        database = Database(DB_NAME)
    }

    fun database(): Database =
        database ?: error("Couchbase database is not initialized. Call CouchbaseProvider.init(context) first.")
}

