package com.mediremind.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore

internal val Context.dataStore by preferencesDataStore("session")
internal val ACCESS = stringPreferencesKey("access")
internal val REFRESH = stringPreferencesKey("refresh")
internal val NAMA = stringPreferencesKey("nama")
internal val ROLE = stringPreferencesKey("role")
