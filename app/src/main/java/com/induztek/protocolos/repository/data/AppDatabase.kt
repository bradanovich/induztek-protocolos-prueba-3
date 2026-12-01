package com.induztek.protocolos.repository.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.induztek.protocolos.repository.models.Empresa
import com.induztek.protocolos.repository.models.Prueba
import com.induztek.protocolos.repository.models.TipoUsuario
import com.induztek.protocolos.repository.models.User
import androidx.room.migration.Migration

/** reuno las entidades que petenecen a la base,
 declaro los DAo disponibles y configuro la instancia **/


@Database(  // registra las entidades en la base Room
    entities = [Prueba::class, User::class, TipoUsuario::class, Empresa::class], // contienes las clases de las entidades
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() { // hereda funciones para manejar la base de datos

    // Funciones para acceder al DAO de cada tabla.
    abstract fun pruebaDao(): PruebaDao // devuelve un objeto de tipo PruebaDao
    abstract fun userDao(): UserDao
    abstract fun tipoUsuarioDao(): TipoUsuarioDao
    abstract fun empresaDao(): EmpresaDao

    companion object { // permite acceder a los miembros de la clase sin crear una instancia

        private val migracion3a4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Agrega la columna a las pruebas que ya estaban guardadas.
                db.execSQL("ALTER TABLE pruebas ADD COLUMN idOficina TEXT NOT NULL DEFAULT ''")

                // Asigna un identificador distinto a cada prueba existente.
                db.execSQL("UPDATE pruebas SET idOficina = lower(hex(randomblob(16)))")
            }
        }
        // Como se abre la base
        @Volatile  //hace visible sus cambios a otros hilos
        private var INSTANCE: AppDatabase? = null // instancia de la base de datos
        private const val NOMBRE_DB = "induztek_protocolos.db" // nombre de la base de datos

        // Devuelve la única instancia de la base de datos.
        fun getDatabase(context: Context): AppDatabase {
            // Si aún no existe, synchronized evita crear dos instancias a la vez.
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_DB
                )
                    // Si cambia la versión, recrea la base de datos.
                    .addMigrations(migracion3a4)
                    .fallbackToDestructiveMigration()
                    // Carga los datos iniciales al abrirla.
                    .addCallback(seedCallback)
                    .build()

                INSTANCE = instance
                instance
            }


        }


        // Callback que inserta datos iniciales al abrir la base de datos.
        private val seedCallback = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)

                // Inserta los tipos iniciales si todavía no existen.
                db.execSQL(
                    "INSERT OR IGNORE INTO tipo_usuarios (id, tipo_usuario) VALUES " +
                        "(1, 'Administrador'), (2, 'Técnico')"
                )

                // Inserta el usuario administrador si todavía no existe.
                db.execSQL(
                    "INSERT OR IGNORE INTO users (name, email, password, profileImageUri, tipoUsuarioId) " +
                        "VALUES ('Administrador', 'admin@duoc.cl', 'admin123', NULL, 1)"
                )
            }
        }
    }
}
