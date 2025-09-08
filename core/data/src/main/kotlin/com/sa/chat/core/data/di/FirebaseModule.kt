package com.sa.chat.core.data.di

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.database
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.sa.chat.core.data.firebase.RemoteConfigManager
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseDatabase(): FirebaseDatabase {
        return Firebase.database
    }


    @Provides
    @Singleton
    fun provideRemoteConfigManager(@ApplicationContext context: Context): RemoteConfigManager {
        return RemoteConfigManager(context)
    }
}
