package com.example.safeherai.ui;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.safeherai.R;
import com.example.safeherai.ui.viewmodel.ProtectionViewModel;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ProcessingActivity extends AppCompatActivity {
    private ProtectionViewModel viewModel;
    private TextView tvStatusMessage;
    private ProgressBar progressBar;
    private MaterialButton btnRetry, btnCancel;
    private File imageFile;
    private boolean visibleWatermark, invisibleWatermark, fingerprint, removeMeta;
    private String strength;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        progressBar = findViewById(R.id.progressBar);
        btnRetry = findViewById(R.id.btnRetry);
        btnCancel = findViewById(R.id.btnCancel);

        viewModel = new ViewModelProvider(this).get(ProtectionViewModel.class);

        String uriString = getIntent().getStringExtra("image_uri");
        visibleWatermark = getIntent().getBooleanExtra("visible_watermark", true);
        invisibleWatermark = getIntent().getBooleanExtra("invisible_watermark", true);
        fingerprint = getIntent().getBooleanExtra("fingerprint", true);
        removeMeta = getIntent().getBooleanExtra("remove_metadata", false);
        strength = getIntent().getStringExtra("strength");
        if (strength == null) strength = "standard";

        if (uriString == null) {
            Toast.makeText(this, "Image missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Uri uri = Uri.parse(uriString);

        viewModel.currentProtectedImage.observe(this, protectedImage -> {
            if (protectedImage != null) {
                tvStatusMessage.setText("Protection successful! Loading result...");
                Intent intent = new Intent(ProcessingActivity.this, ProtectionSuccessActivity.class);
                intent.putExtra("protected_image", protectedImage);
                startActivity(intent);
                finish();
            }
        });

        viewModel.errorMessage.observe(this, error -> {
            if (error != null) {
                progressBar.setVisibility(View.GONE);
                tvStatusMessage.setText("Protection Failed:\n" + error);
                btnRetry.setVisibility(View.VISIBLE);
            }
        });

        btnRetry.setOnClickListener(v -> {
            btnRetry.setVisibility(View.GONE);
            progressBar.setVisibility(View.VISIBLE);
            startProtection();
        });

        btnCancel.setOnClickListener(v -> finish());

        try {
            imageFile = getFileFromUri(this, uri);
            startProtection();
        } catch (Exception e) {
            tvStatusMessage.setText("Failed to read image: " + e.getMessage());
            progressBar.setVisibility(View.GONE);
        }
    }

    private void startProtection() {
        if (imageFile == null || !imageFile.exists()) {
            tvStatusMessage.setText("Error: Image file not found.");
            progressBar.setVisibility(View.GONE);
            btnRetry.setVisibility(View.VISIBLE);
            return;
        }
        tvStatusMessage.setText("Uploading image & applying watermarks / fingerprints...");
        viewModel.protectImage(imageFile, visibleWatermark, invisibleWatermark, fingerprint, removeMeta, strength);
    }

    private File getFileFromUri(Context context, Uri uri) throws Exception {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        File tempFile = File.createTempFile("upload_", ".jpg", context.getCacheDir());
        FileOutputStream outputStream = new FileOutputStream(tempFile);
        byte[] buffer = new byte[4096];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
        outputStream.close();
        inputStream.close();
        return tempFile;
    }
}
