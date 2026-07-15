package com.jalgoz.sendaverde.repositories;

import android.content.Context;
import android.net.Uri;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;

import java.util.HashMap;

public class SpeciesRepository {

    private final DatabaseReference databaseReference;
    private final FirebaseStorage storage;

    public SpeciesRepository() {
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);
        storage = FirebaseStorage.getInstance();
    }

    public void listenForSpeciesCount(ValueEventListener listener) {
        databaseReference.orderByChild(Constants.SPECIE_CODE_QR).addValueEventListener(listener);
    }
    
    public void removeSpeciesCountListener(ValueEventListener listener) {
        databaseReference.orderByChild(Constants.SPECIE_CODE_QR).removeEventListener(listener);
    }

    public Task<Void> addSpecies(Species species, Uri imageUri, Context context) {
        String fileName = Constants.STORAGE_SPECIE + System.currentTimeMillis() + "." + Methods.getExtensionFile(imageUri, context);
        StorageReference storageRef = storage.getReference().child(fileName);

        // Usamos continueWithTask para evitar el bucle while y ejecutar de forma asíncrona segura
        return storageRef.putFile(imageUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }
                    return storageRef.getDownloadUrl();
                })
                .continueWithTask(uriTask -> {
                    if (!uriTask.isSuccessful()) {
                        throw uriTask.getException();
                    }
                    species.setImagen(uriTask.getResult().toString());
                    return databaseReference.child(species.getIdEspecie()).setValue(species);
                });
    }

    public Task<Void> updateSpeciesWithNewImage(Species species, Uri newImageUri, String oldImageUrl, Context context) {
        StorageReference oldImageRef = storage.getReferenceFromUrl(oldImageUrl);
        
        return oldImageRef.delete()
                .continueWithTask(deleteTask -> {
                    // Aunque el borrado falle, procedemos a subir la nueva imagen
                    String fileName = Constants.STORAGE_SPECIE + System.currentTimeMillis() + "." + Methods.getExtensionFile(newImageUri, context);
                    StorageReference newStorageRef = storage.getReference().child(fileName);
                    
                    return newStorageRef.putFile(newImageUri).continueWithTask(uploadTask -> {
                        if (!uploadTask.isSuccessful()) throw uploadTask.getException();
                        return newStorageRef.getDownloadUrl();
                    });
                })
                .continueWithTask(uriTask -> {
                    if (!uriTask.isSuccessful()) throw uriTask.getException();
                    String newImageUrl = uriTask.getResult().toString();
                    return updateSpeciesData(species, newImageUrl);
                });
    }

    public Task<Void> updateSpeciesData(Species species, String imageUrl) {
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
        hashMap.put(Constants.SPECIE_IMAGE, imageUrl);

        return databaseReference.child(species.getIdEspecie()).updateChildren(hashMap);
    }
}
