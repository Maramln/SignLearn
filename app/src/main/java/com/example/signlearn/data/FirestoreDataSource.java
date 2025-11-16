package com.example.signlearn.data;

import androidx.annotation.NonNull;

import com.example.signlearn.model.Module;
import com.example.signlearn.model.Sign;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FirestoreDataSource {

    // On fournit un getter pour obtenir l'instance APRES init de Firebase
    private static FirebaseFirestore getDb() {
        return FirebaseFirestore.getInstance();
    }

    // ---------- Callback pour les modules ----------
    public interface ModulesCallback {
        void onSuccess(List<Module> modules);
        void onError(Exception e);
    }

    // ---------- Callback pour les signes ----------
    public interface SignsCallback {
        void onSuccess(List<Sign> signs);
        void onError(Exception e);
    }

    /**
     * Charge tous les modules depuis la collection "modules"
     */
    public static void loadModules(final ModulesCallback callback) {
        getDb().collection("modules")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        List<Module> modules = new ArrayList<>();

                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            String id = doc.getId();
                            String title = doc.getString("title");
                            String description = doc.getString("description");
                            Long orderLong = doc.getLong("order");
                            int order = (orderLong != null) ? orderLong.intValue() : 0;

                            Module module = new Module(id, title, description, order, null);
                            modules.add(module);
                        }

                        // trier par order
                        Collections.sort(modules, new Comparator<Module>() {
                            @Override
                            public int compare(Module m1, Module m2) {
                                return Integer.compare(m1.getOrder(), m2.getOrder());
                            }
                        });

                        callback.onSuccess(modules);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(e);
                    }
                });
    }

    /**
     * Charge les signes d'un module (sous-collection "signs")
     */
    public static void loadSignsForModule(String moduleId, final SignsCallback callback) {
        getDb().collection("modules")
                .document(moduleId)
                .collection("signs")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        List<Sign> signs = new ArrayList<>();

                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            String id = doc.getId();
                            String word = doc.getString("word");
                            String description = doc.getString("description");

                            // ✅ CORRECTION : Chercher "img_name" au lieu de "image_name"
                            String image_name = doc.getString("img_name");

                            Long orderLong = doc.getLong("order");
                            int order = (orderLong != null) ? orderLong.intValue() : 0;

                            Sign sign = new Sign(id, word, description, image_name, order);
                            signs.add(sign);
                        }

                        // trier par order
                        Collections.sort(signs, new Comparator<Sign>() {
                            @Override
                            public int compare(Sign s1, Sign s2) {
                                return Integer.compare(s1.getOrder(), s2.getOrder());
                            }
                        });

                        callback.onSuccess(signs);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(e);
                    }
                });
    }
}
