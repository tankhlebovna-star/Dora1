package com.example.dora.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookDao {
    @Query("SELECT * FROM books WHERE isUserPublished = 1 AND userId = :userId")
    List<BookEntity> getUserBooks(String userId);

    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' OR userNickname LIKE '%' || :query || '%'")
    List<BookEntity> searchLocal(String query);

    @Insert
    void insertBook(BookEntity book);

    @Update
    void updateBook(BookEntity book);
}