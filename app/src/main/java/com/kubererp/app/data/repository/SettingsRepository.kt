package com.kubererp.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.kubererp.app.data.model.FirmSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "firm_settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val KEY_NAME = stringPreferencesKey("firm_name")
        val KEY_GSTIN = stringPreferencesKey("firm_gstin")
        val KEY_ADDRESS = stringPreferencesKey("firm_address")
        val KEY_NEXT_SEQ = intPreferencesKey("next_invoice_seq")
        val KEY_CASH_OPENING = doublePreferencesKey("cash_in_hand_opening")
    }

    val settingsFlow: Flow<FirmSettings> = context.dataStore.data.map { prefs ->
        FirmSettings(
            name = prefs[KEY_NAME] ?: "ERP Project",
            gstin = prefs[KEY_GSTIN] ?: "URP",
            address = prefs[KEY_ADDRESS] ?: "Main Bazaar, Surendranagar, Gujarat",
            nextInvoiceSeq = prefs[KEY_NEXT_SEQ] ?: 101,
            cashInHandOpening = prefs[KEY_CASH_OPENING] ?: 0.0
        )
    }

    suspend fun updateFirmInfo(name: String, gstin: String, address: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NAME] = name
            prefs[KEY_GSTIN] = gstin
            prefs[KEY_ADDRESS] = address
        }
    }

    suspend fun getNextSeqAndIncrement(): Int {
        var seq = 101
        context.dataStore.edit { prefs ->
            seq = prefs[KEY_NEXT_SEQ] ?: 101
            prefs[KEY_NEXT_SEQ] = seq + 1
        }
        return seq
    }

    suspend fun setNextSeq(seq: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NEXT_SEQ] = seq
        }
    }

    suspend fun setCashOpening(value: Double) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CASH_OPENING] = value
        }
    }

    suspend fun restoreSettings(settings: FirmSettings) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NAME] = settings.name
            prefs[KEY_GSTIN] = settings.gstin
            prefs[KEY_ADDRESS] = settings.address
            prefs[KEY_NEXT_SEQ] = settings.nextInvoiceSeq
            prefs[KEY_CASH_OPENING] = settings.cashInHandOpening
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
