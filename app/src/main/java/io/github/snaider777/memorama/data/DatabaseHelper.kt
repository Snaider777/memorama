package io.github.snaider777.memorama.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import io.github.snaider777.memorama.util.Seguridad
import io.github.snaider777.memorama.util.Validaciones

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, NOMBRE_DB, null, VERSION_DB) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREAR_USUARIOS)
        db.execSQL(CREAR_RECORDS)
        db.execSQL(CREAR_INDICE_RECORDS)
    }

    override fun onUpgrade(db: SQLiteDatabase, versionAnterior: Int, versionNueva: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_RECORDS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_USUARIOS")
        onCreate(db)
    }

    fun registrarUsuario(nombre: String, correo: String, contrasena: String): ResultadoRegistro {
        val nombreLimpio = nombre.trim()
        val correoNormalizado = Validaciones.normalizarCorreo(correo)
        if (existe(COL_CORREO, correoNormalizado)) return ResultadoRegistro.CorreoEnUso
        if (existe(COL_NOMBRE, nombreLimpio)) return ResultadoRegistro.NombreEnUso
        val sal = Seguridad.generarSal()
        val valores = ContentValues().apply {
            put(COL_NOMBRE, nombreLimpio)
            put(COL_CORREO, correoNormalizado)
            put(COL_HASH, Seguridad.hash(contrasena, sal))
            put(COL_SAL, sal)
        }
        val id = writableDatabase.insert(TABLA_USUARIOS, null, valores)
        return if (id > 0) {
            ResultadoRegistro.Exito(Usuario(id, nombreLimpio, correoNormalizado))
        } else {
            ResultadoRegistro.Error
        }
    }

    fun autenticar(correo: String, contrasena: String): Usuario? {
        val columnas = arrayOf(COL_ID, COL_NOMBRE, COL_CORREO, COL_HASH, COL_SAL)
        val filtro = arrayOf(Validaciones.normalizarCorreo(correo))
        return readableDatabase.query(TABLA_USUARIOS, columnas, "$COL_CORREO = ?", filtro, null, null, null)
            .use { cursor ->
                if (!cursor.moveToFirst()) return null
                val hash = cursor.texto(COL_HASH)
                val sal = cursor.texto(COL_SAL)
                if (!Seguridad.verificar(contrasena, sal, hash)) return null
                Usuario(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                    nombre = cursor.texto(COL_NOMBRE),
                    correo = cursor.texto(COL_CORREO)
                )
            }
    }

    fun buscarUsuario(id: Long): Usuario? =
        readableDatabase.query(
            TABLA_USUARIOS, arrayOf(COL_ID, COL_NOMBRE, COL_CORREO), "$COL_ID = ?", arrayOf(id.toString()),
            null, null, null, "1"
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            Usuario(cursor.getLong(0), cursor.getString(1), cursor.getString(2))
        }

    fun mejorMarca(usuarioId: Long, parejas: Int): MejorMarca? {
        val sql = "SELECT $COL_TIEMPO, $COL_MOVIMIENTOS FROM $TABLA_RECORDS " +
            "WHERE $COL_USUARIO_ID = ? AND $COL_PAREJAS = ? " +
            "ORDER BY $COL_TIEMPO ASC, $COL_MOVIMIENTOS ASC LIMIT 1"
        return readableDatabase.rawQuery(sql, arrayOf(usuarioId.toString(), parejas.toString())).use { cursor ->
            if (cursor.moveToFirst()) MejorMarca(cursor.getInt(0), cursor.getInt(1)) else null
        }
    }

    fun existeCorreo(correo: String): Boolean = existe(COL_CORREO, Validaciones.normalizarCorreo(correo))

    fun insertarRecord(record: RecordPartida): Long {
        val valores = ContentValues().apply {
            put(COL_USUARIO_ID, record.usuarioId)
            put(COL_TIEMPO, record.tiempoSegundos)
            put(COL_MOVIMIENTOS, record.movimientos)
            put(COL_PAREJAS, record.parejas)
            put(COL_FECHA, record.fecha)
        }
        return writableDatabase.insert(TABLA_RECORDS, null, valores)
    }

    fun obtenerRanking(parejas: Int, limite: Int = LIMITE_RANKING): List<PosicionRanking> {
        val sql = "SELECT u.$COL_NOMBRE, r.$COL_TIEMPO, r.$COL_MOVIMIENTOS, r.$COL_FECHA " +
            "FROM $TABLA_RECORDS r INNER JOIN $TABLA_USUARIOS u ON u.$COL_ID = r.$COL_USUARIO_ID " +
            "WHERE r.$COL_PAREJAS = ? " +
            "ORDER BY r.$COL_TIEMPO ASC, r.$COL_MOVIMIENTOS ASC, r.$COL_ID ASC LIMIT $limite"
        return readableDatabase.rawQuery(sql, arrayOf(parejas.toString())).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(PosicionRanking(cursor.getString(0), cursor.getInt(1), cursor.getInt(2), cursor.getString(3)))
                }
            }
        }
    }

    fun posicionEnRanking(record: RecordPartida): Int {
        val sql = "SELECT COUNT(*) FROM $TABLA_RECORDS WHERE $COL_PAREJAS = ? " +
            "AND ($COL_TIEMPO < ? OR ($COL_TIEMPO = ? AND $COL_MOVIMIENTOS <= ?))"
        val argumentos = listOf(record.parejas, record.tiempoSegundos, record.tiempoSegundos, record.movimientos)
            .map { it.toString() }
            .toTypedArray()
        return readableDatabase.rawQuery(sql, argumentos).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0).coerceAtLeast(1) else 1
        }
    }

    private fun existe(columna: String, valor: String): Boolean =
        readableDatabase.query(TABLA_USUARIOS, arrayOf(COL_ID), "$columna = ?", arrayOf(valor), null, null, null, "1")
            .use { it.count > 0 }

    private fun Cursor.texto(columna: String): String = getString(getColumnIndexOrThrow(columna))

    companion object {
        private const val NOMBRE_DB = "juego_memoria.db"
        private const val VERSION_DB = 2
        private const val LIMITE_RANKING = 10

        private const val TABLA_USUARIOS = "usuarios"
        private const val TABLA_RECORDS = "records"
        private const val COL_ID = "id"
        private const val COL_NOMBRE = "nombre"
        private const val COL_CORREO = "correo"
        private const val COL_HASH = "hash"
        private const val COL_SAL = "sal"
        private const val COL_USUARIO_ID = "usuario_id"
        private const val COL_TIEMPO = "tiempo"
        private const val COL_MOVIMIENTOS = "movimientos"
        private const val COL_PAREJAS = "parejas"
        private const val COL_FECHA = "fecha"

        private const val CREAR_USUARIOS = "CREATE TABLE $TABLA_USUARIOS (" +
            "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "$COL_NOMBRE TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
            "$COL_CORREO TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
            "$COL_HASH TEXT NOT NULL, " +
            "$COL_SAL TEXT NOT NULL)"

        private const val CREAR_RECORDS = "CREATE TABLE $TABLA_RECORDS (" +
            "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "$COL_USUARIO_ID INTEGER NOT NULL, " +
            "$COL_TIEMPO INTEGER NOT NULL, " +
            "$COL_MOVIMIENTOS INTEGER NOT NULL, " +
            "$COL_PAREJAS INTEGER NOT NULL, " +
            "$COL_FECHA TEXT NOT NULL, " +
            "FOREIGN KEY($COL_USUARIO_ID) REFERENCES $TABLA_USUARIOS($COL_ID) ON DELETE CASCADE)"

        private const val CREAR_INDICE_RECORDS =
            "CREATE INDEX idx_records_parejas_tiempo ON $TABLA_RECORDS($COL_PAREJAS, $COL_TIEMPO, $COL_MOVIMIENTOS)"
    }
}
