package main;



import java.io.*;
import java.util.List;
import lexical.Analyseur_lexical;
import lexical.TOKEN;
import syntaxique.Analyseur_syntaxique;

public class Main {
    public static void main(String[] args) {
        String cheminFichier = "C:\\Users\\DELL\\Documents\\NetBeansProjects\\PROJET-COMPIL\\src\\fichiertxt\\Php.txt";
        String code = lireFichier(cheminFichier);

        if (code == null) {
            System.err.println("Erreur lecture fichier !");
            return;
        }

        // Étape 1 : Analyse lexicale
        Analyseur_lexical lex = new Analyseur_lexical(code);
        List<TOKEN> tokens = lex.Analyser();

        // Affichage des tokens pour debug
        System.out.println("=== Tokens ===");
        for (TOKEN t : tokens) {
            System.out.println(t.lexeme + " -> " + t.token);
        }

        // Étape 2 : Analyse syntaxique
        Analyseur_syntaxique parser = new Analyseur_syntaxique(tokens);
        parser.analyser();
    }

    // Méthode pour lire tout le contenu d'un fichier dans une String
    private static String lireFichier(String chemin) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(chemin))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                sb.append(ligne).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return sb.toString();
    }
}