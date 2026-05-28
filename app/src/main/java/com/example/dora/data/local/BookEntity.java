package com.example.dora.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "books")
public class BookEntity implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String userNickname;
    public String userAvatar;
    public String description;
    public String tags;
    public int pages;
    public double rating;
    public String coverUrl;
    public String pdfPath;
    public String pdfFilePath;
    public boolean isUserPublished;
    public String userId;
    public String previewLink;
}
