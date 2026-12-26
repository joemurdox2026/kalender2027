package com.joemurdox2026.kalender2027

import android.app.Application
import com.joemurdox2026.kalender2027.data.local.KalenderDatabase
import com.joemurdox2026.kalender2027.data.local.PreferencesManager
import com.joemurdox2026.kalender2027.data.remote.NetworkModule
import com.joemurdox2026.kalender2027.data.repository.CurrencyRepository
import com.joemurdox2026.kalender2027.data.repository.HolidayRepository
import com.joemurdox2026.kalender2027.data.repository.JakartaEventRepository
import com.joemurdox2026.kalender2027.data.repository.NoteRepository
import com.joemurdox2026.kalender2027.data.repository.TechSecurityRepository

class KalenderApplication : Application() {

    lateinit var holidayRepository: HolidayRepository
        private set

    lateinit var noteRepository: NoteRepository
        private set

    lateinit var currencyRepository: CurrencyRepository
        private set

    lateinit var jakartaEventRepository: JakartaEventRepository
        private set

    lateinit var techSecurityRepository: TechSecurityRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = KalenderDatabase.getInstance(this)
        val preferencesManager = PreferencesManager(this)

        holidayRepository = HolidayRepository(
            context = this,
            holidayDao = database.holidayDao(),
            preferencesManager = preferencesManager,
            holidayApi = NetworkModule.holidayApi
        )
        noteRepository = NoteRepository(
            noteDao = database.noteDao()
        )
        currencyRepository = CurrencyRepository(
            api = NetworkModule.exchangeRateApi,
            preferencesManager = preferencesManager
        )
        jakartaEventRepository = JakartaEventRepository(
            okHttpClient = NetworkModule.okHttpClient
        )
        techSecurityRepository = TechSecurityRepository(
            okHttpClient = NetworkModule.okHttpClient
        )
    }
}
