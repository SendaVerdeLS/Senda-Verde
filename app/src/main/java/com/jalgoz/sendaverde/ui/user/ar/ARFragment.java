package com.jalgoz.sendaverde.ui.user.ar;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.google.android.material.button.MaterialButton;
import com.jalgoz.sendaverde.databinding.FragmentARBinding;
import com.jalgoz.sendaverde.models.SingletonSpecies;
// import com.unity3d.player.UnityPlayerActivity;

public class ARFragment extends Fragment {

    private FragmentARBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentARBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        // Inflate the layout for this fragment
        return view;
    }

    private void init() {
        MaterialButton btnAR = binding.btnAR;
        /*btnAR.setOnClickListener(btnARListener);*/

        RelativeLayout contentEmpty = binding.contentEmpty;
        LinearLayout content = binding.content;

        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
            contentEmpty.setVisibility(View.GONE);
            content.setVisibility(View.VISIBLE);
        } else {
            content.setVisibility(View.GONE);
            contentEmpty.setVisibility(View.VISIBLE);
        }
    }

    /*private final View.OnClickListener btnARListener = view -> {
        Intent intent = new Intent(getActivity(), UnityPlayerActivity.class);
        startActivity(intent);
    };*/

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}