package com.emerispretoria.backtou.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.emerispretoria.backtou.data.local.entity.CampusEntity
import com.emerispretoria.backtou.data.local.entity.CategoryEntity
import com.emerispretoria.backtou.data.local.entity.LocationEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the small, mostly-static lookup tables (campuses, locations,
 * categories) shared by Profile (campus picker) and the report/search
 * screens other members build.
 */
@Dao
interface ReferenceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampuses(campuses: List<CampusEntity>)

    @Query("SELECT * FROM campuses ORDER BY name ASC")
    fun observeCampuses(): Flow<List<CampusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocations(locations: List<LocationEntity>)

    @Query("SELECT * FROM locations WHERE campusId = :campusId ORDER BY building ASC")
    fun observeLocationsForCampus(campusId: Int): Flow<List<LocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>
}