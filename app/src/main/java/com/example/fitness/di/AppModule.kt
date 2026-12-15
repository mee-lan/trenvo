    package com.example.fitness.di

    import android.content.Context
    import androidx.room.Room
    import com.example.fitness.data.AppDatabase
    import com.google.firebase.auth.FirebaseAuth
    import com.google.firebase.firestore.FirebaseFirestore
    import dagger.Module
    import dagger.Provides
    import dagger.hilt.InstallIn
    import dagger.hilt.android.qualifiers.ApplicationContext
    import dagger.hilt.components.SingletonComponent
    import javax.inject.Singleton

    @Module
    @InstallIn(SingletonComponent::class)
    object AppModule {

        @Provides
        @Singleton
        fun provideFirebaseAuth(): FirebaseAuth {
            // Provide FirebaseAuth instance
            return FirebaseAuth.getInstance()
        }

        @Provides
        @Singleton
        fun provideFirebaseFirestore(): FirebaseFirestore {
            return FirebaseFirestore.getInstance()
        }

        @Provides
        @Singleton
        fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase{
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "fitness_db"
            ).fallbackToDestructiveMigration().build()
        }

        @Provides
        @Singleton
        fun providesAuth(@ApplicationContext context: Context): com.example.fitness.data.Auth {
            return com.example.fitness.data.Auth(context)
        }
    }