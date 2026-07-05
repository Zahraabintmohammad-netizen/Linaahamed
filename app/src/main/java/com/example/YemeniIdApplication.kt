package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.YemeniCardRepository

class YemeniIdApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { YemeniCardRepository(database.yemeniCardDao(), database.yemeniIdAuditLogDao(), database.secondaryDocumentDao()) }
}
