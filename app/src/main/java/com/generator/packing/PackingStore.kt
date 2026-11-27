package com.generator.packing

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class PackingStore(context: Context) {
    private val file = File(context.filesDir, "packing-lists.json")
    private val lists = MutableStateFlow(read())
    val packingLists: StateFlow<List<PackingList>> = lists.asStateFlow()

    @Synchronized
    fun upsert(list: PackingList) {
        val next = current().filterNot { it.id == list.id } + list
        replace(next)
    }

    @Synchronized
    fun delete(id: String) {
        replace(current().filterNot { it.id == id })
    }

    private fun current(): List<PackingList> = lists.value

    private fun replace(next: List<PackingList>) {
        val sorted = next.sortedBy { it.name.lowercase() }
        write(sorted)
        lists.value = sorted
    }

    private fun read(): List<PackingList> {
        if (!file.exists()) return emptyList()
        val array = JSONArray(file.readText())
        return buildList {
            for (index in 0 until array.length()) {
                val obj = array.getJSONObject(index)
                add(
                    PackingList(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        items = readItems(obj.getJSONArray("items"))
                    )
                )
            }
        }.sortedBy { it.name.lowercase() }
    }

    private fun readItems(array: JSONArray): List<PackingItem> {
        return buildList {
            for (index in 0 until array.length()) {
                val obj = array.getJSONObject(index)
                add(
                    PackingItem(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        packed = obj.optBoolean("packed")
                    )
                )
            }
        }
    }

    private fun write(list: List<PackingList>) {
        val array = JSONArray()
        list.forEach { packingList ->
            val items = JSONArray()
            packingList.items.forEach { item ->
                items.put(
                    JSONObject()
                        .put("id", item.id)
                        .put("name", item.name)
                        .put("packed", item.packed)
                )
            }
            array.put(
                JSONObject()
                    .put("id", packingList.id)
                    .put("name", packingList.name)
                    .put("items", items)
            )
        }
        file.writeText(array.toString())
    }
}
