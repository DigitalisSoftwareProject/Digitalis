package com.example.myapplication

import android.app.Application
import com.example.myapplication.di.AppContainer
import com.example.myapplication.di.DefaultAppContainer
import com.example.myapplication.network.NetworkModule

class DigitalisApplication: Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        //create the NetworkModule first
        NetworkModule.initialize(this)
        //then the Container
        container = DefaultAppContainer(this)
    }

}