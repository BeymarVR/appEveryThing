// ProductoAdapterSeleccion.java
package com.cauquitas.everythingappbd;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ProductoAdapterSeleccion extends RecyclerView.Adapter<ProductoAdapterSeleccion.ProductoViewHolder> {

    private List<Producto> productos;
    private OnProductoClickListener listener;

    public interface OnProductoClickListener {
        void onProductoClick(Producto producto);
    }

    public ProductoAdapterSeleccion(List<Producto> productos, OnProductoClickListener listener) {
        this.productos = productos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productos.get(position);

        holder.tvNombreProducto.setText(producto.getNombreProducto());
        holder.tvPrecioProducto.setText("Bs. " + producto.getPrecioProducto());
        holder.tvDescripcionProducto.setText(producto.getDescripcionProducto());

        Glide.with(holder.itemView.getContext())
                .load(producto.getFotoProducto())
                .placeholder(R.drawable.default_image)
                .into(holder.imgFotoProducto);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductoClick(producto);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreProducto, tvPrecioProducto, tvDescripcionProducto;
        ImageView imgFotoProducto;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreProducto = itemView.findViewById(R.id.tvNombreProducto);
            tvPrecioProducto = itemView.findViewById(R.id.tvPrecioProducto);
            tvDescripcionProducto = itemView.findViewById(R.id.tvDescripcionProducto);
            imgFotoProducto = itemView.findViewById(R.id.imgFotoProducto);
        }
    }
}
