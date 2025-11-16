package com.example.signlearn;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.signlearn.model.Sign;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Activity_quiz extends AppCompatActivity {

    private static final String TAG = "Activity_quiz";

    private TextView quizTitle;
    private TextView questionCounter;
    private TextView scoreText;
    private ImageView quizSignImage;
    private Button answerButton1;
    private Button answerButton2;
    private Button answerButton3;
    private Button answerButton4;

    private String moduleId;
    private String moduleTitleText;
    private List<Sign> signs;
    private List<Sign> questionOrder;

    private int currentQuestionIndex = 0;
    private int score = 0;

    private Button[] answerButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        quizTitle = findViewById(R.id.quizTitle);
        questionCounter = findViewById(R.id.questionCounter);
        scoreText = findViewById(R.id.scoreText);
        quizSignImage = findViewById(R.id.quizSignImage);
        answerButton1 = findViewById(R.id.answerButton1);
        answerButton2 = findViewById(R.id.answerButton2);
        answerButton3 = findViewById(R.id.answerButton3);
        answerButton4 = findViewById(R.id.answerButton4);

        answerButtons = new Button[]{answerButton1, answerButton2, answerButton3, answerButton4};

        moduleId = getIntent().getStringExtra("moduleId");
        moduleTitleText = getIntent().getStringExtra("moduleTitle");
        signs = (ArrayList<Sign>) getIntent().getSerializableExtra("signs");

        if (moduleTitleText != null) {
            quizTitle.setText("Quiz - " + moduleTitleText);
        }

        if (signs == null || signs.size() < 2) {
            Toast.makeText(this, "Pas assez de signes pour le quiz", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        questionOrder = new ArrayList<>(signs);
        Collections.shuffle(questionOrder);

        for (int i = 0; i < answerButtons.length; i++) {
            final Button b = answerButtons[i];
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    checkAnswer(b.getText().toString());
                }
            });
        }

        setupQuestion();
    }

    private void setupQuestion() {
        if (currentQuestionIndex >= questionOrder.size()) {
            onQuizFinished();
            return;
        }

        Sign currentSign = questionOrder.get(currentQuestionIndex);

        String imageName = currentSign.getImageName();
        int resId = getResources().getIdentifier(imageName, "drawable", getPackageName());
        if (resId != 0) {
            quizSignImage.setImageResource(resId);
        }

        questionCounter.setText("Question " + (currentQuestionIndex + 1)
                + "/" + questionOrder.size());
        scoreText.setText("Score : " + score);

        List<String> options = new ArrayList<>();
        options.add(currentSign.getWord());

        List<Sign> otherSigns = new ArrayList<>(signs);
        otherSigns.remove(currentSign);
        Collections.shuffle(otherSigns);

        int nbWrong = Math.min(3, otherSigns.size());
        for (int i = 0; i < nbWrong; i++) {
            options.add(otherSigns.get(i).getWord());
        }

        while (options.size() < 4) {
            options.add(currentSign.getWord());
        }

        Collections.shuffle(options);

        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setText(options.get(i));
        }
    }

    private void checkAnswer(String selectedAnswer) {
        Sign currentSign = questionOrder.get(currentQuestionIndex);
        String correctAnswer = currentSign.getWord();

        if (selectedAnswer.equals(correctAnswer)) {
            score++;
            Toast.makeText(this, "✅ Bravo !", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "❌ Incorrect. Réponse : " + correctAnswer,
                    Toast.LENGTH_SHORT).show();
        }

        currentQuestionIndex++;
        setupQuestion();
    }

    private void onQuizFinished() {
        int totalQuestions = questionOrder.size();
        int percentage = (score * 100) / totalQuestions;

        Toast.makeText(this,
                "🎉 Quiz terminé !\nScore : " + score + "/" + totalQuestions +
                        " (" + percentage + "%)",
                Toast.LENGTH_LONG).show();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            Log.d(TAG, "Utilisateur invité - score non sauvegardé");
            finish();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = user.getUid();

        // 1. Récupérer les données actuelles de l'utilisateur
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        updateUserProgress(documentSnapshot, percentage);
                    } else {
                        Log.e(TAG, "Document utilisateur introuvable");
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Erreur lecture utilisateur", e);
                    Toast.makeText(this, "Erreur sauvegarde", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void updateUserProgress(DocumentSnapshot userDoc, int percentage) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Récupérer le score actuel
        Long currentTotalScore = userDoc.getLong("totalScore");
        int oldTotalScore = (currentTotalScore != null) ? currentTotalScore.intValue() : 0;

        // Ajouter le score du quiz
        final int newTotalScore = oldTotalScore + score;

        // Calculer le nouveau niveau (1 niveau = 100 points)
        final int newLevel = (newTotalScore / 100) + 1;

        // Préparer les mises à jour
        Map<String, Object> updates = new HashMap<>();
        updates.put("totalScore", newTotalScore);
        updates.put("level", newLevel);

        // Si le score est suffisant (80%+), marquer le module comme complété
        if (percentage >= 80 && moduleId != null) {
            updates.put("completedModules", FieldValue.arrayUnion(moduleId));

            // Sauvegarder la progression du module
            Map<String, Object> moduleProgress = new HashMap<>();
            moduleProgress.put("completed", true);
            moduleProgress.put("score", percentage);
            moduleProgress.put("attempts", FieldValue.increment(1));
            moduleProgress.put("completedAt", System.currentTimeMillis());

            updates.put("moduleProgress." + moduleId, moduleProgress);
        }

        // Mettre à jour l'utilisateur
        db.collection("users")
                .document(userId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Score sauvegardé: " + newTotalScore + " | Niveau: " + newLevel);

                    // Afficher un message de félicitations
                    if (percentage >= 80) {
                        Toast.makeText(this,
                                "🎉 Module complété !\n⭐ Niveau " + newLevel + " | Score total: " + newTotalScore,
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "💪 Continue tes efforts !\nScore total: " + newTotalScore,
                                Toast.LENGTH_SHORT).show();
                    }

                    // Retour à MainActivity après 2 secondes
                    new android.os.Handler().postDelayed(() -> {
                        Intent intent = new Intent(Activity_quiz.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    }, 2000);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Erreur sauvegarde score", e);
                    Toast.makeText(this, "Erreur sauvegarde", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
}