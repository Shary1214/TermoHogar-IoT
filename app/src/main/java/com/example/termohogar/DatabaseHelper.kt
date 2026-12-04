package com.example.termohogar

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "TermoHogar.db"
        private const val DATABASE_VERSION = 2

        // Tabla de usuarios
        private const val TABLE_USUARIOS = "usuarios"
        private const val COL_USER_ID = "id"
        private const val COL_USERNAME = "username"
        private const val COL_PASSWORD = "password"

        // Tabla de lecturas del sensor
        private const val TABLE_LECTURAS = "lecturas"
        private const val COL_LECTURA_ID = "id"
        private const val COL_DATO = "dato"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Crear tabla de usuarios
        db.execSQL(
            "CREATE TABLE $TABLE_USUARIOS (" +
                    "$COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_USERNAME TEXT UNIQUE, " +
                    "$COL_PASSWORD TEXT)"
        )

        // 2. Crear tabla de lecturas del sensor
        db.execSQL(
            "CREATE TABLE $TABLE_LECTURAS (" +
                    "$COL_LECTURA_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_DATO TEXT)"
        )

        // Usuario por defecto con contraseña cifrada en SHA-256 (admin / 1234)
        val values = ContentValues().apply {
            put(COL_USERNAME, "admin")
            put(COL_PASSWORD, cifrarSHA256("1234"))
        }
        db.insert(TABLE_USUARIOS, null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LECTURAS")
        onCreate(db)
    }

    // Cifrado SHA-256 para cumplir con estándar de seguridad ISO 27400
    private fun cifrarSHA256(texto: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Validar login comparando el hash cifrado
    fun verificarUsuario(username: String, password: String): Boolean {
        val db = readableDatabase
        val passwordCifrada = cifrarSHA256(password)
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USUARIOS WHERE $COL_USERNAME = ? AND $COL_PASSWORD = ?",
            arrayOf(username, passwordCifrada)
        )
        val existe = cursor.count > 0
        cursor.close()
        return existe
    }

    // Guardar una nueva lectura recibida desde el ESP32
    fun guardarLectura(dato: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_DATO, dato)
        }
        db.insert(TABLE_LECTURAS, null, values)
    }

    // Consultar las últimas N lecturas (por defecto 5, de la más nueva a la más antigua)
    fun obtenerUltimasLecturas(limite: Int = 5): List<String> {
        val lista = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_DATO FROM $TABLE_LECTURAS ORDER BY $COL_LECTURA_ID DESC LIMIT ?",
            arrayOf(limite.toString())
        )
        while (cursor.moveToNext()) {
            lista.add("• ${cursor.getString(0)}")
        }
        cursor.close()
        return lista
    }
}