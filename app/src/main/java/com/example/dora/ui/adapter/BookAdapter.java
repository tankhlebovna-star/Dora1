package com.example.dora.ui.adapter;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.dora.R;
import com.example.dora.data.local.BookEntity;
import com.example.dora.ui.PdfViewerActivity;
import java.io.File;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {
    private List<BookEntity> books;
    private OnBookClickListener listener;

    public interface OnBookClickListener {
        void onBookClick(BookEntity book);
    }

    public BookAdapter(List<BookEntity> books, OnBookClickListener listener) {
        this.books = books;
        this.listener = listener;
    }

    public void setBooks(List<BookEntity> books) {
        this.books = books;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        BookEntity book = books.get(position);

        holder.txtTitle.setText(book.title);
        holder.txtUserNickname.setText(book.userNickname != null ? book.userNickname : "Аноним");
        holder.txtTags.setText(book.tags != null ? book.tags : "");

        if (book.coverUrl != null && !book.coverUrl.isEmpty()) {
            if (book.coverUrl.startsWith("http")) {
                Glide.with(holder.imgCover.getContext())
                        .load(book.coverUrl)
                        .placeholder(R.drawable.bg_placeholder)
                        .error(R.drawable.bg_placeholder)
                        .centerCrop()
                        .into(holder.imgCover);
            } else {
                File coverFile = new File(book.coverUrl);
                if (coverFile.exists()) {
                    Glide.with(holder.imgCover.getContext())
                            .load(coverFile)
                            .placeholder(R.drawable.bg_placeholder)
                            .error(R.drawable.bg_placeholder)
                            .centerCrop()
                            .into(holder.imgCover);
                } else {
                    holder.imgCover.setImageResource(R.drawable.bg_placeholder);
                }
            }
        } else {
            holder.imgCover.setImageResource(R.drawable.bg_placeholder);
        }

        if (book.userAvatar != null && !book.userAvatar.isEmpty()) {
            if (book.userAvatar.startsWith("http")) {
                Glide.with(holder.imgUserAvatar.getContext())
                        .load(book.userAvatar)
                        .circleCrop()
                        .placeholder(R.drawable.bg_placeholder)
                        .error(R.drawable.bg_placeholder)
                        .into(holder.imgUserAvatar);
            }
        } else {
            holder.imgUserAvatar.setImageResource(R.drawable.bg_placeholder);
        }

        if (book.pdfPath != null && !book.pdfPath.isEmpty()) {
            File pdfFile = new File(book.pdfPath);
            if (pdfFile.exists()) {
                holder.btnReadPdf.setVisibility(View.VISIBLE);
                holder.btnReadPdf.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), PdfViewerActivity.class);
                    intent.putExtra("pdf_path", book.pdfPath);
                    v.getContext().startActivity(intent);
                });
            } else {
                holder.btnReadPdf.setVisibility(View.GONE);
            }
        } else {
            holder.btnReadPdf.setVisibility(View.GONE);
        }

        if (book.previewLink != null && !book.previewLink.isEmpty()) {
            holder.btnReadOnline.setVisibility(View.VISIBLE);
            holder.btnReadOnline.setOnClickListener(v -> {
                // Открываем ссылку в браузере
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(book.previewLink));
                v.getContext().startActivity(intent);
            });
        } else {
            holder.btnReadOnline.setVisibility(View.GONE);
        }

        // Клик по карточке
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(book);
            }
        });
    }

    @Override
    public int getItemCount() {
        return books != null ? books.size() : 0;
    }
    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtUserNickname, txtTags;
        ImageView imgCover, imgUserAvatar;
        Button btnReadPdf;
        Button btnReadOnline;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtUserNickname = itemView.findViewById(R.id.txtUserNickname);
            txtTags = itemView.findViewById(R.id.txtTags);
            imgCover = itemView.findViewById(R.id.imgCover);
            imgUserAvatar = itemView.findViewById(R.id.imgUserAvatar);
            btnReadPdf = itemView.findViewById(R.id.btnReadPdf);
            btnReadOnline = itemView.findViewById(R.id.btnReadOnline);
        }
    }
}