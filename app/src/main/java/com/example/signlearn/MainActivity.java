package com.example.signlearn;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.example.signlearn.adapter.ModuleAdapter;
import com.example.signlearn.data.FirestoreDataSource;
import com.example.signlearn.model.Module;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private RecyclerView moduleRecyclerView;
    private List<Module> modules = new ArrayList<>();
    private List<String> completedModulesUser = new ArrayList<>();

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "🚀 Démarrage de l'application");

        // Initialiser Firebase
        initializeFirebase();

        setContentView(R.layout.activity_main);

        moduleRecyclerView = findViewById(R.id.moduleRecyclerView);
        if (moduleRecyclerView != null) {
            moduleRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        // Vérifier l'authentification
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            goToLoginActivity();
            return;
        }

        Log.d(TAG, "👤 Utilisateur: " + currentUser.getEmail());
        loadModules();
    }

    private void initializeFirebase() {
        try {
            try {
                FirebaseApp app = FirebaseApp.getInstance();
                Log.d(TAG, "✅ Firebase déjà initialisé");
            } catch (IllegalStateException e) {
                FirebaseOptions options = new FirebaseOptions.Builder()
                        .setProjectId("signlearn-fee07")
                        .setApplicationId("1:151686058832:android:77f0e00fb3eb978eb71255")
                        .setApiKey("AIzaSyBco4bRG2PTsvUYVFAQK4aonIQm7KG2TK0")
                        .build();

                FirebaseApp.initializeApp(this, options);
                Log.d(TAG, "✅ Firebase initialisé");
            }

            auth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();

        } catch (Exception e) {
            Log.e(TAG, "❌ Erreur Firebase", e);
            Toast.makeText(this, "Erreur Firebase", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void loadModules() {
        Log.d(TAG, "📚 Chargement des modules...");

        FirestoreDataSource.loadModules(new FirestoreDataSource.ModulesCallback() {
            @Override
            public void onSuccess(List<Module> loadedModules) {
                Log.d(TAG, "✅ Modules chargés: " + loadedModules.size());
                modules = loadedModules;

                if (modules == null || modules.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Aucun module disponible", Toast.LENGTH_SHORT).show();
                    return;
                }

                FirebaseUser user = auth.getCurrentUser();
                if (user == null || user.isAnonymous()) {
                    setupAdapterWithoutLock();
                } else {
                    loadUserProgress();
                }
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "❌ Erreur chargement modules", e);
                Toast.makeText(MainActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUserProgress() {
        FirebaseUser user = auth.getCurrentUser();

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(this::onUserDocumentLoaded)
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Erreur chargement progression", e);
                    setupAdapterWithoutLock();
                });
    }

    private void onUserDocumentLoaded(@NonNull DocumentSnapshot doc) {
        if (doc.exists()) {
            Object cmObj = doc.get("completedModules");
            if (cmObj instanceof List) {
                completedModulesUser = (List<String>) cmObj;
                Log.d(TAG, "✅ Modules complétés: " + completedModulesUser.size());
            }
        }
        setupAdapterWithLock();
    }

    private void setupAdapterWithoutLock() {
        Log.d(TAG, "🔓 Mode sans verrouillage");
        ModuleAdapter adapter = new ModuleAdapter(modules, module -> {
            openModule(module);
        });
        moduleRecyclerView.setAdapter(adapter);
    }

    private void setupAdapterWithLock() {
        Log.d(TAG, "🔒 Mode avec verrouillage");
        ModuleAdapter adapter = new ModuleAdapter(modules, module -> {
            if (isModuleUnlocked(module)) {
                openModule(module);
            } else {
                Toast.makeText(
                        MainActivity.this,
                        "🔒 Termine le module précédent pour débloquer celui-ci !",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        adapter.setCompletedModules(completedModulesUser);
        moduleRecyclerView.setAdapter(adapter);
    }

    private boolean isModuleUnlocked(Module module) {
        int order = module.getOrder();

        // Le premier module est toujours débloqué
        if (order == 1) {
            return true;
        }

        // Si le module est déjà complété, il est accessible
        if (completedModulesUser != null && completedModulesUser.contains(module.getId())) {
            return true;
        }

        // Vérifier si le module précédent est complété
        int previousOrder = order - 1;
        for (Module m : modules) {
            if (m.getOrder() == previousOrder) {
                return completedModulesUser != null && completedModulesUser.contains(m.getId());
            }
        }

        return false;
    }

    private void openModule(Module module) {
        Intent intent = new Intent(MainActivity.this, Activity_lesson.class);
        intent.putExtra("moduleId", module.getId());
        intent.putExtra("moduleTitle", module.getTitle());
        intent.putExtra("moduleDescription", module.getDescription());
        startActivity(intent);
    }

    private void goToLoginActivity() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_profile) {
            Intent intent = new Intent(MainActivity.this, ProfilActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recharger les modules au retour pour mettre à jour les verrous
        if (auth.getCurrentUser() != null && !modules.isEmpty()) {
            loadUserProgress();
        }
    }
}