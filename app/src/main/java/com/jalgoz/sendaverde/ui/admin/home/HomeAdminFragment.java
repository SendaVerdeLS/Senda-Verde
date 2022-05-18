package com.jalgoz.sendaverde.ui.admin.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentHomeAdminBinding;

public class HomeAdminFragment extends Fragment {

    private FragmentHomeAdminBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHomeAdminBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        return view;
    }

    private void init () {
        FloatingActionButton fab;

        fab = binding.fab;

        fab.setOnClickListener(fabListener);
    }

    private final View.OnClickListener fabListener = view -> {
        startActivity(new Intent(getActivity(), AddSpeciesActivity.class));
    };
}