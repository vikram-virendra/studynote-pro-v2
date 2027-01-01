package com.studynote.pro.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class StudyNoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): StudyNoteDatabase {
        return Room.databaseBuilder(
            context,
            StudyNoteDatabase::class.java,
            "studynote_pro.db"
        ).build()
    }

    @Provides
    fun provideNoteDao(database: StudyNoteDatabase): NoteDao {
        return database.noteDao()
    }
}
