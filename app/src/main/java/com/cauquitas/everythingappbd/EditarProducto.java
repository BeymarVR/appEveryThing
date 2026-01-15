package com.cauquitas.everythingappbd;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EditarProducto extends AppCompatActivity {

    private EditText etNombre, etDescripcion, etPrecio, etFoto;
    private ImageView imagenProducto;
    private Button btnGuardarCambios, btnEliminarProducto;

    private String idTienda, idProducto;
    private DatabaseReference productoRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_editar_productos);

        etNombre = findViewById(R.id.etNombreProductoEditar);
        etDescripcion = findViewById(R.id.etDescripcionProductoEditar);
        etPrecio = findViewById(R.id.etPrecioProductoEditar);
        etFoto = findViewById(R.id.etFotoProductoEditar);
        imagenProducto = findViewById(R.id.imagenProductoEditar);
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);
        btnEliminarProducto = findViewById(R.id.btnEliminarProducto);

        idTienda = getIntent().getStringExtra("idTienda");
        idProducto = getIntent().getStringExtra("idProducto");

        productoRef = FirebaseDatabase.getInstance()
                .getReference("tiendas")
                .child(idTienda)
                .child("productos")
                .child(idProducto);

        cargarDatosProducto();

        btnGuardarCambios.setOnClickListener(v -> guardarCambios());
        btnEliminarProducto.setOnClickListener(v -> eliminarProducto());
    }

    private void cargarDatosProducto() {
        productoRef.get().addOnSuccessListener(snapshot -> {
            Producto producto = snapshot.getValue(Producto.class);
            if (producto != null) {
                etNombre.setText(producto.getNombreProducto());
                etDescripcion.setText(producto.getDescripcionProducto());
                etPrecio.setText(String.valueOf(producto.getPrecioProducto()));
                etFoto.setText(producto.getFotoProducto());

                Glide.with(this)
                        .load(producto.getFotoProducto())
                        .placeholder(R.drawable.default_image)
                        .into(imagenProducto);
            }
        });
    }

    private void guardarCambios() {
        String nombre = etNombre.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String precioStr = etPrecio.getText().toString().trim();
        String foto = etFoto.getText().toString().trim();

        if (!nombre.isEmpty() && !descripcion.isEmpty() && !precioStr.isEmpty() && !foto.isEmpty()) {
            double precio = Double.parseDouble(precioStr);

            productoRef.child("nombreProducto").setValue(nombre);
            productoRef.child("descripcionProducto").setValue(descripcion);
            productoRef.child("precioProducto").setValue(precio);
            productoRef.child("fotoProducto").setValue(foto)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarProducto() {
        productoRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show());
    }
}
