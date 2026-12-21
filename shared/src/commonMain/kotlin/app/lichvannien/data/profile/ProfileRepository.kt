package app.lichvannien.data.profile

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.lunar.IsoDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ProfileDataSource {
    val profile: Flow<PersonalProfile>
    suspend fun saveProfile(profile: PersonalProfile)
    suspend fun clearProfile()
}

class ProfileRepository(
    private val dataStore: DataStore<Preferences>,
) : ProfileDataSource {

    override val profile: Flow<PersonalProfile> = dataStore.data.map { prefs ->
        val birthIso = prefs[KEY_BIRTH_ISO]
        val birthDate = birthIso?.let(IsoDate::parseIsoOrNull)
        val rawHour = prefs[KEY_BIRTH_HOUR_CHI]
        val hourChi = rawHour?.takeIf { it in 0..11 }
        PersonalProfile(
            displayName = prefs[KEY_DISPLAY_NAME].orEmpty(),
            birthDate = birthDate,
            birthHourChiIndex = hourChi,
            gender = ProfileGender.fromCode(prefs[KEY_GENDER]),
        )
    }

    override suspend fun saveProfile(profile: PersonalProfile) {
        dataStore.edit { prefs ->
            prefs[KEY_DISPLAY_NAME] = profile.displayName.trim().take(80)
            val date = profile.birthDate
            if (date != null) {
                prefs[KEY_BIRTH_ISO] = date.formatIso()
            } else {
                prefs.remove(KEY_BIRTH_ISO)
            }
            val hour = profile.birthHourChiIndex
            if (hour != null && hour in 0..11) {
                prefs[KEY_BIRTH_HOUR_CHI] = hour
            } else {
                prefs.remove(KEY_BIRTH_HOUR_CHI)
            }
            prefs[KEY_GENDER] = profile.gender.code
        }
    }

    override suspend fun clearProfile() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_DISPLAY_NAME)
            prefs.remove(KEY_BIRTH_ISO)
            prefs.remove(KEY_BIRTH_HOUR_CHI)
            prefs.remove(KEY_GENDER)
        }
    }

    companion object {
        private val KEY_DISPLAY_NAME = stringPreferencesKey("personal_profile_display_name")
        private val KEY_BIRTH_ISO = stringPreferencesKey("personal_profile_birth_iso")
        private val KEY_BIRTH_HOUR_CHI = intPreferencesKey("personal_profile_birth_hour_chi")
        private val KEY_GENDER = stringPreferencesKey("personal_profile_gender")
    }
}
