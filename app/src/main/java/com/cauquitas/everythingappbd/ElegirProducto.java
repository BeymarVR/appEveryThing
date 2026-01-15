package com.cauquitas.everythingappbd;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ElegirProducto extends AppCompatActivity {

    private RecyclerView recyclerViewElegirProductos;
    private ProductoAdapterSeleccion productoAdapter; // 🔥 Corrección aquí
    private List<Producto> listaProductos;
    private String idTienda;
    private DatabaseReference productosRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_elegir_producto);

        recyclerViewElegirProductos = findViewById(R.id.recyclerViewElegirProductos);
        recyclerViewElegirProductos.setLayoutManager(new LinearLayoutManager(this));
        listaProductos = new ArrayList<>();
        productoAdapter = new ProductoAdapterSeleccion(listaProductos, producto -> abrirEditarProducto(producto));
        recyclerViewElegirProductos.setAdapter(productoAdapter);

        idTienda = getIntent().getStringExtra("idTienda");
        productosRef = FirebaseDatabase.getInstance().getReference("tiendas").child(idTienda).child("productos");

        cargarProductos();
    }

    private void cargarProductos() {
        productosRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                listaProductos.clear();
                for (DataSnapshot productoSnap : snapshot.getChildren()) {
                    Producto producto = productoSnap.getValue(Producto.class);
                    if (producto != null) {
                        listaProductos.add(producto);
                    }
                }
                productoAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ElegirProducto.this, "Error al cargar productos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirEditarProducto(Producto producto) {
        Intent intent = new Intent(this, EditarProducto.class);
        intent.putExtra("idTienda", idTienda);
        intent.putExtra("idProducto", producto.getIdProducto());
        startActivity(intent);
    }
}
