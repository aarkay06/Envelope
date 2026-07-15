package com.envelope.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import com.envelope.core.domain.ThemePreferences
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    @Binds
    @Singleton
    abstract fun bindThemePreferences(
        impl: ThemePreferencesImpl
    ): ThemePreferences

    @Binds
    @Singleton
    abstract fun bindLedgerRepository(
        impl: LedgerRepositoryImpl
    ): com.envelope.core.domain.LedgerRepository

    companion object {
        @Provides
        @Singleton
        fun provideUserPreferencesDataStore(
            @ApplicationContext context: Context
        ): DataStore<UserPreferences> {
            return context.userPreferencesDataStore
        }

        @Provides
        @Singleton
        fun provideDatabase(
            @ApplicationContext context: Context
        ): EnvelopeDatabase {
            return androidx.room.Room.databaseBuilder(
                context,
                EnvelopeDatabase::class.java,
                "envelope.db"
            ).build()
        }

        @Provides
        fun provideCategoryDao(db: EnvelopeDatabase) = db.categoryDao()

        @Provides
        fun provideLedgerEventDao(db: EnvelopeDatabase) = db.ledgerEventDao()

        @Provides
        fun provideCategoryBalanceSnapshotDao(db: EnvelopeDatabase) = db.categoryBalanceSnapshotDao()

        @Provides
        fun provideMerchantDao(db: EnvelopeDatabase) = db.merchantDao()

        @Provides
        fun provideTransactionDao(db: EnvelopeDatabase) = db.transactionDao()

        @Provides
        fun provideTransactionSplitDao(db: EnvelopeDatabase) = db.transactionSplitDao()

        @Provides
        fun provideReceivableDao(db: EnvelopeDatabase) = db.receivableDao()

        @Provides
        fun provideRecurringRuleDao(db: EnvelopeDatabase) = db.recurringRuleDao()

        @Provides
        fun provideScheduledExpenseDao(db: EnvelopeDatabase) = db.scheduledExpenseDao()
    }
}


