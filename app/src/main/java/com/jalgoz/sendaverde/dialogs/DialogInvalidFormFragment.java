package com.jalgoz.sendaverde.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentDialogInvalidFormBinding;

public class DialogInvalidFormFragment extends DialogFragment {

    private Activity activity;
    private TextView titleDialogInvalidForm, messageDialogInvalidForm;
    private MaterialButton mdPossitiveButtonInvalidForm;
    private String message, title;

    private FragmentDialogInvalidFormBinding binding;

    public DialogInvalidFormFragment (int titleId, String message, Context context) {
        this.title = context.getString(titleId);
        this.message = message;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return createDialog();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        if (context instanceof  Activity) {
            this.activity = (Activity) context;
        } else {
            throw  new RuntimeException(context.toString());
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentDialogInvalidFormBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        return view;
    }

    private AlertDialog createDialog () {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        LayoutInflater inflater = getActivity().getLayoutInflater();
        View v = inflater.inflate(R.layout.fragment_dialog_invalid_form, null);
        builder.setView(v);

        titleDialogInvalidForm = v.findViewById(R.id.title_dialog_invalid_form);
        messageDialogInvalidForm = v.findViewById(R.id.message_dialog_invalid_form);
        mdPossitiveButtonInvalidForm = v.findViewById(R.id.mb_possitive_button_invalid_form);

        titleDialogInvalidForm.setText(title);
        messageDialogInvalidForm.setText(message);

        mdPossitiveButtonInvalidForm.setOnClickListener(view -> dismiss());

        return builder.create();
    }
}