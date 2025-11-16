package com.example.signlearn;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.signlearn.data.FirestoreDataSource;
import com.example.signlearn.model.Sign;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class Activity_lesson extends AppCompatActivity {

    private TextView lessonTitle;
    private TextView signWord;
    private TextView signDescription;
    private ImageView signImage;
    private Button nextButton;
    private Button goToQuizButton;

    private String moduleId;
    private String moduleTitleText;
    private List<Sign> signs = new ArrayList<>();
    private int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        lessonTitle = findViewById(R.id.lessonTitle);
        signWord = findViewById(R.id.signWord);
        signDescription = findViewById(R.id.signDescription);
        signImage = findViewById(R.id.signImage);
        nextButton = findViewById(R.id.nextButton);
        goToQuizButton = findViewById(R.id.goToQuizButton);

        moduleId = getIntent().getStringExtra("moduleId");
        moduleTitleText = getIntent().getStringExtra("moduleTitle");

        if (moduleId == null) {
            Toast.makeText(this, "Erreur : module introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (moduleTitleText != null) {
            lessonTitle.setText(moduleTitleText);
        }

        // Mettre à jour currentModule dans Firestore
        updateCurrentModule(moduleId);

        // Charger les signes depuis Firestore
        FirestoreDataSource.loadSignsForModule(moduleId, new FirestoreDataSource.SignsCallback() {
            @Override
            public void onSuccess(List<Sign> loadedSigns) {
                signs = loadedSigns;
                if (signs == null || signs.isEmpty()) {
                    Toast.makeText(Activity_lesson.this,
                            "Aucun signe pour ce module", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                showSign(currentIndex);
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(Activity_lesson.this,
                        "Erreur de chargement des signes : " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (signs != null && !signs.isEmpty()) {
                    currentIndex = (currentIndex + 1) % signs.size();
                    showSign(currentIndex);
                }
            }
        });

        goToQuizButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (signs != null && !signs.isEmpty()) {
                    Intent intent = new Intent(Activity_lesson.this, Activity_quiz.class);
                    intent.putExtra("moduleId", moduleId);
                    intent.putExtra("moduleTitle", moduleTitleText);
                    intent.putExtra("signs", new ArrayList<>(signs)); // Sign est Serializable
                    startActivity(intent);
                }
            }
        });
    }

    private void updateCurrentModule(String moduleId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users")
                .document(user.getUid())
                .update("currentModule", moduleId)
                .addOnFailureListener(e -> {
                    // tu peux log l'erreur si besoin
                });
    }

    private void showSign(int index) {
        if (signs == null || signs.isEmpty()) return;

        Sign sign = signs.get(index);
        signWord.setText(sign.getWord());
        signDescription.setText(sign.getDescription());

        String imageName = sign.getImageName(); // ex: "sign_a"
        int resId = getResources().getIdentifier(imageName, "drawable", getPackageName());
        if (resId != 0) {
            signImage.setImageResource(resId);
        } else {
            // image par défaut éventuelle
            // signImage.setImageResource(R.drawable.sign_default);
        }
    }
}
