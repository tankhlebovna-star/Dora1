package com.example.dora.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dora.R;
import com.example.dora.data.local.AppDatabase;
import com.example.dora.data.local.BookEntity;
import com.example.dora.data.network.ApiService;
import com.example.dora.data.network.GoogleBookResponse;
import com.example.dora.ui.adapter.BookAdapter;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {
    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private List<BookEntity> displayList = new ArrayList<>();
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final String TAG = "DORA_MAIN";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "=== onCreate ===");

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Log.d(TAG, "User not logged in, redirect to AuthActivity");
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        Log.d(TAG, "Layout set");

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookAdapter(displayList, this);
        recyclerView.setAdapter(adapter);
        Log.d(TAG, "RecyclerView initialized");

        // Кнопка НАЙТИ
        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            Log.d(TAG, "btnSearch clicked");
            searchBooks();
        });

        // Кнопка ОПУБЛИКОВАТЬ
        findViewById(R.id.btnPublish).setOnClickListener(v -> {
            Log.d(TAG, "btnPublish clicked");
            startActivity(new Intent(this, PublishBookActivity.class));
        });

        // Кнопка ПРОФИЛЬ
        findViewById(R.id.btnProfile).setOnClickListener(v -> {
            Log.d(TAG, "btnProfile clicked");
            startActivity(new Intent(this, ProfileActivity.class));
        });

        // Кнопка ВЫЙТИ
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Log.d(TAG, "btnLogout clicked");
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, AuthActivity.class));
            finish();
        });

        Log.d(TAG, "=== onCreate finished ===");
    }

    private void searchBooks() {
        Log.d(TAG, ">>> searchBooks START");

        EditText searchInput = findViewById(R.id.searchInput);
        if (searchInput == null) {
            Log.e(TAG, "searchInput is NULL!");
            return;
        }

        String query = searchInput.getText().toString().trim();
        Log.d(TAG, "Query: '" + query + "'");

        if (query.isEmpty()) {
            Log.w(TAG, "Query is empty");
            Toast.makeText(this, "Введите название книги", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Clearing displayList");
        displayList.clear();

        // Показываем Toast
        Log.d(TAG, "Showing Toast 'Ищем...'");
        Toast.makeText(this, "Ищем...", Toast.LENGTH_SHORT).show();

        executor.execute(() -> {
            Log.d(TAG, "Background thread started");

            // Локальный поиск
            try {
                List<BookEntity> local = AppDatabase.getInstance(MainActivity.this)
                        .bookDao()
                        .searchLocal("%" + query + "%");
                Log.d(TAG, "Local books found: " + local.size());
                displayList.addAll(local);
            } catch (Exception e) {
                Log.e(TAG, "Local search error: " + e.getMessage());
                e.printStackTrace();
            }

            // Сетевой запрос
            Log.d(TAG, "Calling loadNetwork");
            loadNetwork(query);
        });

        Log.d(TAG, ">>> searchBooks END");
    }

    private void loadNetwork(String query) {
        Log.d(TAG, "loadNetwork: " + query);

        try {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build();
            Log.d(TAG, "OkHttpClient created");

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("https://www.googleapis.com/")
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            Log.d(TAG, "Retrofit created");

            ApiService api = retrofit.create(ApiService.class);
            Log.d(TAG, "ApiService created");

            String apiKey = "AIzaSyDVoI7F6AZ4ZXSiZLiMpxp64a1P-wqjBfw";
            Call<GoogleBookResponse> call = api.searchBooks(query, apiKey);
            Log.d(TAG, "Call created: " + call.request().url());

            call.enqueue(new Callback<GoogleBookResponse>() {
                @Override
                public void onResponse(Call<GoogleBookResponse> call,
                                       Response<GoogleBookResponse> response) {
                    Log.d(TAG, "=== onResponse ===");
                    Log.d(TAG, "Code: " + response.code());
                    Log.d(TAG, "Successful: " + response.isSuccessful());

                    if (response.code() == 429) {
                        runOnUiThread(() ->
                                Toast.makeText(MainActivity.this,
                                        "Много запросов. Включите VPN", Toast.LENGTH_LONG).show());
                        return;
                    }

                    if (response.isSuccessful() && response.body() != null) {
                        if (response.body().getItems() != null) {
                            int count = response.body().getItems().size();
                            Log.d(TAG, "Books found: " + count);

                            for (GoogleBookResponse.Item item : response.body().getItems()) {
                                try {
                                    BookEntity b = new BookEntity();
                                    b.title = item.volumeInfo.title != null ? item.volumeInfo.title : "нет названия";
                                    b.userNickname = item.volumeInfo.authors != null ?
                                            String.join(", ", item.volumeInfo.authors) : "Автор неизвестен";
                                    b.userAvatar = null;
                                    b.description = item.volumeInfo.description != null ?
                                            item.volumeInfo.description : "";
                                    b.pages = item.volumeInfo.pageCount != null ?
                                            item.volumeInfo.pageCount : 0;
                                    b.tags = item.volumeInfo.categories != null ?
                                            String.join(", ", item.volumeInfo.categories) : "";
                                    if (item.volumeInfo.previewLink != null) {
                                        b.previewLink = item.volumeInfo.previewLink;
                                    }
                                    else if (item.volumeInfo.infoLink != null) {
                                        b.previewLink = item.volumeInfo.infoLink;
                                    }
                                    b.rating = item.volumeInfo.averageRating != null ?
                                            item.volumeInfo.averageRating : 0.0;
                                    b.coverUrl = item.volumeInfo.imageLinks != null &&
                                            item.volumeInfo.imageLinks.thumbnail != null ?
                                            item.volumeInfo.imageLinks.thumbnail : null;
                                    b.isUserPublished = false;
                                    b.userId = "google_books";
                                    displayList.add(b);
                                    Log.d(TAG, "Added: " + b.title);
                                } catch (Exception e) {
                                    Log.e(TAG, "Parse error: " + e.getMessage());
                                }
                            }

                            runOnUiThread(() -> {
                                adapter.notifyDataSetChanged();
                                Log.d(TAG, "UI updated. Total: " + displayList.size());
                                Toast.makeText(MainActivity.this,
                                        "Найдено: " + displayList.size(), Toast.LENGTH_SHORT).show();
                            });
                        } else {
                            Log.e(TAG, "Items is NULL");
                        }
                    } else {
                        Log.e(TAG, "Response not successful");
                        try {
                            if (response.errorBody() != null) {
                                Log.e(TAG, "Error: " + response.errorBody().string());
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(Call<GoogleBookResponse> call, Throwable t) {
                    Log.e(TAG, "=== onFailure ===");
                    Log.e(TAG, "Error: " + t.getMessage());
                    Log.e(TAG, "Type: " + t.getClass().getName());
                    t.printStackTrace();

                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this,
                                    "Ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show());
                }
            });

            Log.d(TAG, "enqueue called");

        } catch (Exception e) {
            Log.e(TAG, "Critical error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onBookClick(BookEntity book) {
        android.util.Log.d("DORA_MAIN", "=== onBookClick ===");
        android.util.Log.d("DORA_MAIN", "Book: " + (book != null ? book.title : "NULL"));

        if (book != null) {
            android.util.Log.d("DORA_MAIN", "Creating dialog...");
            BookDetailDialog dialog = BookDetailDialog.newInstance(book);
            android.util.Log.d("DORA_MAIN", "Showing dialog...");
            dialog.show(getSupportFragmentManager(), "book_detail");
        }
    }
}