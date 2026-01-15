package com.example.myapplication.data.db

import android.content.Context
import androidx.room.Room

object DbProvider {
    @Volatile private var db: AppDb? = null

    fun get(context: Context): AppDb =
        db ?: synchronized(this) {
            db ?: Room.databaseBuilder(
                context.applicationContext,
                AppDb::class.java,
                "crypto.db"
            ).build().also { db = it }
        }
}
