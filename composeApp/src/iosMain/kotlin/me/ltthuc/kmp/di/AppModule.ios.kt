package me.ltthuc.kmp.di

import me.ltthuc.kmp.core.ui.ads.InterstitialAdController
import me.ltthuc.kmp.core.ui.ads.NoOpInterstitialAdController
import me.ltthuc.kmp.core.ui.review.AppReviewPrompter
import me.ltthuc.kmp.core.ui.review.NoOpAppReviewPrompter
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val appModulePlatform: Module = module {
    // No ads on iOS yet.
    single<InterstitialAdController> { NoOpInterstitialAdController }
    single<AppReviewPrompter> { NoOpAppReviewPrompter }
}
