package com.example.login;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.List;

public class DocumentsActivity extends AppCompatActivity {

    private static final int PICK_FILE_REQUEST = 1;

    private Button btnChooseFile, btnUpload;
    private ProgressBar progressBar;
    private Uri fileUri;
    private String originalFileName; // Store the original file name

    private StorageReference storageReference;
    private DatabaseReference databaseReference;
    private RecyclerView recyclerViewFiles;
    private FilesAdapter filesAdapter;
    private List<UploadedFile> uploadedFilesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_documents);

        btnChooseFile = findViewById(R.id.btnChooseFile);
        btnUpload = findViewById(R.id.btnUpload);
        progressBar = findViewById(R.id.progressBar);
        recyclerViewFiles = findViewById(R.id.recyclerViewFiles);

        uploadedFilesList = new ArrayList<>();
        filesAdapter = new FilesAdapter(this, uploadedFilesList);
        recyclerViewFiles.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFiles.setAdapter(filesAdapter);

        storageReference = FirebaseStorage.getInstance().getReference("uploads");
        databaseReference = FirebaseDatabase.getInstance().getReference("uploads");

        btnChooseFile.setOnClickListener(v -> chooseFile());
        btnUpload.setOnClickListener(v -> uploadFile());

        loadUploadedFiles();
    }

    private void chooseFile() {
        Intent intent = new Intent();
        intent.setType("*/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select File"), PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            fileUri = data.getData();
            originalFileName = getOriginalFileName(fileUri); // Get the original file name
        }
    }

    // Retrieve the original file name from the URI
    private String getOriginalFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private void uploadFile() {
        if (fileUri != null) {
            progressBar.setVisibility(View.VISIBLE);
            StorageReference fileRef = storageReference.child(System.currentTimeMillis() + getFileExtension(fileUri));
            fileRef.putFile(fileUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(DocumentsActivity.this, "File Uploaded Successfully", Toast.LENGTH_SHORT).show();
                        getDownloadUrl(fileRef);
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(DocumentsActivity.this, "Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    })
                    .addOnProgressListener(snapshot -> {
                        double progress = (100.0 * snapshot.getBytesTransferred() / snapshot.getTotalByteCount());
                        progressBar.setProgress((int) progress);
                    });
        } else {
            Toast.makeText(this, "Please select a file", Toast.LENGTH_SHORT).show();
        }
    }

    private String getFileExtension(Uri uri) {
        String extension = "";
        if (uri != null) {
            String fileName = uri.getLastPathSegment();
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex > 0) {
                extension = fileName.substring(dotIndex);
            }
        }
        return extension;
    }

    private void getDownloadUrl(StorageReference fileRef) {
        fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
            String downloadUrl = uri.toString();
            String fileName = fileRef.getName();

            // Retrieve user details
            String userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            String userName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();

            // Create the UploadedFile object with user details and original file name
            UploadedFile uploadedFile = new UploadedFile(fileName, downloadUrl, userName, userEmail, originalFileName);
            databaseReference.push().setValue(uploadedFile);
        }).addOnFailureListener(e -> Log.e("DocumentsActivity", "Failed to get download URL: " + e.getMessage()));
    }

    private void loadUploadedFiles() {
        String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                uploadedFilesList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    UploadedFile uploadedFile = snapshot.getValue(UploadedFile.class);
                    if (uploadedFile != null && uploadedFile.getUploaderEmail() != null) {
                        // Check if the uploader's email matches the current user's email
                        if (uploadedFile.getUploaderEmail().equals(currentUserEmail)) {
                            uploadedFilesList.add(uploadedFile);
                        }
                    }
                }
                filesAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("DocumentsActivity", "Failed to load files: " + databaseError.getMessage());
            }
        });
    }
}


//ui reminder
//user interaction
//for reminder
//arrow
//underline
//card view


