package com.example.robot_operatorapplication.di

import android.content.Context
import androidx.room.Room
import com.example.robot_operatorapplication.local.AnnotationDao
import com.example.robot_operatorapplication.local.AppDatabase
import com.example.robot_operatorapplication.repo.DefaultLocalRepo
import com.example.robot_operatorapplication.repo.LocalRepo
import com.example.robot_operatorapplication.ui.FirstActivity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Singleton
    @Provides
    fun provideRoomRepository(dao : AnnotationDao, @ApplicationContext context: Context) : LocalRepo =
        DefaultLocalRepo(dao,context)

    @Singleton
    @Provides
    fun providesMainActivityContext() : Context = FirstActivity()

    @Singleton // Tell Dagger-Hilt to create a singleton accessible everywhere in ApplicationComponent (i.e. everywhere in the application)
    @Provides
    fun provideYourDatabase(
        @ApplicationContext app: Context
    ) = Room.databaseBuilder(
        app,
        AppDatabase::class.java,
        "NewsDB"
    ).build() // The reason we can construct a database for the repo

    @Singleton
    @Provides
    fun provideYourDao(db: AppDatabase) = db.dao()

}