package com.pictureperception.app.data.database

import com.pictureperception.app.data.database.dao.PictureDao
import com.pictureperception.app.data.database.entity.PictureEntity
import com.pictureperception.app.domain.model.PictureCategory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SampleDataSeeder @Inject constructor(
    private val pictureDao: PictureDao
) {
    
    suspend fun seedSamplePictures() {
        // Check if data already exists
        val existingPictures = pictureDao.getAllPicturesSync()
        if (existingPictures.isNotEmpty()) {
            // Check if we still have old Unsplash URLs
            val hasOldUrls = existingPictures.any { it.imageUrl.contains("unsplash.com") }
            if (hasOldUrls) {
                // Clear old data and re-seed with local images
                pictureDao.deleteAllPictures()
                android.util.Log.d("SampleDataSeeder", "Cleared old Unsplash images, re-seeding with local images")
            } else {
                return // Data already seeded with local images
            }
        }
        
        val currentTime = System.currentTimeMillis()
        val samplePictures = listOf(
            // RELATIONSHIPS Category
            PictureEntity(
                id = "1",
                title = "Two Travelers",
                description = "Two people with traditional hats looking at a bridge",
                imageUrl = "file:///android_asset/pictures/image_001.jpg",
                category = PictureCategory.RELATIONSHIPS,
                difficultyLevel = 2,
                tags = listOf("companionship", "journey", "perspective"),
                isUnlocked = true,
                orderIndex = 1,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "2",
                title = "Boat Journey",
                description = "People on a boat in calm waters",
                imageUrl = "file:///android_asset/pictures/image_010.jpg",
                category = PictureCategory.AMBITION,
                difficultyLevel = 3,
                tags = listOf("adventure", "teamwork", "exploration"),
                isUnlocked = true,
                orderIndex = 2,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "3",
                title = "Office Collaboration",
                description = "Team working together at a table",
                imageUrl = "file:///android_asset/pictures/image_025.jpg",
                category = PictureCategory.WORK,
                difficultyLevel = 2,
                tags = listOf("collaboration", "productivity", "teamwork"),
                isUnlocked = true,
                orderIndex = 3,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "4",
                title = "Loyal Companion",
                description = "A dog looking back on the beach",
                imageUrl = "file:///android_asset/pictures/image_050.jpg",
                category = PictureCategory.EMOTIONS,
                difficultyLevel = 2,
                tags = listOf("loyalty", "companionship", "contemplation"),
                isUnlocked = true,
                orderIndex = 4,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "5",
                title = "Open Book",
                description = "An old book with pages turning",
                imageUrl = "file:///android_asset/pictures/image_075.jpg",
                category = PictureCategory.ABSTRACT,
                difficultyLevel = 4,
                tags = listOf("knowledge", "wisdom", "stories"),
                isUnlocked = true,
                orderIndex = 5,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "6",
                title = "Abstract Links",
                description = "Interconnected chain links",
                imageUrl = "file:///android_asset/pictures/image_090.jpg",
                category = PictureCategory.ABSTRACT,
                difficultyLevel = 5,
                tags = listOf("connection", "unity", "strength"),
                isUnlocked = true,
                orderIndex = 6,
                createdAt = currentTime
            ),
            
            // Additional varied pictures
            PictureEntity(
                id = "7",
                title = "Morning Journey",
                description = "Early morning scene with possibilities",
                imageUrl = "file:///android_asset/pictures/image_002.jpg",
                category = PictureCategory.NATURE,
                difficultyLevel = 3,
                tags = listOf("dawn", "beginnings", "hope"),
                isUnlocked = true,
                orderIndex = 7,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "8",
                title = "Family Time",
                description = "Intimate family moment",
                imageUrl = "file:///android_asset/pictures/image_003.jpg",
                category = PictureCategory.FAMILY,
                difficultyLevel = 2,
                tags = listOf("togetherness", "warmth", "caring"),
                isUnlocked = true,
                orderIndex = 8,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "9",
                title = "Workplace Dynamics",
                description = "Professional environment interaction",
                imageUrl = "file:///android_asset/pictures/image_004.jpg",
                category = PictureCategory.WORK,
                difficultyLevel = 3,
                tags = listOf("career", "ambition", "professional"),
                isUnlocked = true,
                orderIndex = 9,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "10",
                title = "Emotional Moment",
                description = "A moment of deep feeling",
                imageUrl = "file:///android_asset/pictures/image_005.jpg",
                category = PictureCategory.EMOTIONS,
                difficultyLevel = 4,
                tags = listOf("feelings", "introspection", "vulnerability"),
                isUnlocked = true,
                orderIndex = 10,
                createdAt = currentTime
            ),
            
            // Continue with more varied pictures
            PictureEntity(
                id = "11",
                title = "Conflict Resolution",
                description = "Tension and resolution in progress",
                imageUrl = "file:///android_asset/pictures/image_006.jpg",
                category = PictureCategory.CONFLICT,
                difficultyLevel = 4,
                tags = listOf("tension", "resolution", "challenge"),
                isUnlocked = true,
                orderIndex = 11,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "12",
                title = "Nature's Peace",
                description = "Serene natural landscape",
                imageUrl = "file:///android_asset/pictures/image_007.jpg",
                category = PictureCategory.NATURE,
                difficultyLevel = 1,
                tags = listOf("tranquility", "peace", "environment"),
                isUnlocked = true,
                orderIndex = 12,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "13",
                title = "Growing Together",
                description = "Relationships developing over time",
                imageUrl = "file:///android_asset/pictures/image_008.jpg",
                category = PictureCategory.RELATIONSHIPS,
                difficultyLevel = 3,
                tags = listOf("growth", "partnership", "development"),
                isUnlocked = true,
                orderIndex = 13,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "14",
                title = "Ambitious Goals",
                description = "Reaching for higher achievements",
                imageUrl = "file:///android_asset/pictures/image_009.jpg",
                category = PictureCategory.AMBITION,
                difficultyLevel = 3,
                tags = listOf("goals", "achievement", "aspiration"),
                isUnlocked = true,
                orderIndex = 14,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "15",
                title = "Family Bonds",
                description = "Generational connections",
                imageUrl = "file:///android_asset/pictures/image_011.jpg",
                category = PictureCategory.FAMILY,
                difficultyLevel = 2,
                tags = listOf("generations", "heritage", "bonds"),
                isUnlocked = true,
                orderIndex = 15,
                createdAt = currentTime
            ),
            
            // Premium content (locked)
            PictureEntity(
                id = "16",
                title = "Deep Reflection",
                description = "Complex emotional landscape",
                imageUrl = "file:///android_asset/pictures/image_012.jpg",
                category = PictureCategory.EMOTIONS,
                difficultyLevel = 5,
                tags = listOf("complexity", "depth", "psychology"),
                isUnlocked = false,
                orderIndex = 16,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "17",
                title = "Abstract Thought",
                description = "Symbolic representation of ideas",
                imageUrl = "file:///android_asset/pictures/image_013.jpg",
                category = PictureCategory.ABSTRACT,
                difficultyLevel = 5,
                tags = listOf("symbolism", "interpretation", "meaning"),
                isUnlocked = false,
                orderIndex = 17,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "18",
                title = "Challenging Conflict",
                description = "Complex interpersonal dynamics",
                imageUrl = "file:///android_asset/pictures/image_014.jpg",
                category = PictureCategory.CONFLICT,
                difficultyLevel = 5,
                tags = listOf("complexity", "challenge", "dynamics"),
                isUnlocked = false,
                orderIndex = 18,
                createdAt = currentTime
            ),
            
            // More variety
            PictureEntity(
                id = "19",
                title = "Work-Life Balance",
                description = "Professional and personal intersection",
                imageUrl = "file:///android_asset/pictures/image_015.jpg",
                category = PictureCategory.WORK,
                difficultyLevel = 3,
                tags = listOf("balance", "lifestyle", "priorities"),
                isUnlocked = true,
                orderIndex = 19,
                createdAt = currentTime
            ),
            PictureEntity(
                id = "20",
                title = "Natural Wonder",
                description = "Awe-inspiring natural scene",
                imageUrl = "file:///android_asset/pictures/image_016.jpg",
                category = PictureCategory.NATURE,
                difficultyLevel = 2,
                tags = listOf("wonder", "beauty", "inspiration"),
                isUnlocked = true,
                orderIndex = 20,
                createdAt = currentTime
            )
        )
        
        pictureDao.insertPictures(samplePictures)
        
        // Log for debug
        android.util.Log.d("SampleDataSeeder", "Seeded ${samplePictures.size} pictures")
    }
}