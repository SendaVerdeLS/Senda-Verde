package com.jalgoz.sendaverde.ui.user.login;

import static com.jalgoz.sendaverde.utils.Validators.emailTextChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.passwordTextChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.validEmail;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jalgoz.sendaverde.MainActivityAdmin;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentLoginBinding;
import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.utils.Validators.*;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private FirebaseAuth auth;

    private ProgressDialog progressDialog;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentLoginBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        // Inflate the layout for this fragment
        return view;
    }

    private void init () {
        progressDialog = new ProgressDialog(getActivity());
        progressDialog.setMessage(getString(R.string.logging_in));
        progressDialog.setCancelable(false);

        auth = FirebaseAuth.getInstance();

        tilEmail = binding.tilEmail;
        tilPassword = binding.tilPassword;
        etEmail = binding.etEmail;
        etPassword = binding.etPassword;
        btnLogin = binding.btnLogin;

        btnLogin.setOnClickListener(btnLoginListener);
    }

    private final View.OnClickListener btnLoginListener = view -> {
        if (!etEmail.getText().toString().isEmpty() && !etPassword.getText().toString().isEmpty()) {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            login(email, pass);
        } else {
            DialogInvalidFormFragment dialogInvalidFormFragment = new DialogInvalidFormFragment(R.string.error, getString(R.string.fill_fields), getActivity());
            dialogInvalidFormFragment.show(getActivity().getSupportFragmentManager(), getString(R.string.dialog_tag));
        }
    };

    private void login(String email, String pass) {
        progressDialog.show();

        // Inicio de sesión
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Obtenemos los datos del admin loggeado
                FirebaseUser user = auth.getCurrentUser();
                Intent intent = new Intent(getActivity(), MainActivityAdmin.class);
                startActivity(intent);
                Toast.makeText(getActivity(), getString(R.string.welcome) + " " + user.getEmail() , Toast.LENGTH_SHORT).show();
                getActivity().finish();
            }

            progressDialog.dismiss();
        }).addOnFailureListener(error -> {
            progressDialog.dismiss();
            DialogInvalidFormFragment dialogInvalidFormFragment = new DialogInvalidFormFragment(R.string.error, getString(R.string.wrong_email_or_password), getActivity());
            dialogInvalidFormFragment.show(getActivity().getSupportFragmentManager(), getString(R.string.dialog_tag));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}