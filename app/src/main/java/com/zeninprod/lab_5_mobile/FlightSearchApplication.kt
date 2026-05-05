package com.zeninprod.lab_5_mobile

import android.app.Application
import com.zeninprod.lab_5_mobile.data.AppContainer

class FlightSearchApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
