package com.example.dora.ui;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.dora.R;
import com.example.dora.data.local.AppDatabase;
import com.example.dora.data.local.BookEntity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PublishBookActivity extends AppCompatActivity {
    private static final int PICK_PDF_REQUEST = 2;
    private TextView tvSelectedPdf;
    private String savedPdfPath = null;
    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText etTitle, etAuthor, etDesc, etTags, etPages;
    private Button btnSave, btnSelectPdf;
    private ImageView imgCoverPreview;

    private Uri imageUri;
    private String savedImagePath = null;
    private String pdfFilePath = null;

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_book);

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etDesc = findViewById(R.id.etDesc);
        etTags = findViewById(R.id.etTags);
        etPages = findViewById(R.id.etPages);
        btnSave = findViewById(R.id.btnSave);
        imgCoverPreview = findViewById(R.id.imgCoverPreview);
        btnSelectPdf = findViewById(R.id.btnSelectPdf);
        tvSelectedPdf = findViewById(R.id.tvSelectedPdf);
        Button btnSelectPdf = findViewById(R.id.btnSelectPdf);


        imgCoverPreview.setOnClickListener(v -> openFileChooser());
        btnSelectPdf.setOnClickListener(v -> openPdfChooser());
        btnSave.setOnClickListener(v -> saveBook());
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Выберите обложку"), PICK_IMAGE_REQUEST);
    }

    private void openPdfChooser() {
        Intent intent = new Intent();
        intent.setType("application/pdf");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Выберите PDF"), PICK_PDF_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            try {
                Glide.with(this).load(imageUri).centerCrop().into(imgCoverPreview);
                savedImagePath = saveImageToInternalStorage(imageUri);
            } catch (Exception e) {
                Toast.makeText(this, "Ошибка загрузки: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PICK_PDF_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri pdfUri = data.getData();
            try {
                savedPdfPath = savePdfToInternalStorage(pdfUri);
                tvSelectedPdf.setText("PDF загружен: " + new File(savedPdfPath).getName());
                tvSelectedPdf.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } catch (Exception e) {
                Toast.makeText(this, "Ошибка PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String saveImageToInternalStorage(Uri uri) throws Exception {
        String fileName = "cover_" + UUID.randomUUID().toString() + ".jpg";
        File file = new File(getFilesDir(), fileName);
        try (InputStream input = getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(file)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
        }
        return file.getAbsolutePath();
    }

    private String savePdfToInternalStorage(Uri uri) throws Exception {
        String fileName = "book_" + UUID.randomUUID().toString() + ".pdf";
        File file = new File(getFilesDir(), fileName);

        try (InputStream input = getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(file)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
        }
        return file.getAbsolutePath();
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String description = etDesc.getText().toString().trim();
        String tags = etTags.getText().toString().trim();
        String pagesStr = etPages.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Введите название");
            return;
        }

        int pages = 0;
        if (!pagesStr.isEmpty()) {
            try { pages = Integer.parseInt(pagesStr); }
            catch (NumberFormatException e) {
                etPages.setError("Только цифры");
                return;
            }
        }

        final String coverPath = savedImagePath;
        final String pdfPath = savedPdfPath;

        btnSave.setEnabled(false);
        btnSave.setText("Сохранение...");

        int finalPages = pages;
        executor.execute(() -> {
            try {
                FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
                String uid = firebaseUser != null ? firebaseUser.getUid() : "unknown";
                String nickname = firebaseUser != null && firebaseUser.getDisplayName() != null ?
                        firebaseUser.getDisplayName() : firebaseUser.getEmail().split("@")[0];
                String avatarUrl = firebaseUser != null && firebaseUser.getPhotoUrl() != null ?
                        firebaseUser.getPhotoUrl().toString() : null;

                BookEntity book = new BookEntity();
                book.title = title;
                book.userNickname = nickname;
                book.userAvatar = avatarUrl;
                book.description = description;
                book.tags = tags;
                book.pages = finalPages;
                book.rating = 0.0;
                book.coverUrl = coverPath;
                book.pdfPath = savedPdfPath;
                book.isUserPublished = true;
                book.userId = uid;

                AppDatabase.getInstance(PublishBookActivity.this)
                        .bookDao()
                        .insertBook(book);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Книга опубликована!", Toast.LENGTH_SHORT).show();
                    finish();
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnSave.setEnabled(true);
                    btnSave.setText("ОПУБЛИКОВАТЬ");
                });
            }
        });
    }
}