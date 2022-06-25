package com.jalgoz.sendaverde.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentDialogImageBinding;
import com.jalgoz.sendaverde.databinding.FragmentDialogInvalidFormBinding;

public class DialogImageFragment extends DialogFragment {

    public DialogImageFragment () {

    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return createDialog();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        if (context instanceof Activity) {
            Activity activity = (Activity) context;
        } else {
            throw  new RuntimeException(context.toString());
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        FragmentDialogImageBinding binding = FragmentDialogImageBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        return view;
    }

    private AlertDialog createDialog () {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        LayoutInflater inflater = getActivity().getLayoutInflater();
        View v = inflater.inflate(R.layout.fragment_dialog_image, null);
        builder.setView(v);

        MaterialButton mdPossitiveButtonInvalidForm = v.findViewById(R.id.mb_possitive_button_invalid_form);

        mdPossitiveButtonInvalidForm.setOnClickListener(view -> dismiss());

        return builder.create();
    }
}