package app.lichvannien.domain.alarm

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString

interface AlarmDataSource {
    val alarms: Flow<List<AlarmModel>>
    suspend fun getAll(): List<AlarmModel>
    suspend fun upsert(alarm: AlarmModel): List<AlarmModel>
    suspend fun toggleEnabled(alarmId: String): List<AlarmModel>
    suspend fun delete(alarmId: String): List<AlarmModel>
    suspend fun toggleMung1RamPreset(): List<AlarmModel>
}

class AlarmRepository(
    private val dataStore: DataStore<Preferences>,
) : AlarmDataSource {

    override val alarms: Flow<List<AlarmModel>> = dataStore.data.map { prefs ->
        decode(prefs[KEY_ALARMS_JSON])
    }

    override suspend fun getAll(): List<AlarmModel> = alarms.first()

    override suspend fun upsert(alarm: AlarmModel): List<AlarmModel> {
        var result: List<AlarmModel> = emptyList()
        dataStore.edit { prefs ->
            val current = decode(prefs[KEY_ALARMS_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.id == alarm.id }
            if (idx >= 0) {
                current[idx] = alarm
            } else {
                current += alarm
            }
            result = current.sortedWith(compareBy<AlarmModel> { it.hour }.thenBy { it.minute })
            prefs[KEY_ALARMS_JSON] = encode(result)
        }
        return result
    }

    override suspend fun toggleEnabled(alarmId: String): List<AlarmModel> {
        var result: List<AlarmModel> = emptyList()
        dataStore.edit { prefs ->
            val updated = decode(prefs[KEY_ALARMS_JSON]).map { item ->
                if (item.id == alarmId) item.copy(isEnabled = !item.isEnabled) else item
            }
            result = updated
            prefs[KEY_ALARMS_JSON] = encode(result)
        }
        return result
    }

    override suspend fun delete(alarmId: String): List<AlarmModel> {
        var result: List<AlarmModel> = emptyList()
        dataStore.edit { prefs ->
            result = decode(prefs[KEY_ALARMS_JSON]).filterNot { it.id == alarmId }
            prefs[KEY_ALARMS_JSON] = encode(result)
        }
        return result
    }

    override suspend fun toggleMung1RamPreset(): List<AlarmModel> {
        var result: List<AlarmModel> = emptyList()
        dataStore.edit { prefs ->
            val current = decode(prefs[KEY_ALARMS_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.id == AlarmModel.MUNG1_RAM_PRESET_ID }
            if (idx >= 0) {
                current[idx] = current[idx].copy(isEnabled = !current[idx].isEnabled)
            } else {
                current += AlarmModel.mung1RamPreset()
            }
            result = current.sortedWith(compareBy<AlarmModel> { it.hour }.thenBy { it.minute })
            prefs[KEY_ALARMS_JSON] = encode(result)
        }
        return result
    }

    private fun decode(raw: String?): List<AlarmModel> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            StaticContentRepository.DefaultJson.decodeFromString<List<AlarmModel>>(raw)
        }.getOrDefault(emptyList())
    }

    private fun encode(list: List<AlarmModel>): String =
        StaticContentRepository.DefaultJson.encodeToString(list)

    companion object {
        private val KEY_ALARMS_JSON = stringPreferencesKey("alarms_json_v1")
    }
}
