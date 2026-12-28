package ru.mtuci.drivenext

import android.app.Application
import ru.mtuci.drivenext.di.AppContainer

class App : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
