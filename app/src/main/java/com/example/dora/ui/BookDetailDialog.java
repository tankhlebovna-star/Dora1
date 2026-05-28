package com.example.dora.ui;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.dora.R;
import com.example.dora.data.local.BookEntity;
import java.io.File;

public class BookDetailDialog extends DialogFragment {
    private static final String ARG_BOOK = "book";
    private static final String TAG = "DORA_DIALOG";
    private BookEntity book;


    public static BookDetailDialog newInstance(BookEntity book) {
        android.util.Log.d("DORA_DIALOG", "=== newInstance ===");
        android.util.Log.d("DORA_DIALOG", "Book param: " + (book != null ? book.title : "NULL"));
        android.util.Log.d("DORA_DIALOG", "Book class: " + (book != null ? book.getClass().getName() : "NULL"));
        android.util.Log.d("DORA_DIALOG", "Is Serializable: " + (book instanceof java.io.Serializable));

        BookDetailDialog fragment = new BookDetailDialog();
        Bundle args = new Bundle();

        if (book != null) {
            try {
                args.putSerializable(ARG_BOOK, book);
                android.util.Log.d("DORA_DIALOG", "Book put in Bundle successfully");
            } catch (Exception e) {
                android.util.Log.e("DORA_DIALOG", "Error putting book in bundle: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            android.util.Log.e("DORA_DIALOG", "ERROR: Book is NULL!");
        }

        fragment.setArguments(args);
        android.util.Log.d("DORA_DIALOG", "Arguments set: " + (fragment.getArguments() != null));
        return fragment;
    }

    @Override
    @NonNull
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateDialog called");

        if (getArguments() != null) {
            book = (BookEntity) getArguments().getSerializable(ARG_BOOK);
            Log.d(TAG, "Book received: " + (book != null ? book.title : "null"));
        } else {
            Log.e(TAG, "getArguments() is NULL!");
        }

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_book_detail, null);

        TextView txtDesc = view.findViewById(R.id.txtDesc);
        TextView txtRating = view.findViewById(R.id.txtRating);
        TextView txtPages = view.findViewById(R.id.txtPages);
        TextView txtTags = view.findViewById(R.id.txtTags);

        if (book != null) {
            Log.d(TAG, "Setting data for: " + book.title);
            Log.d(TAG, "Description: " + book.description);

            if (txtDesc != null) {
                String desc = book.description != null && !book.description.isEmpty() ?
                        book.description : "Описание отсутствует";
                txtDesc.setText(desc);
                Log.d(TAG, "Description set: " + desc);
            } else {
                Log.e(TAG, "txtDesc is NULL - check dialog_book_detail.xml");
            }

            if (txtRating != null) {
                txtRating.setText(String.format("Рейтинг: %.1f / 5", book.rating));
            }

            if (txtPages != null) {
                txtPages.setText("Страниц: " + book.pages);
            }

            if (txtTags != null) {
                String tags = book.tags != null && !book.tags.isEmpty() ?
                        book.tags : "Теги не указаны";
                txtTags.setText(tags);
            }
        } else {
            Log.e(TAG, "Book is NULL - cannot display data!");
            if (txtDesc != null) txtDesc.setText("Ошибка загрузки данных");
        }

        Button btnRead = view.findViewById(R.id.btnRead);
        if (btnRead != null && book != null && book.pdfFilePath != null) {
            File pdfFile = new File(book.pdfFilePath);
            if (pdfFile.exists()) {
                btnRead.setVisibility(View.VISIBLE);
                btnRead.setOnClickListener(v -> {
                    Intent intent = new Intent(requireContext(), PdfViewerActivity.class);
                    intent.putExtra("pdf_path", book.pdfFilePath);
                    requireContext().startActivity(intent);
                });
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(view);
        builder.setPositiveButton("Закрыть", (dialog, which) -> dismiss());

        return builder.create();
    }
}