package com.kaushalya.karnataka.data.db

import androidx.room.TypeConverter
import com.kaushalya.karnataka.data.db.entity.PriceUnit
import com.kaushalya.karnataka.data.db.entity.UserRole
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter fun fromStringList(value: List<String>): String = json.encodeToString(value)
    @TypeConverter fun toStringList(value: String): List<String> = json.decodeFromString(value)

    @TypeConverter fun fromTradeCategory(value: TradeCategory): String = value.name
    @TypeConverter fun toTradeCategory(value: String): TradeCategory = TradeCategory.valueOf(value)

    @TypeConverter fun fromPriceUnit(value: PriceUnit): String = value.name
    @TypeConverter fun toPriceUnit(value: String): PriceUnit = PriceUnit.valueOf(value)

    @TypeConverter fun fromUserRole(value: UserRole): String = value.name
    @TypeConverter fun toUserRole(value: String): UserRole = UserRole.valueOf(value)
}
