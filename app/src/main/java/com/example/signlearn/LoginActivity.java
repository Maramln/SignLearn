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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText emailEditText, passwordEditText;
    private Button loginButton, registerButton;
    private TextView forgotPasswordText, guestModeText;
    private ProgressBar progressBar;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialiser Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Vérifier si l'utilisateur est déjà connecté
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            goToMainActivity();
            return;
        }

        // Initialiser les vues
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        forgotPasswordText = findViewById(R.id.forgotPasswordText);
        guestModeText = findViewById(R.id.guestModeText);
        progressBar = findViewById(R.id.progressBar);

        // Connexion
        loginButton.setOnClickListener(v -> loginUser());

        // Inscription
        registerButton.setOnClickListener(v -> registerUser());

        // Mot de passe oublié
        forgotPasswordText.setOnClickListener(v -> resetPassword());

        // Mode invité
        guestModeText.setOnClickListener(v -> continueAsGuest());
    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email requis");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Mot de passe requis");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    progressBar.setVisibility(View.GONE);
                    Log.d(TAG, "✅ Connexion réussie");
                    Toast.makeText(this, "Bienvenue !", Toast.LENGTH_SHORT).show();
                    goToMainActivity();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "❌ Erreur de connexion", e);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void registerUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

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

        progressBar.setVisibility(View.VISIBLE);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        createUserProfile(user);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "❌ Erreur d'inscription", e);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void createUserProfile(FirebaseUser user) {
        Map<String, Object> userProfile = new HashMap<>();
        userProfile.put("email", user.getEmail());
        userProfile.put("displayName", user.getEmail().split("@")[0]);
        userProfile.put("createdAt", System.currentTimeMillis());
        userProfile.put("totalScore", 0);
        userProfile.put("level", 1);
        userProfile.put("completedModules", new ArrayList<>());

        db.collection("users")
                .document(user.getUid())
                .set(userProfile)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Log.d(TAG, "✅ Profil créé");
                    Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();
                    goToMainActivity();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "❌ Erreur création profil", e);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void resetPassword() {
        String email = emailEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Entrez votre email");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Email de réinitialisation envoyé", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void continueAsGuest() {
        auth.signInAnonymously()
                .addOnSuccessListener(authResult -> {
                    Log.d(TAG, "✅ Mode invité activé");
                    Toast.makeText(this, "Mode invité (progression non sauvegardée)", Toast.LENGTH_SHORT).show();
                    goToMainActivity();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Erreur mode invité", e);
                    Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void goToMainActivity() {
        // Vérifier et mettre à jour la structure utilisateur
        FirebaseUser user = auth.getCurrentUser();
        if (user != null && !user.isAnonymous()) {
            ensureUserStructure(user.getUid());
        }

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void ensureUserStructure(String userId) {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Map<String, Object> updates = new HashMap<>();
                        boolean needsUpdate = false;

                        // Vérifier totalScore
                        if (!doc.contains("totalScore")) {
                            updates.put("totalScore", 0);
                            needsUpdate = true;
                        }

                        // Vérifier level
                        if (!doc.contains("level")) {
                            updates.put("level", 1);
                            needsUpdate = true;
                        }

                        // Vérifier completedModules
                        if (!doc.contains("completedModules")) {
                            updates.put("completedModules", new ArrayList<String>());
                            needsUpdate = true;
                        }

                        // Appliquer les mises à jour si nécessaire
                        if (needsUpdate) {
                            db.collection("users")
                                    .document(userId)
                                    .update(updates)
                                    .addOnSuccessListener(aVoid ->
                                            Log.d(TAG, "✅ Structure utilisateur mise à jour"))
                                    .addOnFailureListener(e ->
                                            Log.e(TAG, "❌ Erreur mise à jour structure", e));
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Log.e(TAG, "❌ Erreur vérification structure", e));
    }
}