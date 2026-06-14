package com.mnksh.hermesgo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mnksh.hermesgo.data.local.entity.ConnectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConnectionDao {

    @Query("SELECT * FROM connections ORDER BY lastUsedAt DESC")
    fun observeAll(): Flow<List<ConnectionEntity>>

    @Query("SELECT * FROM connections WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<ConnectionEntity?>

    @Query("SELECT * FROM connections WHERE isActive = 1 LIMIT 1")
    suspend fun getActive(): ConnectionEntity?

    @Query("SELECT * FROM connections WHERE id = :id")
    suspend fun getById(id: Long): ConnectionEntity?

    @Upsert
    suspend fun upsert(connection: ConnectionEntity): Long

    @Query("UPDATE connections SET isActive = 0")
    suspend fun deactivateAll()

    @Query("UPDATE connections SET isActive = 1 WHERE id = :id")
    suspend fun activate(id: Long)

    @Query("DELETE FROM connections WHERE id = :id")
    suspend fun delete(id: Long)
}
