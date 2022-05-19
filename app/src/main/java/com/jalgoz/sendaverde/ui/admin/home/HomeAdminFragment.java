package com.jalgoz.sendaverde.ui.admin.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.adapters.AdapterAdmin;
import com.jalgoz.sendaverde.adapters.AdapterSpecie;
import com.jalgoz.sendaverde.databinding.FragmentHomeAdminBinding;
import com.jalgoz.sendaverde.models.Admin;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class HomeAdminFragment extends Fragment {

    private FragmentHomeAdminBinding binding;
    private RecyclerView rvSpecies;
    private AdapterSpecie adapterSpecie;
    private List<Species> speciesList;
    private DatabaseReference databaseReference;
    private GridLayoutManager gridLayoutManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        speciesList = new ArrayList<>();
        gridLayoutManager = new GridLayoutManager(getActivity(), Constants.TWO_COLUMNS);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHomeAdminBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        gridLayoutManager = new GridLayoutManager(getActivity(), Constants.TWO_COLUMNS);

        init();

        return view;
    }

    private void init () {
        FloatingActionButton fab;
        fab = binding.fab;

        // Inicializamos el adapter y le damos un layout
        rvSpecies = binding.rvSpecies;
        rvSpecies.setLayoutManager(gridLayoutManager);

        // Referenciamos a la base de datos specie
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);

        listSpecies();

        fab.setOnClickListener(fabListener);
    }

    private void listSpecies() {
        databaseReference.orderByChild(Constants.SPECIE_CODE_QR).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                speciesList.clear(); // Limpiamos la lista sino mostrará ítems infinitos
                // De una sola pasada obtenemos todos los datos de la DB por eso limpiamos el ArrayList antes de empezar el for
                for (DataSnapshot ds: snapshot.getChildren()) {
                    // Importate que las claves de la DB sean igual a la clase
                    Species species = ds.getValue(Species.class); // Obtenemos un elemento a la vez con los datos de la clase Specie

                    speciesList.add(species);
                    adapterSpecie = new AdapterSpecie(getActivity(), speciesList);
                    rvSpecies.setAdapter(adapterSpecie);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private final View.OnClickListener fabListener = view -> {
        startActivity(new Intent(getActivity(), AddSpeciesActivity.class));
    };
}