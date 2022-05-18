package com.jalgoz.sendaverde.ui.admin.home;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.ActivityAddEspeciesBinding;
import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;
import com.jalgoz.sendaverde.utils.Validators;

import java.util.Objects;

public class AddSpeciesActivity extends AppCompatActivity {

    private ActivityAddEspeciesBinding binding;
    private TextInputLayout tilName, tilSpecie, tilNameSci, tilSize, tilFeeding, tilGestationPeriod,
            tilThreat, tilStateConservation, tilHistory, tilFunFacts, tilAge, tilLifeExpectancy;

    private TextInputEditText etCode, etName, etSpecie, etNameSci, etSize, etFeeding, etGestationPeriod,
            etThreat, etStateConservation, etHistory, etFunFacts, etAge, etLifeExpectancy;

    private ShapeableImageView ivSpecie;

    private MaterialButton btnAddSpecie;
    private ProgressDialog progressDialog;
    private Uri pathUriImage;
    private SwitchMaterial switchEnabled;
    private boolean isSpecie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEspeciesBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

        init();
    }

    private void init() {
        switchEnabled = binding.switchEnabled;
        isSpecie = false;

        TextView tvDate = binding.tvDate;
        tvDate.setText(Methods.currentDate());

        btnAddSpecie = binding.btnAddSpecie;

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
        ivSpecie = binding.ivSpecie;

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
        etLifeExpectancy = binding.etLifeExpectancy;

        ActionBar actionBar = getSupportActionBar();

        assert actionBar != null;
        actionBar.setTitle(R.string.add_species);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        progressDialog = new ProgressDialog(AddSpeciesActivity.this);

        btnAddSpecie.setOnClickListener(btnAddSpecieListener);
        ivSpecie.setOnClickListener(ivSpecieListener);

        Validators.textChangeListener(etName, tilName, this, getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);
        Validators.textChangeListener(etSpecie, tilSpecie, this, getResources().getInteger(R.integer.max_text_short),
                getResources().getInteger(R.integer.min_text), true);
        Validators.textChangeListener2(etNameSci, tilNameSci, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), true, true, true);
        Validators.textChangeListener2(etSize, tilSize, this, getResources().getInteger(R.integer.max_text),
                Constants.ZERO, false, true , false);
        Validators.textChangeListener2(etFeeding, tilFeeding, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), true, true, false);
        Validators.textChangeListener2(etGestationPeriod, tilGestationPeriod, this,
                getResources().getInteger(R.integer.max_text), Constants.ZERO, false, true , false);
        Validators.textChangeListener(etThreat, tilThreat, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), true);
        Validators.textChangeListener(etStateConservation, tilStateConservation, this, getResources().getInteger(R.integer.max_text),
                getResources().getInteger(R.integer.min_text), true);
        Validators.numberTextChangeListener(tilAge, etAge, this, Constants.MAX_AGE, Constants.ZERO);
        Validators.numberTextChangeListener(tilLifeExpectancy, etLifeExpectancy, this, Constants.MAX_AGE, Constants.ZERO);
        Validators.textChangeListener2(etHistory, tilHistory, this, getResources().getInteger(R.integer.max_multiline),
                getResources().getInteger(R.integer.min_multiline), true, true , true);
        Validators.textChangeListener2(etFunFacts, tilFunFacts, this, getResources().getInteger(R.integer.max_multiline),
                getResources().getInteger(R.integer.min_multiline), true, true , true);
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
        boolean isValidName, isValidSpecie, isValidNameSci, isValidSize, isValidFeeding, isValidGestationPeriod,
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
        
        if (isSpecie) {
            if (isValidSpecie && isValidNameSci && isValidSize && isValidFeeding && isValidGestationPeriod &&
                    isValidThreat && isValidStateConservation && isValidFunFacts && isValidLifeExpectancy) {
                createSpecie();
            } else {
                DialogInvalidFormFragment dialog = new DialogInvalidFormFragment(R.string.error, getString(R.string.please_check_out_data), this);
                dialog.show(getSupportFragmentManager(), getString(R.string.dialog_tag));
            }
        } else {
            if (isValidName && isValidSpecie && isValidNameSci && isValidSize && isValidFeeding && isValidGestationPeriod &&
                    isValidThreat && isValidStateConservation && isValidHistory && isValidFunFacts && isValidAge && isValidLifeExpectancy) {
                createSpecie();
            } else {
                DialogInvalidFormFragment dialog = new DialogInvalidFormFragment(R.string.error, getString(R.string.please_check_out_data), this);
                dialog.show(getSupportFragmentManager(), getString(R.string.dialog_tag));
            }
        }
    };

    private void createSpecie() {
        if (pathUriImage != null) {
            progressDialog.show();

        } else {
            DialogInvalidFormFragment dialog = new DialogInvalidFormFragment(R.string.error, getString(R.string.please_upload_image), this);
            dialog.show(getSupportFragmentManager(), getString(R.string.dialog_tag));
        }
    }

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
            }
        });

        builder.create().show();
    };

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

                    isSpecie = false;
                }
                break;

            case R.id.rb_specie:
                if (checked) {
                    btnAddSpecie.setText(R.string.text_add_specie);
                    tilName.setVisibility(View.GONE);
                    tilAge.setVisibility(View.GONE);
                    tilHistory.setVisibility(View.GONE);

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

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }
}