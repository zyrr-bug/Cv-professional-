package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cv_profiles")
data class CvProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val cvTitle: String,
    val templateId: String,
    val accentColorHex: String,
    val fullName: String,
    val jobTitle: String,
    val email: String,
    val phone: String,
    val location: String,
    val website: String,
    val summary: String,
    val photoPath: String?,
    val experiencesJson: String,
    val educationJson: String,
    val skillsJson: String,
    val languagesJson: String,
    val certificationsJson: String,
    val projectsJson: String,
    val updatedAt: Long
)

@Entity(tableName = "custom_templates")
data class CustomTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val description: String,
    val layoutStyle: String,
    val fontPreset: String,
    val defaultAccentHex: String,
    val headerImagePath: String?,
    val showPhotoSlot: Boolean,
    val createdAt: Long
)

@Dao
interface CvDao {
    @Query("SELECT * FROM cv_profiles ORDER BY updatedAt DESC")
    fun observeAllCvs(): Flow<List<CvProfileEntity>>

    @Query("SELECT * FROM cv_profiles WHERE id = :id LIMIT 1")
    suspend fun getCvById(id: Long): CvProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCv(entity: CvProfileEntity): Long

    @Query("DELETE FROM cv_profiles WHERE id = :id")
    suspend fun deleteCvById(id: Long)
}

@Dao
interface CustomTemplateDao {
    @Query("SELECT * FROM custom_templates ORDER BY createdAt DESC")
    fun observeAllTemplates(): Flow<List<CustomTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplate(entity: CustomTemplateEntity)

    @Query("DELETE FROM custom_templates WHERE id = :id")
    suspend fun deleteTemplateById(id: String)
}
