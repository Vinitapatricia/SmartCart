package com.example.smartcart;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

/** Membuka scanner barcode bawaan Google Play services lalu langsung ke detail produk. */
public final class BarcodeScanner {

    private BarcodeScanner() { }

    public static void start(Activity activity) {
        GmsBarcodeScannerOptions options = new GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
                .build();
        Task<Barcode> task = GmsBarcodeScanning.getClient(activity, options).startScan();
        task.addOnSuccessListener(barcode -> {
            String code = barcode.getRawValue();
            if (code != null) openProduct(activity, code, "scanned");
        });
        task.addOnFailureListener(e -> Toast.makeText(activity,
                "Scanner unavailable: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    /** source = "scanned" atau "viewed" (dicatat di History). */
    public static void openProduct(Activity activity, String barcode, String source) {
        Intent i = new Intent(activity, ProductDetailActivity.class);
        i.putExtra(ProductDetailActivity.EXTRA_BARCODE, barcode);
        i.putExtra(ProductDetailActivity.EXTRA_SOURCE, source);
        activity.startActivity(i);
    }
}
