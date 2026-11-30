package uz.arabify

import android.app.Application

/** Ilova ishga tushganda birinchi chaqiriladigan klass. */
class ArabifyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
