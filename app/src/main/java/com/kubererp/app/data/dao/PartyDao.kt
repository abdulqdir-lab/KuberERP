package com.kubererp.app.data.dao

import androidx.room.*
import com.kubererp.app.data.model.Party
import kotlinx.coroutines.flow.Flow

@Dao
interface PartyDao {
    @Query("SELECT * FROM parties ORDER BY name ASC")
    fun getAllParties(): Flow<List<Party>>

    @Query("SELECT * FROM parties WHERE id = :id")
    suspend fun getPartyById(id: String): Party?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParty(party: Party)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParties(parties: List<Party>)

    @Delete
    suspend fun deleteParty(party: Party)

    @Query("DELETE FROM parties")
    suspend fun deleteAll()
}
