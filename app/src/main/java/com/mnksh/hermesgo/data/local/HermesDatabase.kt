package com.mnksh.hermesgo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mnksh.hermesgo.data.local.converter.Converters
import com.mnksh.hermesgo.data.local.dao.ConnectionDao
import com.mnksh.hermesgo.data.local.dao.MessageDao
import com.mnksh.hermesgo.data.local.dao.SessionDao
import com.mnksh.hermesgo.data.local.dao.TrajectoryDao
import com.mnksh.hermesgo.data.local.entity.ConnectionEntity
import com.mnksh.hermesgo.data.local.entity.MessageEntity
import com.mnksh.hermesgo.data.local.entity.MessageFtsEntity
import com.mnksh.hermesgo.data.local.entity.SessionEntity
import com.mnksh.hermesgo.data.local.entity.TrajectoryEntity

@Database(
    entities = [
        SessionEntity::class,
        MessageEntity::class,
        MessageFtsEntity::class,
        TrajectoryEntity::class,
        ConnectionEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HermesDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    abstract fun messageDao(): MessageDao
    abstract fun trajectoryDao(): TrajectoryDao
    abstract fun connectionDao(): ConnectionDao
}
