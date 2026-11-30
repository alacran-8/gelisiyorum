package com.gunlukgelisim.app.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromCategory(category: Category): String = category.name

    @TypeConverter
    fun toCategory(value: String): Category =
        runCatching { Category.valueOf(value) }.getOrDefault(Category.OZEL)

    @TypeConverter
    fun fromRoutineType(type: RoutineType): String = type.name

    @TypeConverter
    fun toRoutineType(value: String): RoutineType =
        runCatching { RoutineType.valueOf(value) }.getOrDefault(RoutineType.NORMAL)
}
