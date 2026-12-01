package pe.confluencia.dxnbody.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        OrganEntity::class, BodySystemEntity::class, ProductEntity::class, ProductLinkEntity::class,
        FavoriteEntity::class, HistoryEntity::class, InstitutionalEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun productDao(): ProductDao
    abstract fun userDataDao(): UserDataDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase {
            val builder = if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            else Room.databaseBuilder(context, AppDatabase::class.java, "dxn_body.db")
            return builder.build()
        }
    }
}
