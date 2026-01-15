package com.cauquitas.everythingappbd; // Tu paquete

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class TiendaAdapter extends RecyclerView.Adapter<TiendaAdapter.TiendaViewHolder> {

    private List<Tienda> tiendasList;
    private Context context;
    private SharedPreferences sharedPreferences;

    public TiendaAdapter(List<Tienda> tiendasList, Context context) {
        this.tiendasList = tiendasList;
        this.context = context;
        sharedPreferences = context.getSharedPreferences("favoritos", Context.MODE_PRIVATE);
    }

    @NonNull
    @Override
    public TiendaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tienda, parent, false);
        return new TiendaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TiendaViewHolder holder, int position) {
        Tienda tienda = tiendasList.get(position);
        holder.nombreTienda.setText(tienda.getNombreTienda());
        holder.descripcionTienda.setText(tienda.getDescripcionTienda());

        // Imagen de la tienda
        Glide.with(context)
                .load(tienda.getFotoTienda())
                .placeholder(R.drawable.default_image)
                .into(holder.imagenTienda);

        // ⭐️ Establecer el estado inicial del botón de favorito
        boolean esFavorito = sharedPreferences.getBoolean(tienda.getId(), false);
        holder.btnFavorito.setImageResource(esFavorito ? R.drawable.ic_star_filled : R.drawable.ic_star_border);

        // ⭐️ Cambiar estado al hacer click
        holder.btnFavorito.setOnClickListener(v -> {
            boolean favoritoActual = sharedPreferences.getBoolean(tienda.getId(), false);
            if (favoritoActual) {
                holder.btnFavorito.setImageResource(R.drawable.ic_star_border);
                sharedPreferences.edit().remove(tienda.getId()).apply();
            } else {
                holder.btnFavorito.setImageResource(R.drawable.ic_star_filled);
                sharedPreferences.edit().putBoolean(tienda.getId(), true).apply();
            }
        });

        // Ir a detalle
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TiendaDetalleActivity.class);
            intent.putExtra("idTienda", tienda.getId());
            intent.putExtra("nombreTienda", tienda.getNombreTienda());

            if (context instanceof HomeActivity) {
                String idUsuario = ((HomeActivity) context).getIdUsuario();
                intent.putExtra("idUsuario", idUsuario);
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tiendasList.size();
    }

    public static class TiendaViewHolder extends RecyclerView.ViewHolder {
        TextView nombreTienda, descripcionTienda;
        ImageView imagenTienda, btnFavorito;

        public TiendaViewHolder(View itemView) {
            super(itemView);
            nombreTienda = itemView.findViewById(R.id.nombreTienda);
            descripcionTienda = itemView.findViewById(R.id.descripcionTienda);
            imagenTienda = itemView.findViewById(R.id.imagenTienda);
            btnFavorito = itemView.findViewById(R.id.btnFavorito);
        }
    }
}
