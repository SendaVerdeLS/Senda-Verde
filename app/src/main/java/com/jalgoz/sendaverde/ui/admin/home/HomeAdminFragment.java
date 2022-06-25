package com.jalgoz.sendaverde.ui.admin.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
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
import com.jalgoz.sendaverde.adapters.AdapterSpecie;
import com.jalgoz.sendaverde.databinding.FragmentHomeAdminBinding;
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
    private FloatingActionButton fab;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        // Indica al sistema que el fragmento desea recibir devoluciones de llamada relacionadas con el menú
        setHasOptionsMenu(true); // Importante para buscar a las especies //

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
        // Inicializamos el fab button
        fab = binding.fab;

        // Inicializamos el adapter y le damos un layout
        rvSpecies = binding.rvSpecies;
        rvSpecies.setLayoutManager(gridLayoutManager);
        rvSpecies.setHasFixedSize(true);

        // Referenciamos a la base de datos specie
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);

        // Listamos las especies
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

    private void searchSpecies(String query) {
        databaseReference.orderByChild(Constants.SPECIE_CODE_QR).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                speciesList.clear();
                // Recorremos la base de datos
                for (DataSnapshot ds: snapshot.getChildren()) {
                    String name = ds.child(Constants.SPECIE_NAME).toString().toLowerCase();
                    String nameSci = ds.child(Constants.SPECIE_NAME_SCI).toString().toLowerCase();
                    String specie = ds.child(Constants.SPECIE).toString().toLowerCase();
                    String code = ds.child(Constants.SPECIE_CODE_QR).toString().toLowerCase();

                    // Si el nombre, nombre cientifico, especio o código contiene la consulta realizada en el buscador agregamos ese elemento a la lista de tipo especie
                    if (name.contains(query.toLowerCase()) || nameSci.contains(query.toLowerCase())
                        || specie.contains(query.toLowerCase()) || code.contains(query.toLowerCase())) {
                        Species species = ds.getValue(Species.class);
                        speciesList.add(species);
                    }

                    // Creamos un adaptador para cada elemento de la lista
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

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        // Inflamos el menú
        inflater.inflate(R.menu.menu_search, menu);
        // Enlazamos el item del menu_search
        MenuItem search = menu.findItem(R.id.menu_search);

        // Para que tenga la acción de buscar
        SearchView searchView = (SearchView) search.getActionView(); // importante el paquete que si importa debe ser androidx no otro (import androidx.appcompat.widget.SearchView;)

        // Creamos los eventos del buscador
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            // Se llama cuando el usuario le da click en el botón de buscar
            public boolean onQueryTextSubmit(String query) {
                if (!query.isEmpty()) {
                    // Si la consulta no esta vacia busca a las especies
                    searchSpecies(query);
                } else {
                    // Si la consulta esta vacia lista a todos las especies
                    listSpecies();
                }

                return false;
            }

            // Se llama mientras el usuario este escribiendo
            @Override
            public boolean onQueryTextChange(String query) {
                if (!query.isEmpty()) {
                    // Si la consulta no esta vacia busca a las especies
                    searchSpecies(query);
                } else {
                    // Si la consulta esta vacia lista a todos las especies
                    listSpecies();
                }

                return false;
            }
        });

        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}