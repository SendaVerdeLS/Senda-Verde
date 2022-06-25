package com.jalgoz.sendaverde.ui.admin.profile;

import static com.jalgoz.sendaverde.utils.Validators.phoneTextChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.textChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.validPhone;
import static com.jalgoz.sendaverde.utils.Validators.validText;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.snackbar.Snackbar;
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
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.jalgoz.sendaverde.MainActivity;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentProfileBinding;
import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.models.Admin;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;
import com.jalgoz.sendaverde.utils.Validators;
import com.squareup.picasso.Picasso;
import com.google.android.gms.tasks.*;

import java.util.HashMap;
import java.util.Objects;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private TextInputLayout tilName, tilLastName, tilPhone, tilRole;
    private TextInputEditText etName, etLastName, etRole, etPhone, etEmail;
    private FirebaseUser user;
    private DatabaseReference databaseReference;

    private Uri pathUriImage;
    private ProgressDialog progressDialog;
    private String password;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        // Inflate the layout for this fragment
        return view;
    }

    private void init () {
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);
        TextInputEditText etDate;
        ShapeableImageView ivAdmin;
        MaterialButton btnUpdate, btnUpdatePassword, btnDelete;

        FirebaseAuth auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        etName = binding.etName;
        etLastName = binding.etLastName;
        etRole = binding.etRole;
        etPhone = binding.etPhone;
        etEmail = binding.etEmail;
        etDate = binding.etDate;
        ivAdmin = binding.ivAdmin;
        tilName = binding.tilName;
        tilLastName = binding.tilLastName;
        tilPhone = binding.tilPhone;
        tilRole = binding.tilRole;

        textChangeListener(etName, tilName, getActivity(), getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);
        textChangeListener(etLastName, tilLastName, getActivity(), getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);
        textChangeListener(etRole, tilRole, getActivity(), getResources().getInteger(R.integer.max_text), Constants.ZERO, false);
        phoneTextChangeListener(etPhone, tilPhone, getActivity());

        btnUpdate = binding.btnUpdate;
        btnUpdatePassword = binding.btnUpdatePassword;
        //btnDelete = binding.btnDelete;

        assert user != null;
        databaseReference.child(user.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String photo = snapshot.child(Constants.ADMIN_PHOTO).getValue().toString();
                    String name = snapshot.child(Constants.ADMIN_NAME).getValue().toString();
                    String lastName = snapshot.child(Constants.ADMIN_LAST_NAME).getValue().toString();
                    String role = snapshot.child(Constants.ADMIN_ROLE).getValue().toString();
                    String phone = snapshot.child(Constants.ADMIN_PHONE).getValue().toString();
                    String email = snapshot.child(Constants.ADMIN_EMAIL).getValue().toString();
                    String dateCreation = snapshot.child(Constants.ADMIN_DATE_CREATION).getValue().toString();
                    password = snapshot.child(Constants.ADMIN_PASSWORD).getValue().toString();

                    etName.setText(name);
                    etLastName.setText(lastName);
                    etEmail.setText(email);
                    etPhone.setText(phone);
                    etDate.setText(dateCreation);
                    etRole.setText(role);

                    try {
                        Picasso.get().load(photo).placeholder(R.drawable.user).centerCrop().fit().into(ivAdmin);
                    } catch (Exception e) {
                        Picasso.get().load(R.drawable.user).centerCrop().fit().into(ivAdmin);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        progressDialog = new ProgressDialog(getActivity());
        progressDialog.setCancelable(false);

        ivAdmin.setOnClickListener(ivAdminListener);

        btnUpdate.setOnClickListener(btnUpdateListener);
        btnUpdatePassword.setOnClickListener(btnUpdatePasswordListener);
        //btnDelete.setOnClickListener(btnDeleteListener);
    }

    // Obtenemos los permisos para usar la cámara
    private final ActivityResultLauncher<String> requestPermissionCamera =
            registerForActivityResult( new ActivityResultContracts.RequestPermission(), isGrated-> {
                if (isGrated) {
                    chooseImageCamera();
                } else {
                    Toast.makeText(getActivity(), getString(R.string.permission_denied), Toast.LENGTH_SHORT).show();
                }
            });

    // Obtenemos los permisos para usar la galeria
    private final ActivityResultLauncher<String> requestPermissionGallery =
            registerForActivityResult( new ActivityResultContracts.RequestPermission(), isGrated-> {
                if (isGrated) {
                    chooseImageGallery();
                } else {
                    Toast.makeText(getActivity(), getString(R.string.permission_denied), Toast.LENGTH_SHORT).show();
                }
            });

    // Obtenemos el resultado al tomar foto de la cámara
    private final ActivityResultLauncher<Intent> getImageCamera = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                                if (result.getResultCode() == Activity.RESULT_OK) {
                                    updateImage(pathUriImage);
                                    progressDialog.setTitle(getString(R.string.text_updating));
                                    progressDialog.setMessage(getString(R.string.wait_please));
                                    progressDialog.show();
                                } else {
                                    Toast.makeText(getActivity(), getString(R.string.cancel_user), Toast.LENGTH_SHORT).show();
                                }
                        }
                    }
            );

    // Obtenemos la foto de la galeria
    private final ActivityResultLauncher<Intent> getImageGallery = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        pathUriImage = data.getData();
                        updateImage(pathUriImage);
                        progressDialog.setTitle(R.string.text_updating);
                        progressDialog.setMessage(getString(R.string.wait_please));
                        progressDialog.show();
                    } else {
                        Toast.makeText(getActivity(), getString(R.string.cancel_user), Toast.LENGTH_SHORT).show();
                    }
                }
            });

    // Subimos la foto por la galeria o la cámara
    private final View.OnClickListener ivAdminListener = view -> {
        String[] options = {getString(R.string.text_camera), getString(R.string.text_gallery)};

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(R.string.choose_image);
        builder.setItems(options, (dialogInterface, i) -> {
            if (i == 0) {
                // Preguntamos si tenemos permisos para usar la cámara
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ) {
                    requestPermissionCamera.launch(Manifest.permission.CAMERA);
                } else if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissionGallery.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                } else {
                    chooseImageCamera();
                }
            } else if (i == 1) {
                if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    chooseImageGallery();
                } else {
                    requestPermissionGallery.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                }
            }
        });

        builder.create().show();
    };

    // Actualizamos los campos
    private final View.OnClickListener btnUpdateListener = view -> {
        boolean isValidName, isValidLastName, isValidPhone, isValidRole;
        isValidName = tilName.getHelperText() == null;
        isValidLastName = tilLastName.getHelperText() == null;
        isValidPhone = tilPhone.getHelperText() == null;
        isValidRole = tilRole.getHelperText() == null;

        int phone;
        String role;
        String name = etName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();

        if (!etPhone.getText().toString().isEmpty()) {
            phone = Integer.parseInt(etPhone.getText().toString().trim());
        } else {
            phone = 0;
        }

        if (!etRole.getText().toString().isEmpty()) {
            role = etRole.getText().toString().trim();
        } else {
            role = "";
        }

        if (isValidName && isValidLastName && isValidPhone && isValidRole) {
            updateAdmin(name, lastName, phone, role);
        } else {
            DialogInvalidFormFragment dialogoInvalidFormFragment = new DialogInvalidFormFragment(R.string.verify_form, invalidForm(), getContext());
            dialogoInvalidFormFragment.show(getActivity().getSupportFragmentManager(), getString(R.string.dialog_tag));
        }
    };

    private void updateAdmin(String name, String lastName, int phone, String role) {
        HashMap<String, Object> update = new HashMap<>();
        update.put(Constants.ADMIN_NAME, name);
        update.put(Constants.ADMIN_LAST_NAME, lastName);
        update.put(Constants.ADMIN_PHONE, phone);
        update.put(Constants.ADMIN_ROLE, role);

        databaseReference.child(user.getUid()).updateChildren(update).addOnSuccessListener(unused -> {
            snackbar(getString(R.string.admin_updated));
        }).addOnFailureListener(e -> Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Actualizamos la contraseña
    private final View.OnClickListener btnUpdatePasswordListener = view -> {
        Intent intent = new Intent(getActivity(), UpdatePasswordActivity.class);
        startActivity(intent);
        /*Objects.requireNonNull(getActivity()).overridePendingTransition(R.anim.fui_slide_in_right, R.anim.fui_slide_out_left);*/
    };

    // Todo: No eliminar al usuario solo desactivarlo
    // Eliminamos la cuenta
    private final View.OnClickListener btnDeleteListener = view -> {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(R.string.question_delete).setMessage(R.string.message_delete);

        builder.setPositiveButton(R.string.si, (dialogInterface, i) -> {
            AuthCredential credential = EmailAuthProvider.getCredential(etEmail.getText().toString().trim(), password);

            user.reauthenticate(credential).addOnCompleteListener(task -> {
                user.delete().addOnCompleteListener(task1 -> {
                    if (task1.isSuccessful()) {
                        databaseReference.child(user.getUid()).removeValue();
                        startActivity(new Intent(getActivity(), MainActivity.class));
                        Toast.makeText(getActivity(), getString(R.string.successful_deleted), Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            });
        });
        builder.setNegativeButton(R.string.no, (dialogInterface, i) -> {});

        builder.show().create();
    };

    // Subimos la foto por la cámara
    private void chooseImageCamera() {
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.Images.Media.TITLE, getString(R.string.temporal_image));
        contentValues.put(MediaStore.Images.Media.DESCRIPTION, getString(R.string.temporal_description));
        pathUriImage = (Objects.requireNonNull(getActivity())).getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);

        // Actividad para abrir la cámara
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        // La foto que tomemos se asignara a pathUriImage
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, pathUriImage);
        getImageCamera.launch(cameraIntent);
    }

    // Subimos la foto por la galeria
    private void chooseImageGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");

        getImageGallery.launch(intent);
    }

    private void updateImage(Uri pathUriImage) {
        String pathFileStorage = Constants.STORAGE_ADMIN + user.getUid();
        StorageReference storageReference = FirebaseStorage.getInstance().getReference().child(pathFileStorage);

        storageReference.putFile(pathUriImage).addOnSuccessListener(taskSnapshot -> {
            // Tratamos de obtener la ruta donde se guardo la imagen
            Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();

            while (!uriTask.isSuccessful());

            // Obtemos la ruta donde se guardo la imagen
            Uri savedImagePath = uriTask.getResult();

            HashMap<String, Object> result = new HashMap<>();
            result.put(Constants.ADMIN_PHOTO, savedImagePath.toString());

            databaseReference.child(user.getUid()).updateChildren(result).addOnSuccessListener(avoid -> {
                progressDialog.dismiss();
                snackbar(getString(R.string.image_updated));
            }).addOnFailureListener(error -> {
                progressDialog.dismiss();
            });
        }).addOnFailureListener(error -> {
            progressDialog.dismiss();
            Toast.makeText(getActivity(), error.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void snackbar(String message) {
        Snackbar snackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG);
        snackbar.show();
    }

    private String invalidForm() {
        String message = "";

        if (tilName.getHelperText() != null) message = getString(R.string.text_name) + ": " + tilName.getHelperText();
        if (tilLastName.getHelperText() != null) message += "\n" + getString(R.string.text_last_name) + ": " + tilLastName.getHelperText();
        if (tilPhone.getHelperText() != null) message += "\n" + getString(R.string.text_phone) + ": " + tilPhone.getHelperText();
        if (tilRole.getHelperText() != null) message += "\n" + getString(R.string.text_role) + ": " + tilRole.getHelperText();

        return message;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}