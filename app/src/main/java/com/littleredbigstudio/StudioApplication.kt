package com.littleredbigstudio

import android.app.Application
import com.littleredbigstudio.data.StudioRepository
import com.littleredbigstudio.data.SupabaseRepository

class StudioApplication : Application() {
    lateinit var studioRepository: StudioRepository
        private set

    lateinit var supabaseRepository: SupabaseRepository
        private set

    override fun onCreate() {
        super.onCreate()
        studioRepository = StudioRepository(applicationContext)
        supabaseRepository = SupabaseRepository()
    }
}
