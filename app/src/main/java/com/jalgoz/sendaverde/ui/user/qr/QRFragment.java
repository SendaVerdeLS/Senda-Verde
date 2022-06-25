package com.jalgoz.sendaverde.ui.user.qr;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentQRBinding;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.ui.fragments.HomeSpecieFragment;
import com.jalgoz.sendaverde.utils.Constants;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.ArrayList;
import java.util.List;

public class QRFragment extends Fragment {

    private FragmentQRBinding binding;
    private SingletonSpecies singletonSpecies;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentQRBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        // Inflate the layout for this fragment
        return view;
    }

    private void init() {
        MaterialButton btnScan;

        btnScan = binding.btnScan;

        btnScan.setOnClickListener(btnScanListener);
    }

    // Nuevo forma para obtener el código escaneado
    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(
            new ScanContract(), result -> {
                if (result.getContents() == null) {
                    Toast.makeText(getActivity(), getString(R.string.cancel_user), Toast.LENGTH_SHORT).show();
                } else {
                    // Iniciamos el singleton para que todas las clases tengan la info
                    singletonSpecies = SingletonSpecies.getInstance();
                    singletonSpecies.setCodeQR(result.getContents());
                    setData(result.getContents());
                }
            });

    private final View.OnClickListener btnScanListener = view -> {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setCameraId(0);
        options.setBeepEnabled(true);
        options.setBarcodeImageEnabled(true);
        options.setOrientationLocked(false);

        barcodeLauncher.launch(new ScanOptions());
    };

    private void setData(String codeQR) {
        // Creamos un objeto especie
        Species species = new Species();

        // Hacemos la consulta según el contenido del código QR
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_SPECIE);
        Query query = databaseReference.orderByChild(Constants.SPECIE_CODE_QR).equalTo(codeQR);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Species> speciesList = new ArrayList<>();

                // Recorre el elemento consultado
                for (DataSnapshot ds: snapshot.getChildren()) {
                    // Llenamos el objeto especio con los datos obtenidos de la consulta
                    species.setImagen(ds.child(Constants.SPECIE_IMAGE).getValue().toString());
                    species.setAmezana(ds.child(Constants.SPECIE_THREAT).getValue().toString());
                    species.setComida(ds.child(Constants.SPECIE_FEEDING).getValue().toString());
                    species.setDatosCuriosos(ds.child(Constants.SPECIE_FUN_FACTS).getValue().toString());
                    species.setEdad(Integer.parseInt(ds.child(Constants.SPECIE_AGE).getValue().toString()));
                    species.setEspecie(ds.child(Constants.SPECIE).getValue().toString());
                    species.setEstadoConservacion(ds.child(Constants.SPECIE_STATE_CONSERVATION).getValue().toString());
                    species.setExpectativaVida(ds.child(Constants.SPECIE_LIFE_EXPECTANCY).getValue().toString());
                    species.setHabilitado((Boolean) ds.child(Constants.SPECIE_ENABLED).getValue());
                    species.setHistoria(ds.child(Constants.SPECIE_HISTORY).getValue().toString());
                    species.setNombre(ds.child(Constants.SPECIE_NAME).getValue().toString());
                    species.setNombreCientifico(ds.child(Constants.SPECIE_NAME_SCI).getValue().toString());
                    species.setPeriodoGestacion(ds.child(Constants.SPECIE_GESTATION_PERIOD).getValue().toString());
                    species.setTamanio(ds.child(Constants.SPECIE_SIZE).getValue().toString());
                    species.setOrdenAlimenticio(ds.child(Constants.SPECIE_ORDER).getValue().toString());
                    species.setSexo(ds.child(Constants.SPECIE_SEX).getValue().toString());
                    species.setUbicacion(Integer.parseInt(ds.child(Constants.SPECIE_LOCATION).getValue().toString()));
                    species.setTipoDato(ds.child(Constants.SPECIE_TYPE_DATA).getValue().toString());
                    species.setVistas(Integer.parseInt(ds.child(Constants.SPECIE_VIEWS).getValue().toString()));
                    species.setIdEspecie(ds.child(Constants.SPECIE_ID).getValue().toString());
                    
                    // Si está habilitado para mostrar lo añadimos
                    if (species.isHabilitado()) {
                        // Agregos un objeto especie a nuestra lista de tipo especie
                        speciesList.add(species);

                        // Seteamos en el singleton un List<Species> para que se pueda ver en todas las demas pantallas
                        singletonSpecies.setSpeciesList(speciesList);
                        singletonSpecies.setEnabled(true);
                    }
                }
                
                if (speciesList.size() == Constants.ZERO) {
                    Snackbar snackbar = Snackbar.make(binding.getRoot(), getString(R.string.code_qr_wrong).toUpperCase(), Snackbar.LENGTH_LONG);
                    snackbar.show();
                    singletonSpecies.setEnabled(false);
                } else {
                    Fragment fragment = new HomeSpecieFragment();
                    getActivity().getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_content_main, fragment)
                            .addToBackStack(null)
                            .commit();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}