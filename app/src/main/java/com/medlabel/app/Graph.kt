package com.medlabel.app

import android.content.Context
import androidx.room.Room
import com.medlabel.app.data.AppDatabase
import com.medlabel.app.data.MedicationsRepository
import com.medlabel.app.data.OfflineFirstMedicationsRepository
import com.medlabel.app.network.Network

object Graph {
    lateinit var database: AppDatabase
        private set

    lateinit var repository: MedicationsRepository

    fun init(context: Context) {
        if (!::database.isInitialized) {
            database = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "medlabel.db"
            ).build()
        }
        if (!::repository.isInitialized) {
            repository = OfflineFirstMedicationsRepository(
                api = Network.api,
                dao = database.medicationsDao()
            )
        }
    }
}