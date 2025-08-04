package com.pictureperception.app.data.database

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pictureperception.app.domain.model.PictureCategory

class Converters {
    private val gson = Gson()
    
    @TypeConverter
    fun fromStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    @TypeConverter
    fun fromListString(list: List<String>): String {
        return gson.toJson(list)
    }
    
    @TypeConverter
    fun fromPictureCategory(category: PictureCategory): String {
        return category.name
    }
    
    @TypeConverter
    fun toPictureCategory(categoryName: String): PictureCategory {
        return PictureCategory.valueOf(categoryName)
    }
}