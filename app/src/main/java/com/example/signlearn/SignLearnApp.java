package com.example.signlearn;

import android.app.Application;
import android.util.Log;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class SignLearnApp extends Application {

    private static final String TAG = "SignLearnApp";

    @Override
    public void onCreate() {
        super.onCreate();

        try {
            // Vérifier si Firebase est déjà initialisé
            if (FirebaseApp.getApps(this).isEmpty()) {
                // Initialisation MANUELLE avec les options
                FirebaseOptions options = new FirebaseOptions.Builder()
                        .setProjectId("signlearn-fee07")
                        .setApplicationId("1:151686058832:android:77f0e00fb3eb978eb71255")
                        .setApiKey("AIzaSyBco4bRG2PTsvUYVFAQK4aonIQm7KG2TK0")
                        .build();

                FirebaseApp.initializeApp(this, options);
                Log.d(TAG, "✅ Firebase initialisé MANUELLEMENT avec succès");
            } else {
                Log.d(TAG, "ℹ️ Firebase déjà initialisé");
            }

            // Vérifier l'instance
            FirebaseApp app = FirebaseApp.getInstance();
            Log.d(TAG, "✅ Firebase App: " + app.getName());

        } catch (Exception e) {
            Log.e(TAG, "❌ ERREUR CRITIQUE Firebase", e);
        }
    }
}
