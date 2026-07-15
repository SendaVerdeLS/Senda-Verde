package com.jalgoz.sendaverde.ui.admin.about;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.jalgoz.sendaverde.databinding.FragmentAboutAdminBinding;

public class AboutAdminFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        FragmentAboutAdminBinding binding = FragmentAboutAdminBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        Button openLinkButton = binding.btnLink;
        openLinkButton.setOnClickListener(v -> {
            String url = "https://goqr.me/#";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });

        // Inflate the layout for this fragment
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}