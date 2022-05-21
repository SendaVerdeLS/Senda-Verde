package com.jalgoz.sendaverde.ui.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentHomeAdminBinding;
import com.jalgoz.sendaverde.databinding.FragmentHomeSpecieBinding;

public class HomeSpecieFragment extends Fragment {

    private FragmentHomeSpecieBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHomeSpecieBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        // Inflate the layout for this fragment
        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}