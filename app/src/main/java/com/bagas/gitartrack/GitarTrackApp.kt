package com.bagas.gitartrack

import android.app.Application
import com.bagas.gitartrack.data.AppDatabase
import com.bagas.gitartrack.data.GitarRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GitarTrackApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.get(this) }
    val repository: GitarRepository by lazy { GitarRepository(database.dao()) }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            repository.seedIfNeeded()
        }
    }
}
