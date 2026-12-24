package me.ltthuc.kmp.di

import me.ltthuc.kmp.MainViewModel
import me.ltthuc.kmp.ads.AndroidInterstitialAdController
import me.ltthuc.kmp.core.ui.ads.InterstitialAdController
import me.ltthuc.kmp.core.ui.review.AppReviewPrompter
import me.ltthuc.kmp.review.AndroidAppReviewPrompter
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal actual val appModulePlatform: Module = module {
    viewModelOf(::MainViewModel)
    singleOf(::AndroidInterstitialAdController) { bind<InterstitialAdController>() }
    singleOf(::AndroidAppReviewPrompter) { bind<AppReviewPrompter>() }
}
