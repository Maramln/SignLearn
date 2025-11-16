package com.example.signlearn;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private EditText emailEditText, passwordEditText, confirmPasswordEditText;
    private Button registerButton;
    private TextView goToLoginText;
    private ProgressBar progressBar;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // 🔹 Initialiser Firebase (obligatoire avant FirebaseAuth / Firestore)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        auth = FirebaseAuth.getInstance();
        db   = FirebaseFirestore.getInstance();

        // 🔹 Lier les vues
        emailEditText         = findViewById(R.id.emailEditText);
        passwordEditText      = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton        = findViewById(R.id.registerButton);
        goToLoginText         = findViewById(R.id.goToLoginText);
        progressBar           = findViewById(R.id.progressBar);

        // 🔹 Bouton inscription
        registerButton.setOnClickListener(v -> registerUser());

        // 🔹 Lien vers écran de connexion
        goToLoginText.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {
        String email           = emailEditText.getText().toString().trim();
        String password        = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        // ✅ Vérifications de base
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email requis");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Mot de passe requis");
            return;
        }
        if (password.length() < 6) {
            passwordEditText.setError("Minimum 6 caractères");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Les mots de passe ne correspondent pas");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // 🔐 Création du compte Firebase Auth
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        createUserProfile(user);
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Erreur : utilisateur nul", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "❌ Erreur d'inscription", e);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    // 🔹 Création du document utilisateur dans Firestore
    private void createUserProfile(FirebaseUser user) {
        Map<String, Object> userProfile = new HashMap<>();
        userProfile.put("email", user.getEmail());
        userProfile.put("displayName",
                user.getEmail() != null ? user.getEmail().split("@")[0] : "Utilisateur");
        userProfile.put("createdAt", System.currentTimeMillis());
        userProfile.put("totalScore", 0);
        userProfile.put("level", 1);
        userProfile.put("completedModules", new ArrayList<String>());

        db.collection("users")
                .document(user.getUid())
                .set(userProfile)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Log.d(TAG, "✅ Profil créé dans Firestore");
                    Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();
                    goToMainActivity();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "❌ Erreur création profil", e);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void goToMainActivity() {
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
