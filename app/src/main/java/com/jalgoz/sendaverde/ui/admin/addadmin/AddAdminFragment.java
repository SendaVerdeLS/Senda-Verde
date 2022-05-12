package com.jalgoz.sendaverde.ui.admin.addadmin;

import static com.jalgoz.sendaverde.utils.Validators.emailTextChangeListener;
import static com.jalgoz.sendaverde.utils.Validators.passwordTextChangeListener;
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
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentAddAdminBinding;

import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.models.Admin;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;
import com.google.android.gms.tasks.*;

public class AddAdminFragment extends Fragment {

    private FragmentAddAdminBinding binding;

    private FirebaseAuth auth;
    private DatabaseReference databaseReference;
    private StorageReference storageReference;

    private Uri pathFileUri;

    private TextInputLayout tilName, tilLastName, tilEmail, tilPassword, tilPhone, tilRole;
    private TextInputEditText etName, etLastName, etEmail, etPassword, etPhone, etRole;
    private ImageView imgAdmin;
    private MaterialButton btnAddAdmin;
    private TextView tvDate;
    private ProgressDialog progressDialog;

    private String stringUri;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAddAdminBinding.inflate(inflater, container, false); // recibie le inflador / donde se inflara / attachroot
        View root = binding.getRoot();

        // Inicializamos los componentes
        init();

        // Validamos los datos ingresados en real-time, los validadores estan en la clase utils.Validators.java
        nameTextChangeListener();
        lastNameTextChangeListener();
        emailTextChangeListener(etEmail, tilEmail, getContext());
        passwordTextChangeListener(etPassword, tilPassword, getContext());
        roleTextChangeListener();
        phoneTextChangeListener();

        // Controlamos el evento del click y que los datos esten correctos
        btnAddAdmin.setOnClickListener(btnAddAdminListener);

        imgAdmin.setOnClickListener(imgAdminListener);

        // Inflate the layout for this fragment
        return root;
    }

    private void init () {
        tvDate = binding.tvDate;

        // Inicializamos y creamos las referencias necesarias para Firebase
        auth = FirebaseAuth.getInstance();
        // Apuntamos a la base de datos de adminstrador
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);

        // Obtenemos la refencia del almacenamiento de firebase
        storageReference = FirebaseStorage.getInstance().getReference();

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

        boolean isValidName, isValidLastName, isValidEmail, isValidPassword, isValidPhone, isValidRole;
        isValidName = tilName.getHelperText() == null;
        isValidLastName = tilLastName.getHelperText() == null;
        isValidEmail = tilEmail.getHelperText() == null;
        isValidPassword = tilPassword.getHelperText() == null;
        isValidPhone = tilPhone.getHelperText() == null;
        isValidRole = tilRole.getHelperText() == null;

        String email = etEmail.getText().toString();
        String pass = etPassword.getText().toString();
        String name = etName.getText().toString();
        String lastName = etLastName.getText().toString();
        int phone;
        String role;

        if (!etPhone.getText().toString().isEmpty()) {
            phone = Integer.parseInt(etPhone.getText().toString());
        } else {
            phone = 0;
        }

        if (!etRole.getText().toString().isEmpty()) {
            role = etRole.getText().toString();
        } else {
            role = "";
        }

        if (isValidName && isValidLastName && isValidEmail && isValidPassword && isValidPhone && isValidRole) {
            uploadImage(email, pass, name, lastName, Methods.currentDate(), phone, role, Constants.SUPER_ADMIN);
        } else {
            /*builder.setTitle(R.string.verify_form).setMessage(invalidForm()).setPositiveButton(R.string.ok, ((dialogInterface, i) -> {
                // No se hace nada
            }));*/

            DialogInvalidFormFragment dialogoInvalidFormFragment = new DialogInvalidFormFragment(R.string.verify_form, invalidForm(), getContext());
            dialogoInvalidFormFragment.show(getActivity().getSupportFragmentManager(), getString(R.string.dialog_tag));
        }
    };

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

    private void nameTextChangeListener() {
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

    private void lastNameTextChangeListener() {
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

    private void roleTextChangeListener() {
        etRole.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                tilRole.setHelperText(validText(etRole, getResources().getInteger(R.integer.max_text_role), 0,false, getContext()));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void phoneTextChangeListener() {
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

    private void uploadImage(String email, String pass, String name, String lastName, String date, int phone, String role, int level) {
        if (pathFileUri != null) {
            progressDialog.show();
            // Apuntamos a la dirección exacta donde se almacenara las imágenes / Ej. Administradores_imagenes/123252254523.jpg
            StorageReference storageReference = this.storageReference.child(Constants.STORAGE_ADMIN +
                    System.currentTimeMillis() + "." + Methods.getExtensionFile(pathFileUri, getContext()));

            // Guardamos la imagen en el almacenamiento y tambien guardaremos los datos ademas de crear al administrador
            storageReference.putFile(pathFileUri).addOnSuccessListener(taskSnapshot -> {
                // Intentamos obtener la dirección donde se guardo la imagen
                Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();

                // Iteramos hasta qu se obtenga de forma exitosa la url
                while (!uriTask.isSuccessful());

                Uri downloadUri = uriTask.getResult(); // Obtenemos la url de la imagen para subirla a la base de datos de administrador como referencia para abrirla luego

                stringUri = downloadUri.toString();

                enrollAdmin(email, pass, name, lastName, date, phone, role, level, stringUri);

                snackBar(getString(R.string.enroll_successful));
                progressDialog.dismiss();
            }).addOnFailureListener( expection -> {
                snackBar(getString(R.string.error_upload_image));
                progressDialog.dismiss();
            });
        } else {
            progressDialog.show();
            enrollAdmin(email, pass, name, lastName, Methods.currentDate(), phone, role, Constants.SUPER_ADMIN, "");
            snackBar(getString(R.string.enroll_successful));
            progressDialog.dismiss();
        }
    }

    private void enrollAdmin(String email, String pass, String name, String lastName, String date, int phone, String role, int level, String stringUri) {
        // Creamos al usuario con su email y contraseña, además se creará una base de datos con los datos del administrador
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
            // Si el admin fue creado correctamente
            if (task.isSuccessful()) {
                FirebaseUser user = auth.getCurrentUser(); // Obtenemos la referencia del usuario creado

                // Si el admin no es nulo
                assert user != null;

                // Obtenemos el id del admin creado
                String UID = user.getUid();

                // Instaciamos la clase admin con los datos obtenidos
                Admin admin = new Admin(date, email, lastName, level, name, pass, phone, stringUri, role, UID);

                /*HashMap<Object, Object> admin = new HashMap<>();

                admin.put("UID", UID);
                admin.put("Email", email);
                admin.put("Contraseña", pass);
                admin.put("Name", name);
                admin.put("LastName", lastName);
                admin.put("Phone", phone);
                admin.put("Fecha", date);
                admin.put("Role", role);
                admin.put("Level", level);
                admin.put("Photo", stringUri);*/

                // Ahora si se suben los datos del administrados teniendo como clave el UID y valor lo datos
                databaseReference.child(UID).setValue(admin);

                resetForm();
            } else {
                snackBar(getString(R.string.something_wrong_try_again));
            }
        }).addOnFailureListener(e -> {
            snackBar(e.toString());
        });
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