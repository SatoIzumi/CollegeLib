package com.college.collegelib

import android.app.Application
import com.college.collegelib.di.ServiceLocator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CollegeLibApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        CoroutineScope(Dispatchers.IO).launch {
            ServiceLocator.translator.downloadModelIfNeeded()
        }
    }
}