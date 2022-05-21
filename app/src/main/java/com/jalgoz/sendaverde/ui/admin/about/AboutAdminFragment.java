package com.jalgoz.sendaverde.ui.admin.about;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.jalgoz.sendaverde.R;

public class AboutAdminFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_about_admin, container, false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}