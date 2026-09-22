package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache tables for the matching/claim workflow
 * Class adopted from Android Developers (s.a.)
 */

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey
    val id: Int,
    val lostItemId: Int,
    val foundItemId: Int,
    val matchScore: Double,
    val status: String, // "PENDING" | "CONFIRMED" | "REJECTED"
    val createdAt: String
)

@Entity(tableName = "claims")
data class ClaimEntity(
    @PrimaryKey
    val id: Int,
    val itemId: Int,
    val claimantId: Int,
    val ownershipDetails: String,
    val status: String, // "PENDING" | "CONFIRMED" | "REJECTED"
    val reviewedBy: Int?,
    val createdAt: String,
    val resolvedAt: String?
)
/** References
 * Android Developers (s.a.) Defining data using Room entities. Available at: https://developer.android.com/training/data-storage/room/defining-data (Accessed: 19 September 2026).
 */