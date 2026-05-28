package com.example.dora.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import java.io.File;

public class PdfViewerActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String pdfPath = getIntent().getStringExtra("pdf_path");
        if (pdfPath == null) { finish(); return; }

        File file = new File(pdfPath);
        if (!file.exists()) {
            Toast.makeText(this, "Файл не найден", Toast.LENGTH_SHORT).show();
            finish(); return;
        }

        Uri uri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".provider",
                file
        );

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION | Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Установите приложение для чтения PDF", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}