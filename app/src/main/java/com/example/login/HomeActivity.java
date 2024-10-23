package com.example.login;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private TextView tvUserName, tvLastLogin;
    private ShapeableImageView profileImage;
    private Button btnMyDocuments, btnMedicineReminders, btnAIAssistant, btnLogOut;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Initialize Views
        profileImage = findViewById(R.id.profileImage);
        tvUserName = findViewById(R.id.tvUserName);
        tvLastLogin = findViewById(R.id.tvLastLogin);
        btnMyDocuments = findViewById(R.id.btnMyDocuments);
        btnMedicineReminders = findViewById(R.id.btnMedicineReminders);
        btnAIAssistant = findViewById(R.id.btnAIAssistant);
        btnLogOut = findViewById(R.id.btnLogOut);

        // Check if the user is signed in
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            // User is signed in, display user info
            tvUserName.setText("Welcome, " + currentUser.getDisplayName());

            // Retrieve and format last sign-in timestamp
            long lastSignInTimestamp = currentUser.getMetadata().getLastSignInTimestamp();
            if (lastSignInTimestamp != 0) {
                // Create a date object from the timestamp
                Date lastSignInDate = new Date(lastSignInTimestamp);
                // Format the date to a more readable format
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
                String formattedDate = dateFormat.format(lastSignInDate);

                tvLastLogin.setText("Last login: " + formattedDate);
            } else {
                tvLastLogin.setText("Last login: Not available");
            }

            // Load profile image using Glide
            Glide.with(this).load(currentUser.getPhotoUrl()).into(profileImage);
        } else {
            // User is not signed in, redirect to login
            startActivity(new Intent(HomeActivity.this, MainActivity.class));
            finish();
        }

        btnLogOut.setOnClickListener(new View.OnClickListener(){
            public void onClick(View view){
                auth.signOut();
                startActivity(new Intent(HomeActivity.this, MainActivity.class));
                finish();
                Toast.makeText(HomeActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            }
        });

        // Button listeners
        btnMyDocuments.setOnClickListener(view -> startActivity(new Intent(HomeActivity.this, DocumentsActivity.class)));
        btnMedicineReminders.setOnClickListener(view -> startActivity(new Intent(HomeActivity.this, RemindersActivity.class)));
        btnAIAssistant.setOnClickListener(view -> startActivity(new Intent(HomeActivity.this, AIActivity.class)));
    }
}