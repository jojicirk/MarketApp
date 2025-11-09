package com.barucmoreno.marketapp

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ProductosActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductosAdapter
    private val listaProductos = mutableListOf<Producto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_productos)

        recyclerView = findViewById(R.id.recyclerProductos)
        val btnAgregar = findViewById<Button>(R.id.btnAgregar)

        // Configuración inicial del RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ProductosAdapter(listaProductos)
        recyclerView.adapter = adapter

        // Datos de ejemplo (temporal)
        listaProductos.add(Producto(1, "Laptop Lenovo", 3200.0))
        listaProductos.add(Producto(2, "Celular Samsung", 2500.0))
        listaProductos.add(Producto(3, "Audífonos Bluetooth", 180.0))
        adapter.notifyDataSetChanged()

        // Evento para agregar un nuevo producto
        btnAgregar.setOnClickListener {
            val nuevoId = if (listaProductos.isEmpty()) 1 else listaProductos.maxOf { it.id } + 1
            val nuevoProducto = Producto(nuevoId, "Nuevo producto", 99.99)
            listaProductos.add(nuevoProducto)
            adapter.notifyItemInserted(listaProductos.size - 1)
        }
    }
}
