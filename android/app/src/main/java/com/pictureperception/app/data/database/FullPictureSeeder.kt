package com.pictureperception.app.data.database

import com.pictureperception.app.data.database.dao.PictureDao
import com.pictureperception.app.data.database.entity.PictureEntity
import com.pictureperception.app.domain.model.PictureCategory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Full picture seeder that loads all 100 images with proper categorization
 * for psychological assessment
 */
@Singleton
class FullPictureSeeder @Inject constructor(
    private val pictureDao: PictureDao
) {
    
    suspend fun seedAllPictures() {
        // Clear any existing pictures first
        val existingPictures = pictureDao.getAllPicturesSync()
        if (existingPictures.isNotEmpty()) {
            pictureDao.deleteAllPictures()
            android.util.Log.d("FullPictureSeeder", "Cleared ${existingPictures.size} existing pictures")
        }
        
        val currentTime = System.currentTimeMillis()
        val allPictures = mutableListOf<PictureEntity>()
        
        // Category distribution for 100 images
        // RELATIONSHIPS: 15 images
        // CONFLICT: 12 images  
        // AMBITION: 12 images
        // FAMILY: 15 images
        // WORK: 12 images
        // EMOTIONS: 15 images
        // ABSTRACT: 10 images
        // NATURE: 9 images
        
        // RELATIONSHIPS (15 images)
        allPictures.addAll(listOf(
            createPicture("1", "Two Travelers", "Two people with traditional hats looking at a bridge", "image_001.jpg", PictureCategory.RELATIONSHIPS, 2, listOf("companionship", "journey", "perspective"), currentTime),
            createPicture("8", "Growing Together", "Relationships developing over time", "image_008.jpg", PictureCategory.RELATIONSHIPS, 3, listOf("growth", "partnership", "development"), currentTime),
            createPicture("17", "Silent Understanding", "Unspoken communication between two people", "image_017.jpg", PictureCategory.RELATIONSHIPS, 4, listOf("understanding", "connection", "empathy"), currentTime),
            createPicture("23", "Shared Moment", "Two people sharing an experience", "image_023.jpg", PictureCategory.RELATIONSHIPS, 2, listOf("sharing", "bond", "moment"), currentTime),
            createPicture("29", "Trust Building", "Building trust in relationships", "image_029.jpg", PictureCategory.RELATIONSHIPS, 3, listOf("trust", "reliability", "support"), currentTime),
            createPicture("35", "Distance and Connection", "Maintaining connections despite distance", "image_035.jpg", PictureCategory.RELATIONSHIPS, 4, listOf("distance", "connection", "longing"), currentTime),
            createPicture("41", "New Friendship", "Beginning of a new friendship", "image_041.jpg", PictureCategory.RELATIONSHIPS, 2, listOf("friendship", "new", "beginning"), currentTime),
            createPicture("47", "Deep Conversation", "Meaningful dialogue between people", "image_047.jpg", PictureCategory.RELATIONSHIPS, 3, listOf("conversation", "depth", "understanding"), currentTime),
            createPicture("53", "Supporting Each Other", "Mutual support in relationships", "image_053.jpg", PictureCategory.RELATIONSHIPS, 2, listOf("support", "mutual", "care"), currentTime),
            createPicture("59", "Reunited", "Coming together after time apart", "image_059.jpg", PictureCategory.RELATIONSHIPS, 3, listOf("reunion", "joy", "connection"), currentTime),
            createPicture("65", "Parallel Lives", "Lives running parallel", "image_065.jpg", PictureCategory.RELATIONSHIPS, 4, listOf("parallel", "separate", "together"), currentTime),
            createPicture("71", "Shared Dreams", "Dreaming together", "image_071.jpg", PictureCategory.RELATIONSHIPS, 3, listOf("dreams", "shared", "future"), currentTime),
            createPicture("77", "Understanding Differences", "Appreciating differences", "image_077.jpg", PictureCategory.RELATIONSHIPS, 4, listOf("differences", "acceptance", "diversity"), currentTime),
            createPicture("83", "Life Partners", "Long-term partnership", "image_083.jpg", PictureCategory.RELATIONSHIPS, 2, listOf("partnership", "commitment", "longevity"), currentTime),
            createPicture("89", "New Connections", "Making new connections", "image_089.jpg", PictureCategory.RELATIONSHIPS, 2, listOf("new", "connections", "possibilities"), currentTime)
        ))
        
        // CONFLICT (12 images)
        allPictures.addAll(listOf(
            createPicture("6", "Tension Scene", "Tension and resolution in progress", "image_006.jpg", PictureCategory.CONFLICT, 4, listOf("tension", "resolution", "challenge"), currentTime),
            createPicture("14", "Challenging Conflict", "Complex interpersonal dynamics", "image_014.jpg", PictureCategory.CONFLICT, 5, listOf("complexity", "challenge", "dynamics"), currentTime, false),
            createPicture("24", "Opposing Views", "Different perspectives clashing", "image_024.jpg", PictureCategory.CONFLICT, 4, listOf("opposition", "disagreement", "perspective"), currentTime),
            createPicture("32", "Inner Struggle", "Internal conflict representation", "image_032.jpg", PictureCategory.CONFLICT, 5, listOf("internal", "struggle", "turmoil"), currentTime),
            createPicture("40", "Breaking Point", "Reaching a critical moment", "image_040.jpg", PictureCategory.CONFLICT, 5, listOf("crisis", "breaking", "tension"), currentTime, false),
            createPicture("48", "Confrontation", "Direct confrontation", "image_048.jpg", PictureCategory.CONFLICT, 4, listOf("confrontation", "direct", "challenge"), currentTime),
            createPicture("56", "Misunderstanding", "Communication breakdown", "image_056.jpg", PictureCategory.CONFLICT, 3, listOf("misunderstanding", "confusion", "communication"), currentTime),
            createPicture("64", "Power Struggle", "Struggle for control", "image_064.jpg", PictureCategory.CONFLICT, 5, listOf("power", "control", "struggle"), currentTime, false),
            createPicture("72", "Resolution Path", "Finding resolution", "image_072.jpg", PictureCategory.CONFLICT, 3, listOf("resolution", "path", "solution"), currentTime),
            createPicture("80", "Emotional Conflict", "Conflicting emotions", "image_080.jpg", PictureCategory.CONFLICT, 4, listOf("emotions", "conflict", "turmoil"), currentTime),
            createPicture("88", "Standoff", "Neither giving ground", "image_088.jpg", PictureCategory.CONFLICT, 4, listOf("standoff", "stubborn", "impasse"), currentTime),
            createPicture("96", "After the Storm", "Post-conflict reflection", "image_096.jpg", PictureCategory.CONFLICT, 3, listOf("aftermath", "reflection", "peace"), currentTime)
        ))
        
        // AMBITION (12 images)
        allPictures.addAll(listOf(
            createPicture("2", "Boat Journey", "People on a boat in calm waters", "image_002.jpg", PictureCategory.AMBITION, 3, listOf("adventure", "teamwork", "exploration"), currentTime),
            createPicture("9", "Ambitious Goals", "Reaching for higher achievements", "image_009.jpg", PictureCategory.AMBITION, 3, listOf("goals", "achievement", "aspiration"), currentTime),
            createPicture("18", "Climbing Higher", "Ascending to new heights", "image_018.jpg", PictureCategory.AMBITION, 4, listOf("climbing", "progress", "elevation"), currentTime),
            createPicture("26", "Vision Quest", "Pursuing a vision", "image_026.jpg", PictureCategory.AMBITION, 4, listOf("vision", "quest", "purpose"), currentTime),
            createPicture("34", "Breaking Barriers", "Overcoming obstacles", "image_034.jpg", PictureCategory.AMBITION, 5, listOf("barriers", "breakthrough", "overcome"), currentTime, false),
            createPicture("42", "Focused Intent", "Intense focus on goals", "image_042.jpg", PictureCategory.AMBITION, 3, listOf("focus", "intent", "determination"), currentTime),
            createPicture("50", "New Horizons", "Exploring new possibilities", "image_050.jpg", PictureCategory.AMBITION, 3, listOf("horizons", "possibilities", "exploration"), currentTime),
            createPicture("58", "Persistence", "Continuing despite challenges", "image_058.jpg", PictureCategory.AMBITION, 4, listOf("persistence", "endurance", "determination"), currentTime),
            createPicture("66", "Achievement", "Moment of achievement", "image_066.jpg", PictureCategory.AMBITION, 2, listOf("achievement", "success", "accomplishment"), currentTime),
            createPicture("74", "Building Dreams", "Constructing future aspirations", "image_074.jpg", PictureCategory.AMBITION, 3, listOf("dreams", "building", "future"), currentTime),
            createPicture("82", "Risk Taking", "Taking calculated risks", "image_082.jpg", PictureCategory.AMBITION, 4, listOf("risk", "courage", "calculated"), currentTime),
            createPicture("90", "Reaching Peak", "At the pinnacle of effort", "image_090.jpg", PictureCategory.AMBITION, 5, listOf("peak", "pinnacle", "summit"), currentTime, false)
        ))
        
        // FAMILY (15 images)
        allPictures.addAll(listOf(
            createPicture("3", "Family Time", "Intimate family moment", "image_003.jpg", PictureCategory.FAMILY, 2, listOf("togetherness", "warmth", "caring"), currentTime),
            createPicture("11", "Family Bonds", "Generational connections", "image_011.jpg", PictureCategory.FAMILY, 2, listOf("generations", "heritage", "bonds"), currentTime),
            createPicture("19", "Parent and Child", "Parent-child relationship", "image_019.jpg", PictureCategory.FAMILY, 2, listOf("parenting", "nurture", "guidance"), currentTime),
            createPicture("27", "Family Gathering", "Extended family together", "image_027.jpg", PictureCategory.FAMILY, 1, listOf("gathering", "reunion", "celebration"), currentTime),
            createPicture("33", "Sibling Bond", "Brothers and sisters connection", "image_033.jpg", PictureCategory.FAMILY, 2, listOf("siblings", "bond", "childhood"), currentTime),
            createPicture("39", "Family Heritage", "Passing down traditions", "image_039.jpg", PictureCategory.FAMILY, 3, listOf("heritage", "tradition", "legacy"), currentTime),
            createPicture("45", "New Addition", "Welcoming new family member", "image_045.jpg", PictureCategory.FAMILY, 2, listOf("new", "welcome", "growth"), currentTime),
            createPicture("51", "Family Support", "Supporting each other", "image_051.jpg", PictureCategory.FAMILY, 2, listOf("support", "care", "presence"), currentTime),
            createPicture("57", "Childhood Memories", "Remembering childhood", "image_057.jpg", PictureCategory.FAMILY, 3, listOf("memories", "childhood", "nostalgia"), currentTime),
            createPicture("63", "Family Challenges", "Facing difficulties together", "image_063.jpg", PictureCategory.FAMILY, 4, listOf("challenges", "unity", "strength"), currentTime),
            createPicture("69", "Grandparents", "Wisdom of elders", "image_069.jpg", PictureCategory.FAMILY, 2, listOf("elders", "wisdom", "experience"), currentTime),
            createPicture("75", "Family Traditions", "Maintaining traditions", "image_075.jpg", PictureCategory.FAMILY, 2, listOf("traditions", "customs", "continuity"), currentTime),
            createPicture("81", "Home Life", "Daily family life", "image_081.jpg", PictureCategory.FAMILY, 1, listOf("home", "daily", "routine"), currentTime),
            createPicture("87", "Family Journey", "Growing together", "image_087.jpg", PictureCategory.FAMILY, 3, listOf("journey", "growth", "evolution"), currentTime),
            createPicture("93", "Protective Love", "Protective family bonds", "image_093.jpg", PictureCategory.FAMILY, 2, listOf("protection", "love", "safety"), currentTime)
        ))
        
        // WORK (12 images)
        allPictures.addAll(listOf(
            createPicture("4", "Office Collaboration", "Team working together at a table", "image_004.jpg", PictureCategory.WORK, 2, listOf("collaboration", "productivity", "teamwork"), currentTime),
            createPicture("15", "Work-Life Balance", "Professional and personal intersection", "image_015.jpg", PictureCategory.WORK, 3, listOf("balance", "lifestyle", "priorities"), currentTime),
            createPicture("25", "Meeting Dynamics", "Team meeting in progress", "image_025.jpg", PictureCategory.WORK, 2, listOf("meeting", "discussion", "planning"), currentTime),
            createPicture("31", "Career Crossroads", "Career decision point", "image_031.jpg", PictureCategory.WORK, 4, listOf("career", "decision", "crossroads"), currentTime),
            createPicture("37", "Professional Growth", "Developing professionally", "image_037.jpg", PictureCategory.WORK, 3, listOf("growth", "development", "skills"), currentTime),
            createPicture("43", "Workplace Stress", "Dealing with work pressure", "image_043.jpg", PictureCategory.WORK, 4, listOf("stress", "pressure", "deadline"), currentTime),
            createPicture("49", "Team Success", "Celebrating achievements", "image_049.jpg", PictureCategory.WORK, 2, listOf("success", "celebration", "achievement"), currentTime),
            createPicture("55", "Innovation", "Creating new solutions", "image_055.jpg", PictureCategory.WORK, 3, listOf("innovation", "creativity", "solutions"), currentTime),
            createPicture("61", "Leadership", "Leading the team", "image_061.jpg", PictureCategory.WORK, 3, listOf("leadership", "guidance", "direction"), currentTime),
            createPicture("67", "Work Challenges", "Overcoming work obstacles", "image_067.jpg", PictureCategory.WORK, 4, listOf("challenges", "obstacles", "problem-solving"), currentTime),
            createPicture("73", "Collaboration", "Working together effectively", "image_073.jpg", PictureCategory.WORK, 2, listOf("collaboration", "teamwork", "synergy"), currentTime),
            createPicture("79", "Career Achievement", "Reaching career milestones", "image_079.jpg", PictureCategory.WORK, 3, listOf("achievement", "milestone", "career"), currentTime)
        ))
        
        // EMOTIONS (15 images)
        allPictures.addAll(listOf(
            createPicture("5", "Loyal Companion", "A dog looking back on the beach", "image_005.jpg", PictureCategory.EMOTIONS, 2, listOf("loyalty", "companionship", "contemplation"), currentTime),
            createPicture("10", "Emotional Moment", "A moment of deep feeling", "image_010.jpg", PictureCategory.EMOTIONS, 4, listOf("feelings", "introspection", "vulnerability"), currentTime),
            createPicture("16", "Deep Reflection", "Complex emotional landscape", "image_016.jpg", PictureCategory.EMOTIONS, 5, listOf("complexity", "depth", "psychology"), currentTime, false),
            createPicture("22", "Joy Unleashed", "Expression of pure joy", "image_022.jpg", PictureCategory.EMOTIONS, 1, listOf("joy", "happiness", "freedom"), currentTime),
            createPicture("28", "Melancholy", "Thoughtful sadness", "image_028.jpg", PictureCategory.EMOTIONS, 3, listOf("sadness", "contemplation", "melancholy"), currentTime),
            createPicture("36", "Inner Peace", "Finding tranquility within", "image_036.jpg", PictureCategory.EMOTIONS, 2, listOf("peace", "tranquility", "calm"), currentTime),
            createPicture("44", "Anxiety", "Feeling of unease", "image_044.jpg", PictureCategory.EMOTIONS, 4, listOf("anxiety", "worry", "unease"), currentTime),
            createPicture("52", "Hope Rising", "Emergence of hope", "image_052.jpg", PictureCategory.EMOTIONS, 2, listOf("hope", "optimism", "future"), currentTime),
            createPicture("60", "Grief Process", "Working through loss", "image_060.jpg", PictureCategory.EMOTIONS, 5, listOf("grief", "loss", "healing"), currentTime, false),
            createPicture("68", "Contentment", "Feeling of satisfaction", "image_068.jpg", PictureCategory.EMOTIONS, 2, listOf("contentment", "satisfaction", "peace"), currentTime),
            createPicture("76", "Fear Response", "Confronting fears", "image_076.jpg", PictureCategory.EMOTIONS, 4, listOf("fear", "courage", "confrontation"), currentTime),
            createPicture("84", "Love Expression", "Showing affection", "image_084.jpg", PictureCategory.EMOTIONS, 2, listOf("love", "affection", "expression"), currentTime),
            createPicture("91", "Emotional Release", "Letting emotions flow", "image_091.jpg", PictureCategory.EMOTIONS, 3, listOf("release", "catharsis", "expression"), currentTime),
            createPicture("97", "Empathy", "Understanding others' feelings", "image_097.jpg", PictureCategory.EMOTIONS, 3, listOf("empathy", "understanding", "connection"), currentTime),
            createPicture("99", "Emotional Balance", "Finding equilibrium", "image_099.jpg", PictureCategory.EMOTIONS, 3, listOf("balance", "equilibrium", "stability"), currentTime)
        ))
        
        // ABSTRACT (10 images)
        allPictures.addAll(listOf(
            createPicture("12", "Open Book", "An old book with pages turning", "image_012.jpg", PictureCategory.ABSTRACT, 4, listOf("knowledge", "wisdom", "stories"), currentTime),
            createPicture("13", "Abstract Thought", "Symbolic representation of ideas", "image_013.jpg", PictureCategory.ABSTRACT, 5, listOf("symbolism", "interpretation", "meaning"), currentTime, false),
            createPicture("30", "Patterns", "Repeating patterns and forms", "image_030.jpg", PictureCategory.ABSTRACT, 4, listOf("patterns", "repetition", "structure"), currentTime),
            createPicture("38", "Conceptual Space", "Abstract spatial concepts", "image_038.jpg", PictureCategory.ABSTRACT, 5, listOf("space", "concept", "dimension"), currentTime, false),
            createPicture("46", "Time Flow", "Representation of time passing", "image_046.jpg", PictureCategory.ABSTRACT, 4, listOf("time", "flow", "continuity"), currentTime),
            createPicture("54", "Mind Map", "Connections of thought", "image_054.jpg", PictureCategory.ABSTRACT, 4, listOf("mind", "connections", "thoughts"), currentTime),
            createPicture("62", "Energy Flow", "Movement of energy", "image_062.jpg", PictureCategory.ABSTRACT, 3, listOf("energy", "flow", "movement"), currentTime),
            createPicture("70", "Abstract Reality", "Reality interpreted abstractly", "image_070.jpg", PictureCategory.ABSTRACT, 5, listOf("reality", "interpretation", "abstract"), currentTime, false),
            createPicture("78", "Symbolic Meaning", "Symbols and their meanings", "image_078.jpg", PictureCategory.ABSTRACT, 4, listOf("symbols", "meaning", "interpretation"), currentTime),
            createPicture("86", "Abstract Links", "Interconnected concepts", "image_086.jpg", PictureCategory.ABSTRACT, 5, listOf("connection", "unity", "concepts"), currentTime, false)
        ))
        
        // NATURE (9 images)
        allPictures.addAll(listOf(
            createPicture("7", "Morning Journey", "Early morning scene with possibilities", "image_007.jpg", PictureCategory.NATURE, 3, listOf("dawn", "beginnings", "hope"), currentTime),
            createPicture("20", "Natural Wonder", "Awe-inspiring natural scene", "image_020.jpg", PictureCategory.NATURE, 2, listOf("wonder", "beauty", "inspiration"), currentTime),
            createPicture("21", "Nature's Peace", "Serene natural landscape", "image_021.jpg", PictureCategory.NATURE, 1, listOf("tranquility", "peace", "environment"), currentTime),
            createPicture("85", "Seasonal Change", "Nature's transitions", "image_085.jpg", PictureCategory.NATURE, 3, listOf("seasons", "change", "cycle"), currentTime),
            createPicture("92", "Life Force", "Nature's vitality", "image_092.jpg", PictureCategory.NATURE, 2, listOf("life", "vitality", "growth"), currentTime),
            createPicture("94", "Natural Balance", "Ecosystem harmony", "image_094.jpg", PictureCategory.NATURE, 3, listOf("balance", "harmony", "ecosystem"), currentTime),
            createPicture("95", "Wild Beauty", "Untamed natural beauty", "image_095.jpg", PictureCategory.NATURE, 2, listOf("wild", "beauty", "untamed"), currentTime),
            createPicture("98", "Nature's Wisdom", "Lessons from nature", "image_098.jpg", PictureCategory.NATURE, 4, listOf("wisdom", "lessons", "nature"), currentTime),
            createPicture("100", "Natural Cycle", "Circle of life", "image_100.jpg", PictureCategory.NATURE, 3, listOf("cycle", "life", "continuity"), currentTime)
        ))
        
        // Insert all pictures
        pictureDao.insertPictures(allPictures)
        android.util.Log.d("FullPictureSeeder", "Seeded ${allPictures.size} pictures across all categories")
    }
    
    private fun createPicture(
        id: String,
        title: String,
        description: String,
        imageFile: String,
        category: PictureCategory,
        difficulty: Int,
        tags: List<String>,
        createdAt: Long,
        isUnlocked: Boolean = true
    ): PictureEntity {
        return PictureEntity(
            id = id,
            title = title,
            description = description,
            imageUrl = "file:///android_asset/pictures/$imageFile",
            category = category,
            difficultyLevel = difficulty,
            tags = tags,
            isUnlocked = isUnlocked,
            orderIndex = id.toInt(),
            createdAt = createdAt
        )
    }
}