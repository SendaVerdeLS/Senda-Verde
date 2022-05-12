package com.jalgoz.sendaverde.ui.admin.listadmin;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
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
    private GridLayoutManager gridLayoutManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Importante declararlos en el onCreate para que no salte error
        adminList = new ArrayList<>();
        gridLayoutManager = new GridLayoutManager(getActivity(), 1);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentListAdminBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        return view;
    }

    private void init() {
        adapterAdmin = new AdapterAdmin(getActivity(), adminList);
        rvAdmins = binding.rvAdmins;
        rvAdmins.setLayoutManager(gridLayoutManager);

        listAdmins();
    }

    private void listAdmins() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);

        databaseReference.orderByChild("lastName").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                adminList.clear();
                for (DataSnapshot ds: snapshot.getChildren()) {
                    // Obtenemos los datos de firebase
                    Admin admin = ds.getValue(Admin.class); // Importante la clase Admin y la DB en firebase deben ser iguales

                    // Añadimos un administrador a la lista
                    adminList.add(admin);

                    // Creamos un adaptador para cada elemento de la lista
                    adapterAdmin = new AdapterAdmin(getActivity(), adminList);
                    rvAdmins.setAdapter(adapterAdmin);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}

