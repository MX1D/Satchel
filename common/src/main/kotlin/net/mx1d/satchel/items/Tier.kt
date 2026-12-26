package net.mx1d.satchel.items

import net.minecraft.network.codec.ByteBufCodecs

enum class Tier(val id: String, val rows: Int) {
    LEATHER("satchel", 2),
    COPPER("copper_satchel", 3),
    IRON("iron_satchel", 4),
    DIAMOND("diamond_satchel", 5),
    NETHERITE("netherite_satchel", 6);

    val slots = rows * 9

    companion object {
        val STREAM_CODEC = ByteBufCodecs.idMapper(entries::get, Tier::ordinal)
    }
}
