package com.example.signlearn.data;

import com.example.signlearn.model.Module;
import com.example.signlearn.model.Sign;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SampleData {

    private static List<Module> cachedModules = null;

    /**
     * Retourne tous les modules, triés par "order".
     */
    public static List<Module> getModules() {
        if (cachedModules == null) {
            cachedModules = buildModules();
        }
        List<Module> modulesCopy = new ArrayList<>(cachedModules);
        // Compatibilité avec anciennes API : pas de lambda
        Collections.sort(modulesCopy, new Comparator<Module>() {
            @Override
            public int compare(Module m1, Module m2) {
                return Integer.compare(m1.getOrder(), m2.getOrder());
            }
        });
        return modulesCopy;
    }

    /**
     * Retourne un module par son id (ou null s'il n'existe pas).
     */
    public static Module getModuleById(String moduleId) {
        if (cachedModules == null) {
            cachedModules = buildModules();
        }
        for (Module m : cachedModules) {
            if (m.getId().equals(moduleId)) {
                return m;
            }
        }
        return null;
    }

    /**
     * Retourne la liste des signes pour un module donné.
     */
    public static List<Sign> getSignsForModule(String moduleId) {
        Module module = getModuleById(moduleId);
        if (module == null) {
            return new ArrayList<>();
        }
        List<Sign> signs = new ArrayList<>(module.getSigns());
        Collections.sort(signs, new Comparator<Sign>() {
            @Override
            public int compare(Sign s1, Sign s2) {
                return Integer.compare(s1.getOrder(), s2.getOrder());
            }
        });
        return signs;
    }

    /**
     * Construit toutes les données de test (modules + signes).
     */
    private static List<Module> buildModules() {
        List<Module> modules = new ArrayList<>();

        // ---------------- MODULE 1 : ALPHABET ----------------
        List<Sign> alphabetSigns = new ArrayList<>();
        alphabetSigns.add(new Sign("alphabet_a",
                "A",
                "Lettre A en langue des signes.",
                "sign_a",   // 👈 nom du drawable
                1
        ));
        alphabetSigns.add(new Sign(
                "alphabet_b",
                "B",
                "Lettre B en langue des signes.",
                "sign_b",
                2
        ));
        alphabetSigns.add(new Sign(
                "alphabet_c",
                "C",
                "Lettre C en langue des signes.",
                "sign_c",
                3
        ));
        alphabetSigns.add(new Sign(
                "alphabet_d",
                "D",
                "Lettre D en langue des signes.",
                "sign_d",
                4
        ));
        alphabetSigns.add(new Sign(
                "alphabet_e",
                "E",
                "Lettre E en langue des signes.",
                "sign_e",
                5
        ));

        Module alphabetModule = new Module(
                "module_alphabet",
                "Alphabet",
                "Apprends les lettres de l'alphabet en langue des signes.",
                1,
                alphabetSigns
        );
        modules.add(alphabetModule);

        // ---------------- MODULE 2 : SALUTATIONS ----------------
        List<Sign> greetingSigns = new ArrayList<>();
        greetingSigns.add(new Sign(
                "greet_hello",
                "Bonjour",
                "Signe pour dire bonjour.",
                "sign_hello",
                1
        ));
        greetingSigns.add(new Sign(
                "greet_goodbye",
                "Au revoir",
                "Signe pour dire au revoir.",
                "sign_goodbye",
                2
        ));
        greetingSigns.add(new Sign(
                "greet_thanks",
                "Merci",
                "Signe pour dire merci.",
                "sign_thanks",
                3
        ));
        greetingSigns.add(new Sign(
                "greet_please",
                "S'il te plaît",
                "Signe pour dire s'il te plaît.",
                "sign_please",
                4
        ));

        Module greetingsModule = new Module(
                "module_greetings",
                "Salutations",
                "Les salutations et formules de politesse.",
                2,
                greetingSigns
        );
        modules.add(greetingsModule);

        // ---------------- MODULE 3 : FAMILLE ----------------
        List<Sign> familySigns = new ArrayList<>();
        familySigns.add(new Sign(
                "family_mother",
                "Maman",
                "Signe pour dire maman.",
                "sign_mother",
                1
        ));
        familySigns.add(new Sign(
                "family_father",
                "Papa",
                "Signe pour dire papa.",
                "sign_father",
                2
        ));
        familySigns.add(new Sign(
                "family_brother",
                "Frère",
                "Signe pour dire frère.",
                "sign_brother",
                3
        ));
        familySigns.add(new Sign(
                "family_sister",
                "Soeur",
                "Signe pour dire soeur.",
                "sign_sister",
                4
        ));

        Module familyModule = new Module(
                "module_family",
                "Famille",
                "Les membres de la famille en langue des signes.",
                3,
                familySigns
        );
        modules.add(familyModule);

        // ---------------- MODULE 4 : ÉCOLE ----------------
        List<Sign> schoolSigns = new ArrayList<>();
        schoolSigns.add(new Sign(
                "school_teacher",
                "Professeur",
                "Signe pour dire professeur.",
                "sign_teacher",
                1
        ));
        schoolSigns.add(new Sign(
                "school_student",
                "Élève",
                "Signe pour dire élève.",
                "sign_student",
                2
        ));
        schoolSigns.add(new Sign(
                "school_school",
                "École",
                "Signe pour dire école.",
                "sign_school",
                3
        ));
        schoolSigns.add(new Sign(
                "school_book",
                "Livre",
                "Signe pour dire livre.",
                "sign_book",
                4
        ));

        Module schoolModule = new Module(
                "module_school",
                "École",
                "Le vocabulaire de base de l'école.",
                4,
                schoolSigns
        );
        modules.add(schoolModule);

        // ---------------- MODULE 5 : ÉMOTIONS ----------------
        List<Sign> emotionSigns = new ArrayList<>();
        emotionSigns.add(new Sign(
                "emotion_happy",
                "Content",
                "Signe pour dire que tu es content.",
                "sign_happy",
                1
        ));
        emotionSigns.add(new Sign(
                "emotion_sad",
                "Triste",
                "Signe pour dire que tu es triste.",
                "sign_sad",
                2
        ));
        emotionSigns.add(new Sign(
                "emotion_angry",
                "Fâché",
                "Signe pour dire que tu es fâché.",
                "sign_angry",
                3
        ));
        emotionSigns.add(new Sign(
                "emotion_scared",
                "Effrayé",
                "Signe pour dire que tu as peur.",
                "sign_scared",
                4
        ));

        Module emotionModule = new Module(
                "module_emotions",
                "Émotions",
                "Exprime tes émotions en langue des signes.",
                5,
                emotionSigns
        );
        modules.add(emotionModule);

        return modules;
    }
}
