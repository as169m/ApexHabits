package com.example.di

import android.content.Context
import com.example.data.backup.BackupAndReportManager
import com.example.data.local.database.ApexHabitsDatabase
import com.example.data.preferences.UserPreferencesManager
import com.example.data.repository.ApexHabitsRepository
import com.example.widgets.WidgetUpdater

class AppContainer(context: Context) {
    val database: ApexHabitsDatabase = ApexHabitsDatabase.getInstance(context)
    val preferencesManager: UserPreferencesManager = UserPreferencesManager(context)
    val repository: ApexHabitsRepository = ApexHabitsRepository(database)
    val backupManager: BackupAndReportManager = BackupAndReportManager(context, database)
    val widgetUpdater: WidgetUpdater = WidgetUpdater(context)
}
