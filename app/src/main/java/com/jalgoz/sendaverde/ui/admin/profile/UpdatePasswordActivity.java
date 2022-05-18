package com.jalgoz.sendaverde.ui.admin.profile;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.jalgoz.sendaverde.MainActivity;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.ActivityUpdatePasswordBinding;
import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Validators;

import java.util.HashMap;

public class UpdatePasswordActivity extends AppCompatActivity {

    private ActivityUpdatePasswordBinding binding;
    private FirebaseUser user;
    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private TextInputEditText etCurrentPassword, etNewPassword;
    private String currentPassword;
    private TextInputLayout tilCurrentPassword, tilNewPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdatePasswordBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

        init();
    }

    private void init() {
        MaterialButton btnUpdatePassword;

        ActionBar actionBar = getSupportActionBar();
        assert actionBar != null;

        actionBar.setTitle(R.string.text_update_password);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);

        btnUpdatePassword = binding.btnUpdatePassword;
        etCurrentPassword = binding.etCurrentPassword;
        etNewPassword = binding.etNewPassword;
        tilNewPassword = binding.tilNewPassword;
        tilCurrentPassword = binding.tilCurrentPassword;

        Query query = databaseReference.orderByChild(Constants.ADMIN_UID).equalTo(user.getUid());

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot ds: snapshot.getChildren()) {
                    currentPassword = ds.child(Constants.ADMIN_PASSWORD).getValue().toString();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        Validators.passwordTextChangeListener(etCurrentPassword, tilCurrentPassword, this);
        Validators.passwordTextChangeListener(etNewPassword, tilNewPassword, this);

        btnUpdatePassword.setOnClickListener(btnUpdatePasswordListener);
    }

    private final View.OnClickListener btnUpdatePasswordListener = view-> {
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();

        if (!currentPassword.isEmpty() && !newPassword.isEmpty() && currentPassword.equals(this.currentPassword) && !newPassword.equals(currentPassword)) {
            updatePassword(currentPassword, newPassword);
        } else {
            Toast.makeText(UpdatePasswordActivity.this, this.currentPassword, Toast.LENGTH_SHORT).show();
            DialogInvalidFormFragment dialog = new DialogInvalidFormFragment(R.string.error, invalidForm(), this);
            dialog.show(getSupportFragmentManager(), getString(R.string.dialog_tag));
        }
    };

    private String invalidForm() {
        String message = "";

        if (tilCurrentPassword.getHelperText() != null) message = getString(R.string.current_password) + ": " + tilCurrentPassword.getHelperText();
        else if (!etCurrentPassword.getText().toString().trim().equals(this.currentPassword)) {
            tilCurrentPassword.setHelperText(getString(R.string.current_password_wrong));
            message += "\n" + getString(R.string.current_password) + ": " + tilCurrentPassword.getHelperText();
        }

        if (tilNewPassword.getHelperText() != null) message += "\n" + getString(R.string.new_password) + ": " + tilNewPassword.getHelperText();
        else if (etCurrentPassword.getText().toString().trim().equals(etNewPassword.getText().toString().trim())) {
            tilNewPassword.setHelperText(getString(R.string.new_password_equal_old_one));
            message += "\n" + getString(R.string.new_password) + ": " + tilNewPassword.getHelperText();
        }

        return message;
    }

    private void updatePassword(String currentPassword, String newPassword) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.show();
        progressDialog.setTitle(getString(R.string.text_updating));
        progressDialog.setMessage(getString(R.string.wait_please));
        progressDialog.setCancelable(false);

        // Para poder actualizar la contraseña necesitamos reautenticarnos con AuthCredential
        AuthCredential authCredential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);

        user.reauthenticate(authCredential).addOnSuccessListener(unused -> {
            user.updatePassword(newPassword).addOnSuccessListener(unused1 -> {
                HashMap<String, Object> password = new HashMap<>();
                password.put(Constants.ADMIN_PASSWORD, newPassword);

                databaseReference.child(user.getUid()).updateChildren(password).addOnSuccessListener(unused2 -> {
                    Toast.makeText(UpdatePasswordActivity.this, getString(R.string.successful_updated), Toast.LENGTH_SHORT).show();
                }).addOnFailureListener(e -> {
                    Toast.makeText(UpdatePasswordActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                });

                auth.signOut();
                startActivity(new Intent(UpdatePasswordActivity.this, MainActivity.class));
                progressDialog.dismiss();
                finish();
            }).addOnFailureListener(e -> {
                Toast.makeText(UpdatePasswordActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        /*overridePendingTransition(R.anim.slide_out_left, R.anim.slide_in_right);*/
        return super.onSupportNavigateUp();
    }
}