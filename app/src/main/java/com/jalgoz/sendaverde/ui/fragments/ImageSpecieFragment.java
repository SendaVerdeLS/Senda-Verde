package com.jalgoz.sendaverde.ui.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.imageview.ShapeableImageView;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentImageSpecieBinding;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

public class ImageSpecieFragment extends Fragment {

    private FragmentImageSpecieBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentImageSpecieBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        // Inflate the layout for this fragment
        return view;
    }

    private void init() {
        ShapeableImageView ivSpecie = binding.ivSpecie;
        TextView tvSpecie = binding.tvSpecie;
        TextView tvNameSci = binding.tvNameSci;
        TextView tvName = binding.tvName;
        TextView tvLabelName = binding.tvLabelName;
        TextView tvLabelNameSci = binding.tvLabelNameSci;
        TextView tvLabelSpecie = binding.tvLabelSpecie;

        String image, nameSci, specie;

        if (getArguments() != null) {
            image = getArguments().getString(Constants.SPECIE_IMAGE);
            specie = getArguments().getString(Constants.SPECIE);
            nameSci = getArguments().getString(Constants.SPECIE_NAME_SCI);

            tvLabelSpecie.setText(getString(R.string.text_specie)+ ": ");
            tvSpecie.setText(specie);

            tvLabelNameSci.setText(getString(R.string.text_name_sci) + ": ");
            tvNameSci.setText(nameSci);

            if (getArguments().getString(Constants.SPECIE_TYPE_DATA).equals(getString(R.string.text_animal))) {
                tvName.setVisibility(View.VISIBLE);
                tvLabelName.setVisibility(View.VISIBLE);
                String name = getArguments().getString(Constants.SPECIE_NAME);
                tvLabelName.setText(getString(R.string.text_name)+ ": ");
                tvName.setText(name);
            } else {
                tvName.setVisibility(View.GONE);
                tvLabelName.setVisibility(View.GONE);
            }

            try {
                Picasso.get().load(image).placeholder(R.drawable.img).fit().into(ivSpecie);
            } catch (Exception e) {
                Picasso.get().load(R.drawable.img).into(ivSpecie);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}