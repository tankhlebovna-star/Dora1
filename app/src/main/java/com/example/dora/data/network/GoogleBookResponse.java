package com.example.dora.data.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GoogleBookResponse {
    @SerializedName("items")
    private List<Item> items;

    public List<Item> getItems() {
        return items;
    }

    public static class Item {
        @SerializedName("volumeInfo")
        public VolumeInfo volumeInfo;
    }

    public static class VolumeInfo {
        @SerializedName("title")
        public String title;
        @SerializedName("authors")
        public List<String> authors;
        @SerializedName("description")
        public String description;
        @SerializedName("pageCount")
        public Integer pageCount;
        @SerializedName("categories")
        public List<String> categories;
        @SerializedName("averageRating")
        public Double averageRating;
        @SerializedName("imageLinks")
        public ImageLinks imageLinks;
        @SerializedName("previewLink")
        public String previewLink;
        @SerializedName("infoLink")
        public String infoLink;
    }

    public static class ImageLinks {
        @SerializedName("thumbnail")
        public String thumbnail;
    }
}