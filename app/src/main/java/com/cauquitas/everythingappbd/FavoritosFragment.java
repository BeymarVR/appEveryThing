package com.cauquitas.everythingappbd; // Tu paquete

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FavoritosFragment extends Fragment {

    private RecyclerView rvFavoritos;
    private TiendaAdapter tiendaAdapter;
    private List<Tienda> listaFavoritos;
    private DatabaseReference tiendasRef;
    private SharedPreferences sharedPreferences;

    public FavoritosFragment() {
        // Constructor vacío requerido
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favoritos, container, false);

        rvFavoritos = view.findViewById(R.id.rvFavoritos);
        rvFavoritos.setLayoutManager(new LinearLayoutManager(getContext()));

        listaFavoritos = new ArrayList<>();
        tiendaAdapter = new TiendaAdapter(listaFavoritos, getContext());
        rvFavoritos.setAdapter(tiendaAdapter);

        sharedPreferences = getContext().getSharedPreferences("favoritos", Context.MODE_PRIVATE);
        tiendasRef = FirebaseDatabase.getInstance().getReference("tiendas");

        cargarFavoritos();

        return view;
    }

    private void cargarFavoritos() {
        tiendasRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                listaFavoritos.clear();
                for (DataSnapshot tiendaSnap : snapshot.getChildren()) {
                    Tienda tienda = tiendaSnap.getValue(Tienda.class);
                    if (tienda != null && sharedPreferences.getBoolean(tienda.getId(), false)) {
                        listaFavoritos.add(tienda);
                    }
                }
                tiendaAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Manejar error
            }
        });
    }
}
