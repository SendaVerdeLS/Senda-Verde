package com.jalgoz.sendaverde.ui.admin.home;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.jalgoz.sendaverde.MainActivityAdmin;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.ActivityAddEspeciesBinding;
import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;
import com.jalgoz.sendaverde.utils.Validators;
import com.google.android.gms.tasks.*;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Locale;
import java.util.Objects;

public class AddSpeciesActivity extends AppCompatActivity {

    private ActivityAddEspeciesBinding binding;
    private TextInputLayout tilName, tilSpecie, tilNameSci, tilSize, tilFeeding, tilGestationPeriod, tilLocation,
            tilThreat, tilStateConservation, tilHistory, tilFunFacts, tilSex, tilAge, tilLifeExpectancy ;

    private TextInputEditText etCode, etName, etSpecie, etNameSci, etSize, etFeeding, etGestationPeriod,
            etThreat, etStateConservation, etHistory, etFunFacts, etAge, etLifeExpectancy, etLocation;

    private AutoCompleteTextView actvOrder, actvSex;

    private TextView tvDate;
    private SwitchMaterial switchEnabled;
    private ShapeableImageView ivSpecie;
    private ProgressDialog progressDialog;
    private MaterialButton btnAddSpecie, btnUpdate;

    private Uri pathUriImage;
    private boolean isSpecie;
    private int codeNro;
    private String urlImage;

    private DatabaseReference databaseReference;
    private Bundle bundle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEspeciesBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

        init();
    }

    private void init() {
        // Inicialiamos la databaseReference
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);

        // Enlazamos los items de la vista
        btnAddSpecie = binding.btnAddSpecie;
        btnUpdate = binding.btnUpdateSpecie;
        tilName = binding.tilName;
        tilSpecie = binding.tilSpecie;
        tilNameSci = binding.tilNameSci;
        tilSize = binding.tilSize;
        tilFeeding = binding.tilFeeding;
        tilGestationPeriod = binding.tilGestationPeriod;
        tilThreat = binding.tilThreat;
        tilStateConservation = binding.tilStateConservation;
        tilHistory = binding.tilHistory;
        tilFunFacts = binding.tilFunFacts;
        tilAge = binding.tilAge;
        tilLifeExpectancy = binding.tilLifeExpectancy;
        tilSex = binding.tilSex;
        tilLocation = binding.tilLocation;
        ivSpecie = binding.ivSpecie;
        actvOrder = binding.actvOrder;
        actvSex = binding.actvSex;

        switchEnabled = binding.switchEnabled;
        isSpecie = false;

        tvDate = binding.tvDate;
        tvDate.setText(Methods.currentDate());

        etCode = binding.etCode;
        etName = binding.etName;
        etSpecie = binding.etSpecie;
        etNameSci = binding.etNameSci;
        etSize = binding.etSize;
        etFeeding = binding.etFeeding;
        etGestationPeriod = binding.etGestationPeriod;
        etThreat = binding.etThreat;
        etStateConservation = binding.etStateConservation;
        etHistory = binding.etHistory;
        etFunFacts = binding.etFunFacts;
        etAge = binding.etAge;
        etLocation = binding.etLocation;
        etLifeExpectancy = binding.etLifeExpectancy;

        bundle = getIntent().getExtras();
        createInit();

        // Creamos el actionBar
        ActionBar actionBar = getSupportActionBar();
        assert actionBar != null;
        actionBar.setTitle(R.string.add_species);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        // Inicializamos el progressDialog
        progressDialog = new ProgressDialog(AddSpeciesActivity.this);

        // Damos evento al click del boton y la imagen
        btnAddSpecie.setOnClickListener(btnAddSpecieListener);
        btnUpdate.setOnClickListener(btnUpdateListener);
        ivSpecie.setOnClickListener(ivSpecieListener);

       validatorsFields();
    }

    // Obtenemos los permisos para usar la cámara
    private final ActivityResultLauncher<String> requestPermissionCamera =
            registerForActivityResult( new ActivityResultContracts.RequestPermission(), isGrated-> {
                if (isGrated) {
                    chooseImageCamera();
                } else {
                    Toast.makeText(AddSpeciesActivity.this, getString(R.string.permission_denied), Toast.LENGTH_SHORT).show();
                }
            });

    // Obtenemos los permisos para usar la galeria
    private final ActivityResultLauncher<String> requestPermissionGallery =
            registerForActivityResult( new ActivityResultContracts.RequestPermission(), isGrated-> {
                if (isGrated) {
                    chooseImageGallery();
                } else {
                    Toast.makeText(AddSpeciesActivity.this, getString(R.string.permission_denied), Toast.LENGTH_SHORT).show();
                }
            });

    // Obtenemos el resultado al tomar foto de la cámara
    private final ActivityResultLauncher<Intent> getImageCamera = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() != Activity.RESULT_OK) {
                        Toast.makeText(AddSpeciesActivity.this, getString(R.string.cancel_user), Toast.LENGTH_SHORT).show();
                        pathUriImage = null;
                    } else {
                        ivSpecie.setImageURI(pathUriImage);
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
                        ivSpecie.setImageURI(pathUriImage);
                    } else {
                        snackBarGallery(R.string.selected_anything, R.string.try_again);
                    }
                }
            });

    private final View.OnClickListener btnAddSpecieListener = view -> {
        actionButton();
    };

    private final View.OnClickListener btnUpdateListener = view -> {
       actionButton();
    };

    private final View.OnClickListener ivSpecieListener = view -> {
        String[] options = {getString(R.string.text_camera), getString(R.string.text_gallery)};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.choose_image);
        builder.setItems(options, (dialogInterface, i) -> {
            if (i == 0) {
                // Preguntamos si tenemos permisos para usar la cámara
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ) {
                    requestPermissionCamera.launch(Manifest.permission.CAMERA);
                } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissionGallery.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                } else {
                    chooseImageCamera();
                }
            } else if (i == 1) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    chooseImageGallery();
                } else {
                    requestPermissionGallery.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                }
            } else {
                pathUriImage = null;
            }
        });

        builder.create().show();
    };

    private void createSpecie() {
        if (pathUriImage != null) {
            progressDialog.show();
            progressDialog.setTitle(R.string.wait_please);
            progressDialog.setMessage(getString(R.string.uploading_info));
            progressDialog.setCancelable(false);

            Species species = getData();

            // Referenciamos el almacenamiento de firebase
            StorageReference storageReference = FirebaseStorage.getInstance().getReference().child(Constants.STORAGE_SPECIE +
                    System.currentTimeMillis() + "." + Methods.getExtensionFile(pathUriImage, this));

            // Subimos la imagen y de paso los datos
            storageReference.putFile(pathUriImage).addOnSuccessListener(taskSnapshot -> {
                // Tratamos de obtener la direccion donde se guardo la imagen
                Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();

                // Esperamos hasta que se obtenga la dirección
                while (!uriTask.isSuccessful());

                // Se obtine la dirección de la imagen para luego guardarla en la db
                Uri pathImage = uriTask.getResult();

                species.setImagen(pathImage.toString());

                databaseReference.child(species.getIdEspecie()).setValue(species);
                progressDialog.dismiss();

                startActivity(new Intent(AddSpeciesActivity.this, MainActivityAdmin.class));
                Toast.makeText(AddSpeciesActivity.this, getString(R.string.info_upload_successful), Toast.LENGTH_SHORT).show();
                finish();
            }).addOnFailureListener(e -> {
                Toast.makeText(AddSpeciesActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            });
        } else {
            DialogInvalidFormFragment dialog = new DialogInvalidFormFragment(R.string.error, getString(R.string.please_upload_image), this);
            dialog.show(getSupportFragmentManager(), getString(R.string.dialog_tag));
        }
    }

    private void updateSpecie() {
        progressDialog.show();
        progressDialog.setTitle(R.string.wait_please);
        progressDialog.setMessage(getString(R.string.text_updating));
        progressDialog.setCancelable(false);

        if (pathUriImage != null) {
            deleteImage(urlImage);
        } else {
            update(urlImage);
        }
    }

    // Subimos la foto por la cámara
    private void chooseImageCamera() {
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.Images.Media.TITLE, getString(R.string.temporal_image));
        contentValues.put(MediaStore.Images.Media.DESCRIPTION, getString(R.string.temporal_description));
        pathUriImage = (Objects.requireNonNull(this)).getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);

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

    @SuppressLint("NonConstantResourceId")
    public void onRadioButtonClicked(View view) {
        boolean checked = ((RadioButton) view).isChecked();

        switch (view.getId()) {
            case R.id.rb_animal:
                if (checked) {
                    btnAddSpecie.setText(R.string.text_add_animal);
                    tilName.setVisibility(View.VISIBLE);
                    tilAge.setVisibility(View.VISIBLE);
                    tilHistory.setVisibility(View.VISIBLE);
                    tilSex.setVisibility(View.VISIBLE);

                    isSpecie = false;
                }
                break;

            case R.id.rb_specie:
                if (checked) {
                    btnAddSpecie.setText(R.string.text_add_specie);
                    tilName.setVisibility(View.GONE);
                    tilAge.setVisibility(View.GONE);
                    tilHistory.setVisibility(View.GONE);
                    tilSex.setVisibility(View.GONE);

                    isSpecie = true;
                }
                break;

            default:
                break;
        }
    }

    private void snackBarGallery(int message, int action) {
        Snackbar snackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG);
        snackbar.setAction(action, view -> {
            chooseImageGallery();
        });
        snackbar.show();
    }

    private void createInit() {
        if (bundle == null) {
            String[] typeOrder = new String[] {getString(R.string.text_carnivorous), getString(R.string.text_herbivorous),
                    getString(R.string.text_omnivore), getString(R.string.text_folivores)};
            ArrayAdapter<String> arrayAdapterOrder = new ArrayAdapter<>(AddSpeciesActivity.this, R.layout.dropdown_menu, typeOrder);
            actvOrder.setAdapter(arrayAdapterOrder);

            String[] typeSex = new String[] {getString(R.string.text_male), getString(R.string.text_female)};
            ArrayAdapter<String> arrayAdapterSex = new ArrayAdapter<>(AddSpeciesActivity.this, R.layout.dropdown_menu, typeSex);
            actvSex.setAdapter(arrayAdapterSex);

            tvDate.setVisibility(View.VISIBLE);
            btnUpdate.setVisibility(View.GONE);
            btnAddSpecie.setVisibility(View.VISIBLE);

            // Obtemos el nro de especies creados
            databaseReference.orderByChild(Constants.SPECIE_CODE_QR).addValueEventListener(new ValueEventListener() {
                @SuppressLint("SetTextI18n")
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        codeNro = (int) snapshot.getChildrenCount();
                        codeNro++;
                        etCode.setText(getString(R.string.text_animal).toLowerCase() + codeNro);
                    } else {
                        codeNro = 1;
                        etCode.setText(getString(R.string.text_animal).toLowerCase() + codeNro);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(AddSpeciesActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            updateInit();
        }
    }

    private void updateInit() {
        btnUpdate.setVisibility(View.VISIBLE);
        btnAddSpecie.setVisibility(View.GONE);
        tvDate.setVisibility(View.GONE);

        urlImage = bundle.getString(Constants.SPECIE_IMAGE);
        String code = bundle.getString(Constants.SPECIE_CODE_QR);
        String specie = bundle.getString(Constants.SPECIE);
        String name = bundle.getString(Constants.SPECIE_NAME);
        String nameSci = bundle.getString(Constants.SPECIE_NAME_SCI);
        String size = bundle.getString(Constants.SPECIE_SIZE);
        String order = bundle.getString(Constants.SPECIE_ORDER);
        String feeding = bundle.getString(Constants.SPECIE_FEEDING);
        String gestationPeriod = bundle.getString(Constants.SPECIE_GESTATION_PERIOD);
        String threat = bundle.getString(Constants.SPECIE_THREAT);
        String stateConservation = bundle.getString(Constants.SPECIE_STATE_CONSERVATION);
        String sex = bundle.getString(Constants.SPECIE_SEX);
        int age = bundle.getInt(Constants.SPECIE_AGE);
        String lifeExpectancy = bundle.getString(Constants.SPECIE_LIFE_EXPECTANCY);
        int location = bundle.getInt(Constants.SPECIE_LOCATION);
        String history = bundle.getString(Constants.SPECIE_HISTORY);
        String funFacts = bundle.getString(Constants.SPECIE_FUN_FACTS);
        boolean enabled = bundle.getBoolean(Constants.SPECIE_ENABLED);
        String type = bundle.getString(Constants.SPECIE_TYPE_DATA);

        etCode.setText(code);
        etSpecie.setText(specie);
        if (!specie.isEmpty()) tilSpecie.setHelperText(null);
        etName.setText(name);
        if (!name.isEmpty()) tilName.setHelperText(null);
        etNameSci.setText(nameSci);
        if (!nameSci.isEmpty()) tilNameSci.setHelperText(null);
        etSize.setText(size);

        String[] typeOrder;
        ArrayAdapter<String> arrayAdapterOrder;

        if (order.contains(getString(R.string.text_herbivorous))) {
            actvOrder.setText(R.string.text_herbivorous);
            typeOrder = new String[]{getString(R.string.text_herbivorous), getString(R.string.text_carnivorous),
                    getString(R.string.text_omnivore), getString(R.string.text_folivores)};
        } else if (order.equals(getString(R.string.text_omnivore))) {
            actvOrder.setText(R.string.text_omnivore);
            typeOrder = new String[]{getString(R.string.text_omnivore), getString(R.string.text_carnivorous),
                    getString(R.string.text_herbivorous), getString(R.string.text_folivores)};
        } else if (order.equals(getString(R.string.text_folivores))) {
            actvOrder.setText(R.string.text_folivores);
            typeOrder = new String[]{getString(R.string.text_folivores), getString(R.string.text_carnivorous),
                    getString(R.string.text_omnivore), getString(R.string.text_herbivorous)};
        } else {
            actvOrder.setText(R.string.text_carnivorous);
            typeOrder = new String[]{getString(R.string.text_carnivorous), getString(R.string.text_herbivorous),
                    getString(R.string.text_omnivore), getString(R.string.text_folivores)};
        }
        arrayAdapterOrder = new ArrayAdapter<>(AddSpeciesActivity.this, R.layout.dropdown_menu, typeOrder);
        actvOrder.setAdapter(arrayAdapterOrder);

        etFeeding.setText(feeding);
        if (!feeding.isEmpty()) tilFeeding.setHelperText(null);
        etGestationPeriod.setText(gestationPeriod);
        etThreat.setText(threat);
        if (!threat.isEmpty()) tilThreat.setHelperText(null);
        etStateConservation.setText(stateConservation);
        if (!stateConservation.isEmpty()) tilStateConservation.setHelperText(null);
        if (age != -1) etAge.setText(String.valueOf(age));
        etLifeExpectancy.setText(lifeExpectancy);
        if (location != -1) etLocation.setText(String.valueOf(location));
        if (!String.valueOf(location).isEmpty()) tilLocation.setHelperText(null);
        etHistory.setText(history);
        if (!history.isEmpty()) tilHistory.setHelperText(null);
        etFunFacts.setText(funFacts);
        if (!funFacts.isEmpty()) tilFunFacts.setHelperText(null);
        switchEnabled.setChecked(enabled);

        try {
            Picasso.get().load(urlImage).centerCrop().fit().placeholder(R.drawable.ic_image).into(ivSpecie);
        } catch (Exception e) {
            Picasso.get().load(R.drawable.ic_image).into(ivSpecie);
        }

        RadioButton rbSpecie, rbAnimal;
        if (type.equals(getString(R.string.text_specie))) {
            rbSpecie = binding.rbSpecie;
            rbSpecie.setChecked(true);
            tilName.setVisibility(View.GONE);
            tilSex.setVisibility(View.GONE);
            tilAge.setVisibility(View.GONE);
            tilHistory.setVisibility(View.GONE);
            isSpecie = true;
        } else {
            rbAnimal = binding.rbAnimal;
            rbAnimal.setChecked(true);

            String[] typeSex;
            ArrayAdapter<String> arrayAdapterSex;
            if(sex.equals(getString(R.string.text_male))) {
                actvSex.setText(R.string.text_male);
                typeSex = new String[]{getString(R.string.text_male), getString(R.string.text_female)};
            } else {
                actvSex.setText(R.string.text_female);
                typeSex = new String[]{getString(R.string.text_female), getString(R.string.text_male)};
            }
            arrayAdapterSex = new ArrayAdapter<>(AddSpeciesActivity.this, R.layout.dropdown_menu, typeSex);
            actvSex.setAdapter(arrayAdapterSex);

            tilName.setVisibility(View.VISIBLE);
            tilSex.setVisibility(View.VISIBLE);
            tilAge.setVisibility(View.VISIBLE);
            tilHistory.setVisibility(View.VISIBLE);
            isSpecie = false;
        }
    }

    private Species getData() {
        // Se obtiene los datos ingresados para crear un clase de tipo species con todos los datos necesarios
        String name, history, size, gestationPeriod, sex, lifeExpectancy;
        int age;

        if (!isSpecie) {
            name = etName.getText().toString().trim();

            if (etAge.getText().toString().trim().isEmpty()) age = Constants.NULL;
            else age = Integer.parseInt(etAge.getText().toString().trim());

            history = etHistory.getText().toString().trim();
            sex = actvSex.getText().toString().trim();
        } else {
            name = "";
            age = Constants.NULL;
            history = "";
            sex = "";
        }

        String specie = etSpecie.getText().toString().trim();
        String nameSci = etNameSci.getText().toString().trim();

        if (etSize.getText().toString().trim().isEmpty()) size = "";
        else size = etSize.getText().toString().trim();

        String order = actvOrder.getText().toString().trim();
        String feeding = etFeeding.getText().toString().trim();

        if (etGestationPeriod.getText().toString().trim().isEmpty()) gestationPeriod = "";
        else gestationPeriod = etGestationPeriod.getText().toString().trim();

        String threat = etThreat.getText().toString().trim();
        String stateConservation = etStateConservation.getText().toString().trim();
        int location = Integer.parseInt(etLocation.getText().toString().trim());

        if (etLifeExpectancy.getText().toString().trim().isEmpty()) lifeExpectancy = "";
        else lifeExpectancy = etLifeExpectancy.getText().toString().trim();

        String funFacts = etFunFacts.getText().toString().trim();
        boolean isEnabled = switchEnabled.isChecked();
        String type = isSpecie ? getString(R.string.text_specie) : getString(R.string.text_animal);
        String dateCreation = tvDate.getText().toString().trim();

        String ID = getString(R.string.text_info) + " " +codeNro;
        String codeQR = etCode.getText().toString().trim();

        return new Species(ID, codeQR, name, specie, nameSci, size, feeding, gestationPeriod, threat, stateConservation,
                history, funFacts, dateCreation, order, sex," ", age, Constants.ZERO, lifeExpectancy, location,isEnabled, type);
    }

    private void actionButton() {
        if (isSpecie) {
            if (validatorsSpecie()) {
                if (bundle == null) createSpecie();
                else updateSpecie();
            } else {
                DialogInvalidFormFragment dialog = new DialogInvalidFormFragment(R.string.error, getString(R.string.please_check_out_data), this);
                dialog.show(getSupportFragmentManager(), getString(R.string.dialog_tag));
            }
        } else {
            if (validatorsAnimal()) {
                if (bundle == null) createSpecie();
                else updateSpecie();
            } else {
                DialogInvalidFormFragment dialog = new DialogInvalidFormFragment(R.string.error, getString(R.string.please_check_out_data), this);
                dialog.show(getSupportFragmentManager(), getString(R.string.dialog_tag));
            }
        }
    }

    private void deleteImage(String imageUrl) {
        StorageReference imageToDelete = FirebaseStorage.getInstance().getReferenceFromUrl(imageUrl);

        imageToDelete.delete().addOnSuccessListener(unused -> {
            String newImage = Constants.STORAGE_SPECIE + System.currentTimeMillis() + "." + Methods.getExtensionFile(pathUriImage, this);
            StorageReference storageReference = FirebaseStorage.getInstance().getReference().child(newImage);

            storageReference.putFile(pathUriImage).addOnSuccessListener(taskSnapshot -> {
                Task<Uri> taskUri = taskSnapshot.getStorage().getDownloadUrl();

                while (!taskUri.isSuccessful());

                Uri newImageUrl = taskUri.getResult();
                update(newImageUrl.toString());
            }).addOnFailureListener(e -> {
                Toast.makeText(AddSpeciesActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            });
        });
    }

    private void update(String urlImage) {
        Species species = getData();
        species.setIdEspecie(bundle.getString(Constants.SPECIE_ID));

        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put(Constants.SPECIE_ID, species.getIdEspecie());
        hashMap.put(Constants.SPECIE_CODE_QR, species.getCodigoQR());
        hashMap.put(Constants.SPECIE_NAME, species.getNombre());
        hashMap.put(Constants.SPECIE_NAME_SCI, species.getNombreCientifico());
        hashMap.put(Constants.SPECIE, species.getEspecie());
        hashMap.put(Constants.SPECIE_SIZE, species.getTamanio());
        hashMap.put(Constants.SPECIE_ORDER, species.getOrdenAlimenticio());
        hashMap.put(Constants.SPECIE_FEEDING, species.getComida());
        hashMap.put(Constants.SPECIE_GESTATION_PERIOD, species.getPeriodoGestacion());
        hashMap.put(Constants.SPECIE_THREAT, species.getAmezana());
        hashMap.put(Constants.SPECIE_STATE_CONSERVATION, species.getEstadoConservacion());
        hashMap.put(Constants.SPECIE_SEX, species.getSexo());
        hashMap.put(Constants.SPECIE_AGE, species.getEdad());
        hashMap.put(Constants.SPECIE_LIFE_EXPECTANCY, species.getExpectativaVida());
        hashMap.put(Constants.SPECIE_LOCATION, species.getUbicacion());
        hashMap.put(Constants.SPECIE_HISTORY, species.getHistoria());
        hashMap.put(Constants.SPECIE_FUN_FACTS, species.getDatosCuriosos());
        hashMap.put(Constants.SPECIE_ENABLED, species.isHabilitado());
        hashMap.put(Constants.SPECIE_TYPE_DATA, species.getTipoDato());
        hashMap.put(Constants.SPECIE_IMAGE, urlImage);

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);

        databaseReference.child(species.getIdEspecie()).updateChildren(hashMap).addOnSuccessListener(unused -> {
            progressDialog.dismiss();
            Snackbar snackbar = Snackbar.make(binding.getRoot(), R.string.specie_updated, Snackbar.LENGTH_LONG);
            snackbar.show();
        }).addOnFailureListener(e -> {
            Toast.makeText(AddSpeciesActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
        });
    }

    private boolean validatorsSpecie() {
        boolean isValidSpecie, isValidNameSci, isValidSize, isValidFeeding, isValidGestationPeriod, isValidLocation,
                isValidThreat, isValidStateConservation, isValidFunFacts, isValidLifeExpectancy;

        isValidSpecie = tilSpecie.getHelperText() == null;
        isValidNameSci = tilNameSci.getHelperText() == null;
        isValidSize = tilSize.getHelperText() == null;
        isValidFeeding = tilFeeding.getHelperText() == null;
        isValidGestationPeriod = tilGestationPeriod.getHelperText() == null;
        isValidThreat = tilThreat.getHelperText() == null;
        isValidStateConservation = tilStateConservation.getHelperText() == null;
        isValidFunFacts = tilFunFacts.getHelperText() == null;
        isValidLifeExpectancy = tilLifeExpectancy.getHelperText() == null;
        isValidLocation = tilLocation.getHelperText() == null;

        return isValidSpecie && isValidNameSci && isValidSize && isValidFeeding && isValidGestationPeriod &&
                isValidThreat && isValidStateConservation && isValidFunFacts && isValidLifeExpectancy && isValidLocation;
    }

    private boolean validatorsAnimal() {
        boolean isValidName, isValidSpecie, isValidNameSci, isValidSize, isValidFeeding, isValidGestationPeriod, isValidLocation,
                isValidThreat, isValidStateConservation, isValidHistory, isValidFunFacts, isValidAge, isValidLifeExpectancy;

        isValidName = tilName.getHelperText() == null;
        isValidSpecie = tilSpecie.getHelperText() == null;
        isValidNameSci = tilNameSci.getHelperText() == null;
        isValidSize = tilSize.getHelperText() == null;
        isValidFeeding = tilFeeding.getHelperText() == null;
        isValidGestationPeriod = tilGestationPeriod.getHelperText() == null;
        isValidThreat = tilThreat.getHelperText() == null;
        isValidStateConservation = tilStateConservation.getHelperText() == null;
        isValidHistory = tilHistory.getHelperText() == null;
        isValidFunFacts = tilFunFacts.getHelperText() == null;
        isValidAge = tilAge.getHelperText() == null;
        isValidLifeExpectancy = tilLifeExpectancy.getHelperText() == null;
        isValidLocation = tilLocation.getHelperText() == null;

        return isValidName && isValidSpecie && isValidNameSci && isValidSize && isValidFeeding && isValidGestationPeriod && isValidLocation &&
                isValidThreat && isValidStateConservation && isValidHistory && isValidFunFacts && isValidAge && isValidLifeExpectancy;
    }

    private void validatorsFields() {
        // Declaramos los validadores de los campos
        Validators.textChangeListener(etName, tilName, this, getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);

        Validators.textChangeListener(etSpecie, tilSpecie, this, getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);

        Validators.textChangeListener2(etNameSci, tilNameSci, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), true, true, true);

        Validators.textChangeListener2(etSize, tilSize, this, getResources().getInteger(R.integer.max_text_extra_long),
                Constants.ZERO, false, true , false);

        Validators.textChangeListener2(etFeeding, tilFeeding, this, getResources().getInteger(R.integer.max_text_extra_long),
                getResources().getInteger(R.integer.min_text), true, true, false);

        Validators.textChangeListener2(etGestationPeriod, tilGestationPeriod, this,
                getResources().getInteger(R.integer.max_text_long), Constants.ZERO, false, true , false);

        Validators.textChangeListener(etThreat, tilThreat, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), true);

        Validators.textChangeListener2(etStateConservation, tilStateConservation, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), true, false, true);

        Validators.numberTextChangeListener(tilAge, etAge, this, Constants.MAX_AGE, Constants.ZERO, false);

        Validators.textChangeListener2(etLifeExpectancy, tilLifeExpectancy, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), false, true, true);

        Validators.numberTextChangeListener(tilLocation, etLocation, this, Constants.MAX_AGE, Constants.ZERO, true);

        Validators.textChangeListener2(etHistory, tilHistory, this, getResources().getInteger(R.integer.max_multiline),
                getResources().getInteger(R.integer.min_multiline), true, true , true);

        Validators.textChangeListener2(etFunFacts, tilFunFacts, this, getResources().getInteger(R.integer.max_multiline),
                getResources().getInteger(R.integer.min_multiline), true, true , true);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }
}