package com.tripmanager.di

import com.google.firebase.firestore.FirebaseFirestore
import com.tripmanager.data.remote.FirebaseTripRepository
import com.tripmanager.domain.repository.TripRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideTripRepository(firestore: FirebaseFirestore): TripRepository {
        return FirebaseTripRepository(firestore)
    }
}
