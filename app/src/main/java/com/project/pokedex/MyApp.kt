package com.project.pokedex

import android.app.Application
import com.project.pokedex.data.local.CouchbaseProvider

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CouchbaseProvider.init(this)
    }
}
