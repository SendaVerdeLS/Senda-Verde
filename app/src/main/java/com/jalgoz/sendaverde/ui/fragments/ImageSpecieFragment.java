package com.jalgoz.sendaverde.ui.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentImageSpecieBinding;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.ui.user.qr.QRFragment;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ImageSpecieFragment extends Fragment {

    private FragmentImageSpecieBinding binding;
    private TextView tvSpecie, tvNameSci, tvName, tvLabelName;
    private ShapeableImageView ivSpecie;
    private String image, nameSci, specie, name, type;
    private RelativeLayout contentEmpty;
    private ConstraintLayout content;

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
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        contentEmpty = binding.contentEmpty;
        content = binding.content;
        ivSpecie = binding.ivSpecie;

        tvSpecie = binding.tvSpecie;
        tvNameSci = binding.tvNameSci;
        tvName = binding.tvName;
        tvLabelName = binding.tvLabelName;

        contentEmpty.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);

        // Si inicio sesión mostramos el contenido de admin
        if (user != null) showAdmin();
        else showUser();
    }

    private void showAdmin() {
        if (getArguments() != null) {
            image = getArguments().getString(Constants.SPECIE_IMAGE);
            specie = getArguments().getString(Constants.SPECIE);
            nameSci = getArguments().getString(Constants.SPECIE_NAME_SCI);
            type = getArguments().getString(Constants.SPECIE_TYPE_DATA);

            if (type.equals(getString(R.string.text_animal))) name = getArguments().getString(Constants.SPECIE_NAME);

            setData();
        }
    }

    private void showUser() {
        List<Species> speciesList;
        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
            speciesList = singletonSpecies.getSpeciesList();

            image = speciesList.get(Constants.ZERO).getImagen();
            specie = speciesList.get(Constants.ZERO).getEspecie();
            nameSci = speciesList.get(Constants.ZERO).getNombreCientifico();
            type = speciesList.get(Constants.ZERO).getTipoDato();

            if (type.equals(getString(R.string.text_animal))) name = speciesList.get(Constants.ZERO).getNombre();

            setData();
        } else {
            content.setVisibility(View.GONE);
            contentEmpty.setVisibility(View.VISIBLE);
        }
    }

    @SuppressLint("SetTextI18n")
    private void setData() {
        TextView tvLabelNameSci = binding.tvLabelNameSci;
        TextView tvLabelSpecie = binding.tvLabelSpecie;

        tvLabelSpecie.setText(getString(R.string.text_specie)+ ": ");
        tvSpecie.setText(specie);

        tvLabelNameSci.setText(getString(R.string.text_name_sci) + ": ");
        tvNameSci.setText(nameSci);

        if (type.equals(getString(R.string.text_animal))) {
            tvName.setVisibility(View.VISIBLE);
            tvLabelName.setVisibility(View.VISIBLE);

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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}