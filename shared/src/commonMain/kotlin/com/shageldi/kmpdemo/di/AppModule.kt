package com.shageldi.kmpdemo.di

import com.shageldi.kmpdemo.httpClient
import org.koin.dsl.module

val appModule = module {
    single { httpClient() }

}