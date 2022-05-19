package com.jalgoz.sendaverde.ui.user.qr;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultCallerLauncher;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentQRBinding;
import com.jalgoz.sendaverde.qr.CaptureActivityPortrait;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class QRFragment extends Fragment {

    private FragmentQRBinding binding;
    private TextView tvInfoQr;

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
        tvInfoQr = binding.tvInfoQr;

        btnScan.setOnClickListener(btnScanListener);
    }

    // Nuevo forma para obtener el código escaneado
    private final ActivityResultLauncher<ScanOptions> barcodeLaucher = registerForActivityResult(
            new ScanContract(), result -> {
                if (result.getContents() == null) {
                    Toast.makeText(getActivity(), "Cancelado por el usuario", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), result.getContents(), Toast.LENGTH_SHORT).show();
                    tvInfoQr.setText(result.getContents());
                }
            });

    private final View.OnClickListener btnScanListener = view -> {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setCameraId(0);
        options.setBeepEnabled(true);
        options.setBarcodeImageEnabled(true);
        options.setOrientationLocked(false);

        barcodeLaucher.launch(new ScanOptions());
    };
}