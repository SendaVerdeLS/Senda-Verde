package com.jalgoz.sendaverde.viewmodels;

import android.content.Context;
import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.database.ValueEventListener;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.repositories.SpeciesRepository;

public class AddSpeciesViewModel extends ViewModel {
    private final SpeciesRepository speciesRepository;
    
    private final MutableLiveData<Boolean> isSaving = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> saveError = new MutableLiveData<>();

    public AddSpeciesViewModel() {
        speciesRepository = new SpeciesRepository();
    }

    public LiveData<Boolean> getIsSaving() { return isSaving; }
    public LiveData<Boolean> getSaveSuccess() { return saveSuccess; }
    public LiveData<String> getSaveError() { return saveError; }

    public void listenForSpeciesCount(ValueEventListener listener) {
        speciesRepository.listenForSpeciesCount(listener);
    }
    
    public void validateAndSaveSpecies(Species species, Uri imageUri, boolean isUpdate, String oldImageUrl, Context context, boolean isSpecieMode) {
        if (!isDataValid(species, isSpecieMode)) {
            saveError.setValue(context.getString(R.string.please_check_out_data));
            return;
        }

        if (!isUpdate && imageUri == null) {
            saveError.setValue(context.getString(R.string.choose_image));
            return;
        }

        isSaving.setValue(true);
        if (!isUpdate) {
            speciesRepository.addSpecies(species, imageUri, context)
                .addOnSuccessListener(unused -> {
                    isSaving.setValue(false);
                    saveSuccess.setValue(true);
                })
                .addOnFailureListener(e -> {
                    isSaving.setValue(false);
                    saveError.setValue(e.getMessage());
                });
        } else {
             if (imageUri != null) {
                 speciesRepository.updateSpeciesWithNewImage(species, imageUri, oldImageUrl, context)
                     .addOnSuccessListener(unused -> {
                         isSaving.setValue(false);
                         saveSuccess.setValue(true);
                     })
                     .addOnFailureListener(e -> {
                         isSaving.setValue(false);
                         saveError.setValue(e.getMessage());
                     });
             } else {
                 speciesRepository.updateSpeciesData(species, oldImageUrl)
                     .addOnSuccessListener(unused -> {
                         isSaving.setValue(false);
                         saveSuccess.setValue(true);
                     })
                     .addOnFailureListener(e -> {
                         isSaving.setValue(false);
                         saveError.setValue(e.getMessage());
                     });
             }
        }
    }

    private boolean isDataValid(Species species, boolean isSpecieMode) {
        // Business logic validation
        if (species.getEspecie() == null || species.getEspecie().trim().isEmpty()) return false;
        if (species.getNombreCientifico() == null || species.getNombreCientifico().trim().isEmpty()) return false;
        if (species.getComida() == null || species.getComida().trim().isEmpty()) return false;
        if (species.getAmezana() == null || species.getAmezana().trim().isEmpty()) return false;
        if (species.getEstadoConservacion() == null || species.getEstadoConservacion().trim().isEmpty()) return false;

        if (!isSpecieMode) {
            if (species.getNombre() == null || species.getNombre().trim().isEmpty()) return false;
            if (species.getHistoria() == null || species.getHistoria().trim().isEmpty()) return false;
        }

        return true;
    }
}
