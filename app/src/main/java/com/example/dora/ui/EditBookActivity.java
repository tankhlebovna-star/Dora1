package com.example.dora.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.dora.R;
import com.example.dora.data.local.AppDatabase;
import com.example.dora.data.local.BookEntity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditBookActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText etTitle, etAuthor, etDesc, etTags, etPages;
    private ImageView imgCoverPreview;
    private Button btnSave;

    private BookEntity book;
    private Uri imageUri;
    private String savedImagePath = null;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish_book);

        int bookId = getIntent().getIntExtra("BOOK_ID", -1);
        if (bookId == -1) {
            finish();
            return;
        }

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etDesc = findViewById(R.id.etDesc);
        etTags = findViewById(R.id.etTags);
        etPages = findViewById(R.id.etPages);
        imgCoverPreview = findViewById(R.id.imgCoverPreview);
        btnSave = findViewById(R.id.btnSave);

        loadBookData(bookId);

        imgCoverPreview.setOnClickListener(v -> openFileChooser());
        btnSave.setOnClickListener(v -> updateBook(bookId));
    }

    private void loadBookData(int bookId) {
        executor.execute(() -> {
            book = AppDatabase.getInstance(this).bookDao()
                    .searchLocal(String.valueOf(bookId))
                    .stream()
                    .filter(b -> b.id == bookId)
                    .findFirst()
                    .orElse(null);

            if (book != null) {
                runOnUiThread(() -> {
                    etTitle.setText(book.title);
                    etAuthor.setText(book.userNickname != null ? book.userNickname : "");
                    etDesc.setText(book.description != null ? book.description : "");
                    etTags.setText(book.tags != null ? book.tags : "");
                    etPages.setText(String.valueOf(book.pages));

                    if (book.coverUrl != null && !book.coverUrl.isEmpty()) {
                        if (book.coverUrl.startsWith("http")) {
                            Glide.with(this).load(book.coverUrl).into(imgCoverPreview);
                        } else {
                            Glide.with(this).load(new File(book.coverUrl)).into(imgCoverPreview);
                        }
                    }
                });
            }
        });
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Выберите обложку"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            imageUri = data.getData();
            try {
                Glide.with(this).load(imageUri).into(imgCoverPreview);
                savedImagePath = saveImageToInternalStorage(imageUri);
            } catch (Exception e) {
                Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String saveImageToInternalStorage(Uri imageUri) throws Exception {
        String fileName = "cover_" + UUID.randomUUID().toString() + ".jpg";
        File file = new File(getFilesDir(), fileName);
        InputStream inputStream = getContentResolver().openInputStream(imageUri);
        FileOutputStream outputStream = new FileOutputStream(file);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        inputStream.close();
        outputStream.close();
        return file.getAbsolutePath();
    }

    private void updateBook(int bookId) {
        Toast.makeText(this, "Функция редактирования в разработке", Toast.LENGTH_SHORT).show();
        finish();
    }
}