package com.shageldi.kmpdemo

import com.shageldi.kmpdemo.di.appModule
import org.koin.core.context.startKoin

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform


fun initKoin(){
    startKoin {
        modules(appModule)
    }
}