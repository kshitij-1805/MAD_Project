package com.example.login;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/** @noinspection ALL*/
public class FilesAdapter extends RecyclerView.Adapter<FilesAdapter.ViewHolder> {
    private Context context;
    private List<UploadedFile> uploadedFiles;

    public FilesAdapter(Context context, List<UploadedFile> uploadedFiles) {
        this.context = context;
        this.uploadedFiles = uploadedFiles;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_uploaded_file, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UploadedFile uploadedFile = uploadedFiles.get(position);

        // Set original file name
        holder.tvFileName.setText(uploadedFile.getOriginalFileName());

        // Set clickable text for download
        String clickableText = "<a href=\"" + uploadedFile.getFileUrl() + "\">Click here to download</a>";
        holder.tvFileUrl.setText(Html.fromHtml(clickableText));
        holder.tvFileUrl.setMovementMethod(LinkMovementMethod.getInstance()); // Make the link clickable

        holder.tvFileUrl.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(uploadedFile.getFileUrl()));
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return uploadedFiles.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFileName;
        TextView tvFileUrl;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFileName = itemView.findViewById(R.id.tvFileName);
            tvFileUrl = itemView.findViewById(R.id.tvFileUrl);
        }
    }
}
