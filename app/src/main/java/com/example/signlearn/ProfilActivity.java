package com.example.signlearn;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfilActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";

    // Vues
    private ImageView imgMascot;
    private TextView tvProfileTitle, tvProfileSubtitle;
    private TextView textScore, textLevel, textModules;
    private TextView textUserName, textUserEmail, textUserSince;
    private Button btnLogout;

    // Firebase
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        // Initialiser Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = auth.getCurrentUser();

        // Lier les vues
        imgMascot = findViewById(R.id.imgMascot);
        tvProfileTitle = findViewById(R.id.tvProfileTitle);
        tvProfileSubtitle = findViewById(R.id.tvProfileSubtitle);

        textScore = findViewById(R.id.textScore);
        textLevel = findViewById(R.id.textLevel);
        textModules = findViewById(R.id.textModules);

        textUserName = findViewById(R.id.textUserName);
        textUserEmail = findViewById(R.id.textUserEmail);
        textUserSince = findViewById(R.id.textUserSince);

        btnLogout = findViewById(R.id.btnLogout);

        // Si pas d’utilisateur connecté → retour vers login
        if (currentUser == null || currentUser.isAnonymous()) {
            Toast.makeText(this, "No user connected", Toast.LENGTH_SHORT).show();
            goToLogin();
            return;
        }

        // Charger les infos utilisateur
        loadUserProfile();

        // Déconnexion
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(ProfilActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
            goToLogin();
        });
    }

    private void loadUserProfile() {
        String uid = currentUser.getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(this::onUserDocumentLoaded)
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error loading profile", e);
                    Toast.makeText(ProfilActivity.this,
                            "Error loading profile: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void onUserDocumentLoaded(DocumentSnapshot doc) {
        if (!doc.exists()) {
            Log.w(TAG, "ℹ️ User document not found");
            // On remplit avec les infos de FirebaseAuth minimum
            String email = currentUser.getEmail() != null ? currentUser.getEmail() : "-";
            String displayName = currentUser.getDisplayName() != null
                    ? currentUser.getDisplayName()
                    : email.split("@")[0];

            textUserName.setText(displayName);
            textUserEmail.setText(email);
            textUserSince.setText("-");

            textScore.setText("0");
            textLevel.setText("1");
            textModules.setText("0");
            return;
        }

        // Email & nom
        String email = doc.getString("email");
        String displayName = doc.getString("displayName");

        if (email == null && currentUser.getEmail() != null) {
            email = currentUser.getEmail();
        }
        if (displayName == null && email != null) {
            displayName = email.split("@")[0];
        }

        textUserEmail.setText(email != null ? email : "-");
        textUserName.setText(displayName != null ? displayName : "-");

        // Date de création (createdAt en millis)
        Object createdAtObj = doc.get("createdAt");
        if (createdAtObj instanceof Long) {
            long createdAt = (Long) createdAtObj;
            String formatted = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(new Date(createdAt));
            textUserSince.setText(formatted);
        } else {
            textUserSince.setText("-");
        }

        // Score & niveau
        long totalScore = 0;
        long level = 1;

        Object scoreObj = doc.get("totalScore");
        if (scoreObj instanceof Long) {
            totalScore = (Long) scoreObj;
        } else if (scoreObj instanceof Double) {
            totalScore = ((Double) scoreObj).longValue();
        }

        Object levelObj = doc.get("level");
        if (levelObj instanceof Long) {
            level = (Long) levelObj;
        } else if (levelObj instanceof Double) {
            level = ((Double) levelObj).longValue();
        }

        textScore.setText(String.valueOf(totalScore));
        textLevel.setText(String.valueOf(level));

        // Modules complétés
        int completedCount = 0;
        Object completedObj = doc.get("completedModules");
        if (completedObj instanceof List) {
            completedCount = ((List<?>) completedObj).size();
        }
        textModules.setText(String.valueOf(completedCount));

        Log.d(TAG, "✅ Profile loaded: level=" + level + ", score=" + totalScore
                + ", modules=" + completedCount);
    }

    private void goToLogin() {
        Intent intent = new Intent(ProfilActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
