package com.generator.packing

import android.app.Application

class PackingApp : Application() {
    lateinit var store: PackingStore
        private set

    override fun onCreate() {
        super.onCreate()
        store = PackingStore(this)
    }
}
