package com.tinytalk.world.feature.kids.di

import com.tinytalk.world.feature.kids.data.AssetKidsContentRepository
import com.tinytalk.world.feature.kids.data.KidsContentRepository
import com.tinytalk.world.feature.kids.data.KidsSettingsRepository
import com.tinytalk.world.feature.kids.data.SharedPrefsKidsSettingsRepository
import com.tinytalk.world.feature.kids.policy.KidsIslamicPolicy
import com.tinytalk.world.feature.kids.stt.AndroidSpeechRecognizerSTT
import com.tinytalk.world.feature.kids.stt.SpeechToText
import com.tinytalk.world.feature.kids.tts.AndroidTtsEngine
import com.tinytalk.world.feature.kids.tts.TextToSpeechEngine
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class KidsModule {
    @Binds
    abstract fun bindSpeechToText(impl: AndroidSpeechRecognizerSTT): SpeechToText

    @Binds
    abstract fun bindTextToSpeechEngine(impl: AndroidTtsEngine): TextToSpeechEngine

    @Binds
    abstract fun bindKidsContentRepository(impl: AssetKidsContentRepository): KidsContentRepository

    @Binds
    abstract fun bindKidsSettingsRepository(impl: SharedPrefsKidsSettingsRepository): KidsSettingsRepository

    companion object {
        @Provides
        @Singleton
        fun provideKidsPolicy(): KidsIslamicPolicy = KidsIslamicPolicy()
    }
}
