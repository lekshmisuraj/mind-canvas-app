package com.pictureperception.app.domain.model

data class User(
    val id: String,
    val email: String?,
    val name: String?,
    val subscriptionTier: SubscriptionTier,
    val evaluationCount: Int,
    val createdAt: Long,
    val lastActiveAt: Long
)

enum class SubscriptionTier {
    FREE,
    PREMIUM,
    PROFESSIONAL
}