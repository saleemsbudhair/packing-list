package com.generator.packing

import java.util.UUID

data class PackingItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val packed: Boolean = false
)

data class PackingList(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val items: List<PackingItem> = emptyList()
) {
    val packedCount: Int get() = items.count { it.packed }
}

fun starterLists(): List<PackingList> {
    return listOf(
        template(
            "Weekend trip",
            listOf("Clothes", "Toothbrush", "Charger", "Medication", "Passport or ID", "Jacket", "Socks", "Headphones")
        ),
        template(
            "Hospital bag",
            listOf("ID", "Insurance card", "Medication list", "Phone charger", "Comfortable clothes", "Toiletries", "Glasses", "Slippers")
        ),
        template(
            "Moving house",
            listOf("Boxes", "Tape", "Markers", "Important documents", "Charger", "Toiletries", "Basic tools", "Bedding", "Snacks")
        )
    )
}

private fun template(name: String, items: List<String>): PackingList {
    return PackingList(
        name = name,
        items = items.map { PackingItem(name = it) }
    )
}

fun PackingList.duplicate(): PackingList {
    return PackingList(
        name = "Copy of $name",
        items = items.map { it.copy(id = UUID.randomUUID().toString(), packed = false) }
    )
}
