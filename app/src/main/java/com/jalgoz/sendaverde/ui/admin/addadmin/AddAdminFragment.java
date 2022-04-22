package com.jalgoz.sendaverde.ui.admin.addadmin;

import static com.jalgoz.sendaverde.utils.Validators.validEmail;
import static com.jalgoz.sendaverde.utils.Validators.validText;
import static com.jalgoz.sendaverde.utils.Validators.validPassword;
import static com.jalgoz.sendaverde.utils.Validators.validPhone;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentAddAdminBinding;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;

public class AddAdminFragment extends Fragment {

    private FragmentAddAdminBinding binding;

    private TextInputLayout tilName, tilLastName, tilEmail, tilPassword, tilPhone, tilRole;
    private TextInputEditText etName, etLastName, etEmail, etPassword, etPhone, etRole;
    private MaterialButton mbAddAdmin;
    private TextView tvDate;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAddAdminBinding.inflate(inflater, container, false); // recibie le inflador / donde se inflara / attachroot
        View root = binding.getRoot();

        // Inicializamos los componentes
        init();

        // Validamos los datos ingresados en real-time, los validadores estan en la clase utils.Validators.java
        nameFocusListener();
        lastNameFocusListener();
        emailFocusListener();
        passwordFocusListener();
        roleFocusListener();
        phoneFocusListener();

        // Controlamos el evento del click y que los datos esten correctos
        mbAddAdmin.setOnClickListener(mbAddAdminListener);

        // Inflate the layout for this fragment
        return root;
    }

    private final View.OnClickListener mbAddAdminListener = view -> {

        boolean validName, validLastName, validEmail, validPassword, validPhone, validRole;
        validName = tilName.getHelperText() == null;
        validLastName = tilLastName.getHelperText() == null;
        validEmail = tilEmail.getHelperText() == null;
        validPassword = tilPassword.getHelperText() == null;
        validPhone = tilPhone.getHelperText() == null;
        validRole = tilRole.getHelperText() == null;

        if (validName && validLastName && validEmail && validPassword && validPhone && validRole) {
            Toast.makeText(getContext(), "Siiiii", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "Nooooo", Toast.LENGTH_SHORT).show();
        }
    };

    private void nameFocusListener() {
        /*etName.setOnFocusChangeListener((view, focused) -> {
            if (!focused) {
                tilName.setHelperText(validText(etName, 50, true));
            }
        });*/

        etName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                tilName.setHelperText(validText(etName, Constants.MAX_TEXT, Constants.MIN_TEXT, true, getContext()));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void lastNameFocusListener() {
        etLastName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                tilLastName.setHelperText(validText(etLastName, Constants.MAX_TEXT, Constants.MIN_TEXT, true, getContext()));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void emailFocusListener() {
        etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                tilEmail.setHelperText(validEmail(etEmail, getContext()));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void passwordFocusListener() {
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                tilPassword.setHelperText(validPassword(etPassword, Constants.MAX_PASSWORD, Constants.MIN_PASSWORD, getContext()));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void roleFocusListener() {
        etRole.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                tilRole.setHelperText(validText(etRole, 24, Constants.MIN_TEXT,false, getContext()));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void phoneFocusListener() {
        etPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                tilPhone.setHelperText(validPhone(etPhone, getContext()));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void init () {
        tvDate = binding.tvDate;

        // Obtenemos la fecha actual
        tvDate.setText(Methods.currentDate());

        tilName = binding.tilName;
        tilLastName = binding.tilLastName;
        tilEmail = binding.tilEmail;
        tilPassword = binding.tilPassword;
        tilPhone = binding.tilPhone;
        tilRole = binding.tilRole;

        etName = binding.etName;
        etLastName = binding.etLastName;
        etEmail = binding.etEmail;
        etPassword = binding.etPassword;
        etPhone = binding.etPhone;
        etRole = binding.etRole;

        mbAddAdmin = binding.mbAddAdmin;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        binding = null;
    }
}