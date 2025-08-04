# Database Debug Information

## Pictures Table Access

### Sample Query Functions (can be added to DAO)

```kotlin
// Get all pictures with details
@Query("SELECT id, title, imageUrl, category, difficultyLevel, isUnlocked FROM pictures ORDER BY orderIndex")
suspend fun getAllPicturesInfo(): List<PictureInfo>

// Count pictures by category
@Query("SELECT category, COUNT(*) as count FROM pictures GROUP BY category")
suspend fun getPictureCountByCategory(): List<CategoryCount>

// Get locked vs unlocked
@Query("SELECT isUnlocked, COUNT(*) as count FROM pictures GROUP BY isUnlocked")
suspend fun getLockStatus(): List<LockCount>
```

## Current Sample Data

| ID | Title | Category | URL | Difficulty | Unlocked |
|----|-------|----------|-----|------------|----------|
| 1 | Thinking Person | ABSTRACT | unsplash.com/photo-1507003211169... | 2 | ✅ |
| 2 | Family Gathering | FAMILY | unsplash.com/photo-1511895426328... | 1 | ✅ |
| 3 | Two People Talking | RELATIONSHIPS | unsplash.com/photo-1573496359142... | 3 | ✅ |
| 4 | Tension Scene | CONFLICT | unsplash.com/photo-1573497019940... | 4 | ✅ |
| 5 | Abstract Shapes | ABSTRACT | unsplash.com/photo-1541701494587... | 5 | ❌ |
| 6 | Workplace Scene | CONFLICT | unsplash.com/photo-1552664730-d3... | 3 | ✅ |
| 7 | Mother and Child | FAMILY | unsplash.com/photo-1544005313-94... | 2 | ✅ |
| 8 | Friends Together | RELATIONSHIPS | unsplash.com/photo-1529156069898... | 2 | ✅ |

## Database File Location

**Debug Build**: 
```
/data/data/com.pictureperception.app.debug/databases/picture_perception_database
```

**Release Build**:
```
/data/data/com.pictureperception.app/databases/picture_perception_database
```

## Adding New Pictures

To add new pictures, update `SampleDataSeeder.kt` or create admin functionality:

```kotlin
val newPicture = PictureEntity(
    id = "9",
    title = "New Picture",
    description = "Description here",
    imageUrl = "https://your-image-url.com",
    category = PictureCategory.ABSTRACT,
    difficultyLevel = 3,
    tags = listOf("tag1", "tag2"),
    isUnlocked = true,
    orderIndex = 9,
    createdAt = System.currentTimeMillis()
)

pictureDao.insertPicture(newPicture)
```