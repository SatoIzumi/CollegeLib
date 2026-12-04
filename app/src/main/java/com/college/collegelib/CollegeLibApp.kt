package com.college.collegelib

import android.app.Application
import com.college.collegelib.di.ServiceLocator

class CollegeLibApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}