package com.jalgoz.sendaverde.ui.admin.addadmin;

import static com.jalgoz.sendaverde.utils.Validators.emailTextChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.passwordTextChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.phoneTextChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.textChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.validText;
import static com.jalgoz.sendaverde.utils.Validators.validPhone;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.jalgoz.sendaverde.MainActivity;
import com.jalgoz.sendaverde.MainActivityAdmin;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentAddAdminBinding;

import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.models.Admin;
import com.jalgoz.sendaverde.ui.admin.home.HomeAdminFragment;
import com.jalgoz.sendaverde.ui.admin.listadmin.ListAdminFragment;
import com.jalgoz.sendaverde.ui.fragments.HomeSpecieFragment;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;
import com.google.android.gms.tasks.*;

import java.util.HashMap;

public class AddAdminFragment extends Fragment {

    private FragmentAddAdminBinding binding;

    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private StorageReference storageReference;

    private Uri pathFileUri;

    private TextInputLayout tilName, tilLastName, tilEmail, tilPassword, tilPhone, tilRole;
    private TextInputEditText etName, etLastName, etEmail, etPassword, etPhone, etRole;
    private ShapeableImageView imgAdmin;
    private MaterialButton btnAddAdmin;
    private ProgressDialog progressDialog;
    private AutoCompleteTextView actvLevel;

    private String pathPhoto;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAddAdminBinding.inflate(inflater, container, false); // recibie le inflador / donde se inflara / attachroot
        View root = binding.getRoot();

        // Inicializamos los componentes
        init();

        // Validamos los datos ingresados en real-time, los validadores estan en la clase utils.Validators.java
        textChangeListener(etName, tilName, getActivity(), getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);
        textChangeListener(etLastName, tilLastName, getActivity(), getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);
        textChangeListener(etRole, tilRole, getActivity(), getResources().getInteger(R.integer.max_text), Constants.ZERO, false);
        emailTextChangeListener(etEmail, tilEmail, getActivity());
        passwordTextChangeListener(etPassword, tilPassword, getActivity());
        phoneTextChangeListener(etPhone, tilPhone, getActivity());

        // Controlamos el evento del click y que los datos esten correctos
        btnAddAdmin.setOnClickListener(btnAddAdminListener);

        imgAdmin.setOnClickListener(imgAdminListener);

        // Inflate the layout for this fragment
        return root;
    }

    private void init () {
        TextInputLayout tilLevel = binding.tilLevel;
        TextView tvDate = binding.tvDate;
        actvLevel = binding.actvLevel;

        String[] type = new String[] {getString(R.string.admin), getString(R.string.super_admin)};
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(getActivity(), R.layout.dropdown_menu, type);
        actvLevel.setAdapter(arrayAdapter);

        // Inicializamos y creamos las referencias necesarias para Firebase
        auth = FirebaseAuth.getInstance();

        // Apuntamos a la base de datos de adminstrador
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);

        // Obtenemos la refencia del almacenamiento de firebase
        storageReference = FirebaseStorage.getInstance().getReference();

        FirebaseUser user = auth.getCurrentUser();

        databaseReference.child(user.getUid()).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (Integer.parseInt(task.getResult().child(Constants.ADMIN_LEVEL).getValue().toString()) == Constants.SUPER_ADMIN) {
                    tilLevel.setVisibility(View.VISIBLE);
                } else if (Integer.parseInt(task.getResult().child(Constants.ADMIN_LEVEL).getValue().toString()) == Constants.ADMIN) {
                    tilLevel.setVisibility(View.GONE);
                }
            }
        });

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

        imgAdmin = binding.imgAdmin;

        btnAddAdmin = binding.btnAddAdmin;

        progressDialog = new ProgressDialog(getActivity());
        progressDialog.setTitle(getString(R.string.wait_please));
        progressDialog.setMessage(getString(R.string.enrolling_admin));
        progressDialog.setCancelable(false);
    }

    private ActivityResultLauncher<Intent> getImageGallery = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();

                        pathFileUri = data.getData();

                        imgAdmin.setImageURI(pathFileUri);
                    } else {
                        snackBarGallery(R.string.selected_anything, R.string.try_again);
                    }
                }
            });

    private final View.OnClickListener imgAdminListener = view -> {
        openGallery();
    };

    private final View.OnClickListener btnAddAdminListener = view -> {
        String val = actvLevel.getText().toString().trim();
        int level = val.equals(getString(R.string.admin)) ? Constants.ADMIN : Constants.SUPER_ADMIN;

        boolean isValidName, isValidLastName, isValidEmail, isValidPassword, isValidPhone, isValidRole;
        isValidName = tilName.getHelperText() == null;
        isValidLastName = tilLastName.getHelperText() == null;
        isValidEmail = tilEmail.getHelperText() == null;
        isValidPassword = tilPassword.getHelperText() == null;
        isValidPhone = tilPhone.getHelperText() == null;
        isValidRole = tilRole.getHelperText() == null;

        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        int phone;
        String role;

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

        if (isValidName && isValidLastName && isValidEmail && isValidPassword && isValidPhone && isValidRole) {
            createAdmin(email, pass, name, lastName, Methods.currentDate(), phone, role, level);
        } else {
            DialogInvalidFormFragment dialogoInvalidFormFragment = new DialogInvalidFormFragment(R.string.verify_form, invalidForm(), getContext());
            dialogoInvalidFormFragment.show(getActivity().getSupportFragmentManager(), getString(R.string.dialog_tag));
        }
    };

    private void uploadImage(Uri pathFileUri, String UID) {
        if (pathFileUri != null) {
            // Apuntamos a la dirección exacta donde se almacenara las imágenes / Ej. Administradores_imagenes/123252254523.jpg
            StorageReference storageReference = this.storageReference.child(Constants.STORAGE_ADMIN + UID);

            // Guardamos la imagen en el almacenamiento y tambien guardaremos los datos ademas de crear al administrador
            storageReference.putFile(pathFileUri).addOnSuccessListener(taskSnapshot -> {
                // Intentamos obtener la dirección donde se guardo la imagen
                Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();

                // Iteramos hasta qu se obtenga de forma exitosa la url
                while (!uriTask.isSuccessful());

                Uri downloadUri = uriTask.getResult(); // Obtenemos la url de la imagen para subirla a la base de datos de administrador como referencia para abrirla luego

                pathPhoto = downloadUri.toString();

                HashMap<String, Object> photo = new HashMap<>();
                photo.put(Constants.ADMIN_PHOTO, pathPhoto);

                databaseReference.child(UID).updateChildren(photo);
            }).addOnFailureListener( expection -> {
                Toast.makeText(getActivity(), expection.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void createAdmin(String email, String pass, String name, String lastName, String date, int phone, String role, int level) {
        progressDialog.show();
        // Creamos al usuario con su email y contraseña, además se creará una base de datos con los datos del administrador
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            // Si el admin fue creado correctamente
            if (task.isSuccessful()) {
                FirebaseUser user = auth.getCurrentUser(); // Obtenemos la referencia del usuario creado

                // Si el admin no es nulo
                assert user != null;

                // Obtenemos el id del admin creado
                String UID = user.getUid();
                pathPhoto = "";

                if (pathFileUri != null) {
                    uploadImage(pathFileUri, UID);
                } else {
                    pathPhoto = "";
                }

                // Instaciamos la clase admin con los datos obtenidos
                Admin admin = new Admin(name, lastName, email, pass, role, phone, level, pathPhoto, date, UID);

                // Ahora si se suben los datos del administrados teniendo como clave el UID y valor lo datos
                databaseReference.child(UID).setValue(admin);

                resetForm();

                progressDialog.dismiss();
            } else {
                snackBar(getString(R.string.something_wrong_try_again));
            }
        }).addOnFailureListener(e -> {
            snackBar(e.toString());
        });
    }

    private String invalidForm() {
        String message = "";

        if (tilName.getHelperText() != null) message = getString(R.string.text_name) + ": " + tilName.getHelperText();
        if (tilLastName.getHelperText() != null) message += "\n" + getString(R.string.text_last_name) + ": " + tilLastName.getHelperText();
        if (tilEmail.getHelperText() != null) message += "\n" + getString(R.string.text_email) + ": " + tilEmail.getHelperText();
        if (tilPassword.getHelperText() != null) message += "\n" + getString(R.string.text_password) + ": " + tilPassword.getHelperText();
        if (tilPhone.getHelperText() != null) message += "\n" + getString(R.string.text_phone) + ": " + tilPhone.getHelperText();
        if (tilRole.getHelperText() != null) message += "\n" + getString(R.string.text_role) + ": " + tilRole.getHelperText();

        return message;
    }

    private void resetForm() {
        imgAdmin.setImageResource(R.drawable.ic_add_image_48);

        etName.setText(null);
        etLastName.setText(null);
        etEmail.setText(null);
        etPassword.setText(null);
        etPhone.setText(null);
        etRole.getText().clear();

        etName.requestFocus();

        auth.signOut();
        sendActivityMain();
    }

    private void sendActivityMain() {
        Toast.makeText(getActivity(), getString(R.string.enroll_successful), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getActivity(), MainActivity.class);
        startActivity(intent);
        getActivity().finish();
    }

    private void snackBar(String message) {
        Snackbar snackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG);
        snackbar.show();
    }

    private void snackBarGallery(int message, int action) {
        Snackbar snackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG);
        snackbar.setAction(action, view -> {
            openGallery();
        });
        snackbar.show();
    }

    private void openGallery() {
        Intent data = new Intent(Intent.ACTION_GET_CONTENT);
        data.setType("image/*");

        getImageGallery.launch(data);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        binding = null;
    }
}