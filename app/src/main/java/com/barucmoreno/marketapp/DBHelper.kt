package com.barucmoreno.marketapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "MarketApp.db"
        private const val DATABASE_VERSION = 2

        // Tabla Usuarios
        private const val TABLE_USERS = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PASSWORD = "password"

        // Tabla Productos
        private const val TABLE_PRODUCTS = "products"
        private const val COLUMN_PRODUCT_ID = "id"
        private const val COLUMN_PRODUCT_NAME = "nombre"
        private const val COLUMN_PRODUCT_PRICE = "precio"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Crear tabla de usuarios
        val createUsersTable = ("CREATE TABLE $TABLE_USERS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_NAME TEXT, " +
                "$COLUMN_EMAIL TEXT UNIQUE, " +
                "$COLUMN_PASSWORD TEXT)")

        // Crear tabla de productos
        val createProductsTable = ("CREATE TABLE $TABLE_PRODUCTS (" +
                "$COLUMN_PRODUCT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_PRODUCT_NAME TEXT, " +
                "$COLUMN_PRODUCT_PRICE REAL)")

        db.execSQL(createUsersTable)
        db.execSQL(createProductsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    // ============================================
    // 🧍 MÉTODOS DE USUARIOS
    // ============================================

    fun insertUser(name: String, email: String, password: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_NAME, name)
        values.put(COLUMN_EMAIL, email)
        values.put(COLUMN_PASSWORD, password)

        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        return result != -1L
    }

    fun verifyUser(email: String, password: String): Boolean {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_USERS WHERE $COLUMN_EMAIL=? AND $COLUMN_PASSWORD=?"
        val cursor: Cursor = db.rawQuery(query, arrayOf(email, password))
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    // ============================================
    // 🛒 MÉTODOS DE PRODUCTOS (CRUD)
    // ============================================

    // Crear producto
    fun insertProduct(nombre: String, precio: Double): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_PRODUCT_NAME, nombre)
        values.put(COLUMN_PRODUCT_PRICE, precio)

        val result = db.insert(TABLE_PRODUCTS, null, values)
        db.close()
        return result != -1L
    }

    // Leer todos los productos
    fun getAllProducts(): List<Producto> {
        val productList = mutableListOf<Producto>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTS", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME))
                val precio = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE))
                productList.add(Producto(id, nombre, precio))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return productList
    }

    // Actualizar producto
    fun updateProduct(id: Int, nombre: String, precio: Double): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_PRODUCT_NAME, nombre)
        values.put(COLUMN_PRODUCT_PRICE, precio)

        val rowsUpdated = db.update(TABLE_PRODUCTS, values, "$COLUMN_PRODUCT_ID=?", arrayOf(id.toString()))
        db.close()
        return rowsUpdated > 0
    }

    // Eliminar producto
    fun deleteProduct(id: Int): Boolean {
        val db = this.writableDatabase
        val rowsDeleted = db.delete(TABLE_PRODUCTS, "$COLUMN_PRODUCT_ID=?", arrayOf(id.toString()))
        db.close()
        return rowsDeleted > 0
    }
}
