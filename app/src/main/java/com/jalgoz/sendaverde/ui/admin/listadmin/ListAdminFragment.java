package com.jalgoz.sendaverde.ui.admin.listadmin;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.adapters.AdapterAdmin;
import com.jalgoz.sendaverde.databinding.FragmentListAdminBinding;
import com.jalgoz.sendaverde.models.Admin;
import com.jalgoz.sendaverde.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class ListAdminFragment extends Fragment {

    private FragmentListAdminBinding binding;
    private RecyclerView rvAdmins;
    private AdapterAdmin adapterAdmin;
    private List<Admin> adminList;
    private DatabaseReference databaseReference;
    private GridLayoutManager gridLayoutManager;
    private FirebaseUser user;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        // Indica al sistema que el fragmento desea recibir devoluciones de llamada relacionadas con el menú
        setHasOptionsMenu(true); // Importante para buscar a los admins

        super.onCreate(savedInstanceState);

        // Importante declararlos en el onCreate para que no salte error
        adminList = new ArrayList<>();
        gridLayoutManager = new GridLayoutManager(getActivity(), Constants.ONE_COLUMN);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentListAdminBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        return view;
    }

    private void init() {
        rvAdmins = binding.rvAdmins;
        rvAdmins.setLayoutManager(gridLayoutManager);

        // Referenciamos a la base de datos del admin
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);

        // Referencia al usuario
        FirebaseAuth auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        listAdmins();
    }

    private void listAdmins() {
        databaseReference.orderByChild(Constants.ADMIN_LAST_NAME).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                adminList.clear(); // Limpiamos la lista sino el recyclerView mostrará ítems infinitos
                // Cuando acabe el for se obtendra todos los elementos de la DB
                for (DataSnapshot ds: snapshot.getChildren()) {
                    // Obtenemos los datos de firebase
                    Admin admin = ds.getValue(Admin.class); // Importante la clase Admin y la DB en firebase deben ser iguales

                    assert admin != null;
                    if (!admin.getUID().equals(user.getUid())) {
                        // Añadimos un administrador a la lista
                        adminList.add(admin);
                    }

                    // Creamos un adaptador para cada elemento de la lista
                    adapterAdmin = new AdapterAdmin(getActivity(), adminList);
                    rvAdmins.setAdapter(adapterAdmin);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void searchAdmin(String query) {
        databaseReference.orderByChild(Constants.ADMIN_LAST_NAME).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Limpiamos la lista para que no nos liste un millon de veces a los administradores
                adminList.clear();

                // En este for recuperamos todos los admins
                for (DataSnapshot ds: snapshot.getChildren()) {
                    // Obtenemos los datos de firebase
                    Admin admin = ds.getValue(Admin.class); // Importante la clase Admin y la DB en firebase deben ser iguales
                    assert admin != null;
                    String fullName = admin.getNombre() + " " +admin.getApellido();

                    if (!admin.getUID().equals(user.getUid())) {
                        // Comprobamos que sea lo que estamos buscando
                        if (admin.getNombre().toLowerCase().contains(query.toLowerCase()) ||
                                admin.getApellido().toLowerCase().contains(query.toLowerCase()) ||
                                admin.getEmail().toLowerCase().contains(query.toLowerCase()) ||
                                fullName.toLowerCase().contains(query.toLowerCase())) {
                            // Añadimos un administrador a la lista
                            adminList.add(admin);
                        }
                    }

                    // Creamos un adaptador para cada elemento de la lista
                    adapterAdmin = new AdapterAdmin(getActivity(), adminList);
                    rvAdmins.setAdapter(adapterAdmin);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        // Inflamos el menú
        inflater.inflate(R.menu.menu_search, menu);
        // Enlazamos el item del menu_search
        MenuItem search = menu.findItem(R.id.menu_search);

        // Para que tenga la acción de buscar
        SearchView searchView = (SearchView) search.getActionView(); // importante el paquete que si importa debe ser androidx no otro (import androidx.appcompat.widget.SearchView;)

        // Para que escuche mientras se escriba algo en el buscador
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Se llama cuando el usuario le da click en el botón de buscar
                if (!query.isEmpty()) {
                    // Si la consulta no esta vacia busca a los admins
                    searchAdmin(query);
                } else {
                    // Si la consulta esta vacia lista a todos los admins
                    listAdmins();
                }

                return false;
            }

            @Override
            public boolean onQueryTextChange(String query) {
                // Se llama este método cuando la búsqueda se vaya actualizando según vayamos escribiendo
                if (!query.isEmpty()) {
                    // Si la consulta no esta vacia busca a los admins
                    searchAdmin(query);
                } else {
                    // Si la consulta esta vacia lista a todos los admins
                    listAdmins();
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

