package com.example.dora.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dora.R;
import com.example.dora.data.local.AppDatabase;
import com.example.dora.data.local.BookEntity;
import com.example.dora.ui.adapter.BookAdapter;
import com.google.firebase.auth.FirebaseAuth;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {
    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final String TAG = "DORA_PROFILE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");

        // Проверка авторизации
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new android.content.Intent(this, AuthActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_profile);

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, EditProfileActivity.class));
        });

        recyclerView = findViewById(R.id.recyclerViewProfile);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new BookAdapter(java.util.Collections.emptyList(), this);
        recyclerView.setAdapter(adapter);

        loadUserBooks();
    }

    private void loadUserBooks() {
        executor.execute(() -> {
            try {
                String uid = FirebaseAuth.getInstance().getCurrentUser() != null ?
                        FirebaseAuth.getInstance().getCurrentUser().getUid() : "unknown";

                List<BookEntity> books = AppDatabase.getInstance(this)
                        .bookDao()
                        .getUserBooks(uid);

                Log.d(TAG, "Loaded " + books.size() + " books for user " + uid);

                runOnUiThread(() -> adapter.setBooks(books));
            } catch (Exception e) {
                Log.e(TAG, "Error loading books: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    @Override
    public void onBookClick(BookEntity book) {
        Log.d(TAG, "onBookClick: " + (book != null ? book.title : "NULL"));

        if (book != null) {
            BookDetailDialog dialog = BookDetailDialog.newInstance(book);
            dialog.show(getSupportFragmentManager(), "book_detail");
        }
    }
}