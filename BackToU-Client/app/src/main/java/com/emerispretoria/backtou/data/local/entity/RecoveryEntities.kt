package com.emerispretoria.backtou.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache tables for the matching/claim workflow (`Matches`, `Claims`
 * in the Part 1 data model). Owned here as part of the shared database
 * setup; the recovery-flow screens themselves belong to Member 3.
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