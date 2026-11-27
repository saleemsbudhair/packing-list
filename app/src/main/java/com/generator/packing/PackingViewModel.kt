package com.generator.packing

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.StateFlow

class PackingViewModel(application: Application) : AndroidViewModel(application) {
    private val store = (application as PackingApp).store
    val lists: StateFlow<List<PackingList>> = store.packingLists

    fun save(list: PackingList) {
        store.upsert(list.copy(name = list.name.trim()))
    }

    fun delete(id: String) {
        store.delete(id)
    }

    fun duplicate(list: PackingList) {
        store.upsert(list.duplicate())
    }
}
