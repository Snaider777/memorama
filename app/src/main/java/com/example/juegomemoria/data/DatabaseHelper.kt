package com.example.juegomemoria.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, NOMBRE_DB, null, VERSION_DB) {

    companion object {
        private const val NOMBRE_DB = "juego_memoria.db"
        private const val VERSION_DB = 1
        const val TABLA_USUARIOS = "usuarios"
        const val TABLA_RECORDS = "records"
        const val COL_ID = "id"
        const val COL_USUARIO = "usuario"
        const val COL_CORREO = "correo"
        const val COL_CONTRASENA = "contrasena"
        const val COL_TIEMPO = "tiempo"
        const val COL_MODO = "modo"
        const val COL_FECHA = "fecha"
    }

    private val CREATE_TABLE_USUARIOS =
        "CREATE TABLE $TABLA_USUARIOS ($COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COL_USUARIO TEXT UNIQUE NOT NULL, $COL_CORREO TEXT NOT NULL, $COL_CONTRASENA TEXT NOT NULL)"

    private val CREATE_TABLE_RECORDS =
        "CREATE TABLE $TABLA_RECORDS ($COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COL_USUARIO TEXT NOT NULL, $COL_TIEMPO INTEGER NOT NULL, $COL_MODO TEXT NOT NULL, $COL_FECHA TEXT NOT NULL, FOREIGN KEY($COL_USUARIO) REFERENCES $TABLA_USUARIOS($COL_USUARIO))"

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE_USUARIOS)
        db.execSQL(CREATE_TABLE_RECORDS)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_RECORDS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_USUARIOS")
        onCreate(db)
    }

    fun insertarUsuario(usuario: Usuario): Long {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_USUARIO, usuario.usuario)
            put(COL_CORREO, usuario.correo)
            put(COL_CONTRASENA, usuario.contrasena)
        }
        return db.insert(TABLA_USUARIOS, null, valores)
    }

    fun existeUsuario(usuario: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            arrayOf(COL_ID),
            "$COL_USUARIO = ?",
            arrayOf(usuario),
            null,
            null,
            null
        )
        val existe = cursor.count > 0
        cursor.close()
        return existe
    }

    fun validarCredenciales(usuario: String, contrasena: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            arrayOf(COL_ID),
            "$COL_USUARIO = ? AND $COL_CONTRASENA = ?",
            arrayOf(usuario, contrasena),
            null,
            null,
            null
        )
        val valido = cursor.count > 0
        cursor.close()
        return valido
    }

    fun obtenerUsuario(usuario: String): Usuario? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            null,
            "$COL_USUARIO = ?",
            arrayOf(usuario),
            null,
            null,
            null
        )
        var resultado: Usuario? = null
        if (cursor.moveToFirst()) {
            resultado = Usuario(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                usuario = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO)),
                correo = cursor.getString(cursor.getColumnIndexOrThrow(COL_CORREO)),
                contrasena = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTRASENA))
            )
        }
        cursor.close()
        return resultado
    }

    fun insertarRecord(record: Record): Long {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_USUARIO, record.usuario)
            put(COL_TIEMPO, record.tiempo)
            put(COL_MODO, record.modo)
            put(COL_FECHA, record.fecha)
        }
        return db.insert(TABLA_RECORDS, null, valores)
    }

    fun obtenerLeaderboard(): List<Record> {
        val lista = mutableListOf<Record>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_RECORDS,
            null,
            null,
            null,
            null,
            null,
            "$COL_TIEMPO ASC",
            "10"
        )
        if (cursor.moveToFirst()) {
            do {
                val record = Record(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    usuario = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO)),
                    tiempo = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TIEMPO)),
                    modo = cursor.getString(cursor.getColumnIndexOrThrow(COL_MODO)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA))
                )
                lista.add(record)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }
}
