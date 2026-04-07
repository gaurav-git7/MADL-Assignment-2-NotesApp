package com.example.notesapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etType, etDescription;
    private ImageView ivPreview;
    private MaterialCardView cvPreview;
    private Button btnSelectImage, btnSave, btnViewNotes;
    
    private NotesDatabaseHelper dbHelper;
    private Uri selectedImageUri = null;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    cvPreview.setVisibility(android.view.View.VISIBLE);
                    Glide.with(this).load(selectedImageUri).into(ivPreview);
                    
                    try {
                        // Persist permissions for Uri if needed
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        askNotificationPermission();
        scheduleNotificationWorker();

        dbHelper = new NotesDatabaseHelper(this);

        etTitle = findViewById(R.id.etTitle);
        etType = findViewById(R.id.etType);
        etDescription = findViewById(R.id.etDescription);
        ivPreview = findViewById(R.id.ivPreview);
        cvPreview = findViewById(R.id.cvPreview);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnSave = findViewById(R.id.btnSave);
        btnViewNotes = findViewById(R.id.btnViewNotes);

        btnSelectImage.setOnClickListener(v -> {
            pickImageLauncher.launch("image/*");
        });

        btnSave.setOnClickListener(v -> saveNote());

        btnViewNotes.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ViewNotesActivity.class));
        });
    }

    private void saveNote() {
        String title = etTitle.getText().toString().trim();
        String type = etType.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        
        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please enter title and description", Toast.LENGTH_SHORT).show();
            return;
        }

        String imagePath = selectedImageUri != null ? selectedImageUri.toString() : "";
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        long result = dbHelper.insertNote(title, desc, imagePath, date, type);
        clearFields();
        if (result != -1) {
            Toast.makeText(this, "Note saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save note", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etTitle.setText("");
        etType.setText("");
        etDescription.setText("");
        selectedImageUri = null;
        cvPreview.setVisibility(android.view.View.GONE);
        Glide.with(this).clear(ivPreview);
        ivPreview.setImageResource(0);
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void scheduleNotificationWorker() {
        // Schedule worker to run periodically (e.g., every 15 minutes, which is the minimum)
        PeriodicWorkRequest workRequest =
                new PeriodicWorkRequest.Builder(NotificationWorker.class, 15, TimeUnit.MINUTES)
                        .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "NotesReminderWork",
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                workRequest);
    }
}
