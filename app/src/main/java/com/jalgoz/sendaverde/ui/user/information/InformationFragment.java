package com.jalgoz.sendaverde.ui.user.information;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentInformationBinding;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class InformationFragment extends Fragment {

    private FragmentInformationBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentInformationBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
            List<Species> speciesList = singletonSpecies.getSpeciesList();

        }

        // Inflate the layout for this fragment
        return view;
    }

    private void init () {

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}