
package syntaxique;

import lexical.TOKEN;
import java.util.List;
import java.util.ArrayList;

public class Analyseur_syntaxique {
    private List<TOKEN> tokens;
    private int i = 0;
    private boolean erreur = false;
    private List<String> erreurs = new ArrayList<>(); // Liste des erreurs

    public Analyseur_syntaxique(List<TOKEN> tokens) {
        this.tokens = tokens;
    }

    // Méthode principale pour analyser le programme
    public void analyser() {
        S(); // Commence par l'analyse du programme
        if (!erreur && i == tokens.size()) {
            System.out.println("Programme syntaxiquement correct !");
        } else {
            System.err.println("Erreurs de syntaxe :");
            for (String err : erreurs) {
                System.err.println(err);
            }
        }
    }
    private void variable() {
    // Vérifie si le token actuel est de type "VARIABLE"
    if (!match(TOKEN.TYPETOKEN.VARIABLE)) {
        erreur("Variable attendue");
    }
}

    // Programme : PHP_OPEN <liste_instructions> PHP_CLOSE
    private void S() {
        if (i < tokens.size() && tokens.get(i).token == TOKEN.TYPETOKEN.PHP_OPEN) {
            i++; 
            liste_instructions();  
            if (i < tokens.size() && tokens.get(i).token == TOKEN.TYPETOKEN.PHP_CLOSE) {
                i++;  
            } else {
                erreur("PHP_CLOSE attendu à la fin du programme");
            }
        } else {
            erreur("PHP_OPEN attendu au début du programme");
        }
    }

   
    private void liste_instructions() {
        while (i < tokens.size() && !erreur &&
                tokens.get(i).token != TOKEN.TYPETOKEN.PHP_CLOSE &&
                tokens.get(i).token != TOKEN.TYPETOKEN.RBRACE) {
            instruction();
        }
    }

    // Instruction : déclaration | affectation | echo | return | opérateur ternaire
    private void instruction() {
        if (i >= tokens.size()) return;
        TOKEN t = tokens.get(i);

        // Gestion des déclarations, affectations, etc.
        if (t.token == TOKEN.TYPETOKEN.CLASS) {
            declaration_classe();
        } else if (t.token == TOKEN.TYPETOKEN.FUNCTION) {
            declaration_methode();
        } else if (t.token == TOKEN.TYPETOKEN.CONST || t.token == TOKEN.TYPETOKEN.VARIABLE) {
            affectation();
        } else if (t.token == TOKEN.TYPETOKEN.ECHO) {
            echo_instr();
        } else if (t.token == TOKEN.TYPETOKEN.RETURN) {
            return_instr();
        } else if (t.token == TOKEN.TYPETOKEN.WHILE || t.token == TOKEN.TYPETOKEN.FOR|| t.token == TOKEN.TYPETOKEN.ELSE|| t.token == TOKEN.TYPETOKEN.ELSEIF
                || t.token == TOKEN.TYPETOKEN.FOREACH|| t.token == TOKEN.TYPETOKEN.SWITCH|| t.token == TOKEN.TYPETOKEN.CASE||
                t.token == TOKEN.TYPETOKEN.DO) {
            // Ajouter skipBlock pour ignorer les boucles "while" et "for" etc
            skipBlock();
        } else {
            erreur("Instruction inattendue : " + t.lexeme);
        }
    }

    // Skip un bloc de code jusqu'à un marqueur spécifique (ex: '}')
    private void skipBlock() {
        while (i < tokens.size() && tokens.get(i).token != TOKEN.TYPETOKEN.RBRACE) {
            i++;
        }
        if (i < tokens.size() && tokens.get(i).token == TOKEN.TYPETOKEN.RBRACE) {
            i++; // Consomme le '}'
        }
    }

    // Déclaration de classe : class IDENT { <liste_instructions> }
    private void declaration_classe() {
        match(TOKEN.TYPETOKEN.CLASS);
        if (match(TOKEN.TYPETOKEN.IDENTIFIER)) {
            if (match(TOKEN.TYPETOKEN.LBRACE)) {
                liste_instructions();
                if (!match(TOKEN.TYPETOKEN.RBRACE)) {
                    erreur("} attendu après déclaration de classe");
                }
            } else erreur("{ attendu après nom de classe");
        } else erreur("Nom de classe attendu");
    }

    // Déclaration de méthode : function IDENT ( ) { <liste_instructions> }
    private void declaration_methode() {
        match(TOKEN.TYPETOKEN.FUNCTION);
        if (match(TOKEN.TYPETOKEN.IDENTIFIER)) {
            if (match(TOKEN.TYPETOKEN.LPAREN)) {
                arguments(); // paramètres
                if (match(TOKEN.TYPETOKEN.RPAREN)) {
                    if (match(TOKEN.TYPETOKEN.LBRACE)) {
                        liste_instructions();
                        if (!match(TOKEN.TYPETOKEN.RBRACE)) {
                            erreur("} attendu après déclaration de méthode");
                        }
                    } else erreur("{ attendu après méthode");
                } else erreur(") attendu après ( dans méthode");
            } else erreur("( attendu après nom de méthode");
        } else erreur("Nom de méthode attendu");
    }

    // Affectation : variable | const = expression ;
    private void affectation() {
        if (match(TOKEN.TYPETOKEN.CONST)) {
            if (!match(TOKEN.TYPETOKEN.IDENTIFIER)) {
                erreur("Nom de constante attendu");
            }
        } else {
            variable();
        }
        if (match(TOKEN.TYPETOKEN.EQUALS)) {
            expression();
            if (!match(TOKEN.TYPETOKEN.SEMICOLON)) {
                erreur("; attendu après affectation");
            }
        } else {
            erreur("= attendu après variable ou constante");
        }
    }

    // Echo : echo <variable|chaine> ;
    private void echo_instr() {
        match(TOKEN.TYPETOKEN.ECHO);
        expression();
        if (!match(TOKEN.TYPETOKEN.SEMICOLON)) {
            erreur("; attendu après echo");
        }
    }

    // Return : return expression ;
    private void return_instr() {
        match(TOKEN.TYPETOKEN.RETURN);
        expression();
        if (!match(TOKEN.TYPETOKEN.SEMICOLON)) {
            erreur("; attendu après return");
        }
    }

    // Expression : comparaison [opérateur_ternaire]
    private void expression() {
        comparaison();
        if (match(TOKEN.TYPETOKEN.QUESTION)) {
            expression();
            if (!match(TOKEN.TYPETOKEN.COLON)) {
                erreur(": attendu dans opérateur ternaire");
            }
            expression();
        }
    }

    // Comparaison : terme [op_comparaison terme]
    private void comparaison() {
        terme();
        if (i < tokens.size() &&
                (tokens.get(i).token == TOKEN.TYPETOKEN.EQEQ ||
                        tokens.get(i).token == TOKEN.TYPETOKEN.NEQ ||
                        tokens.get(i).token == TOKEN.TYPETOKEN.GT ||
                        tokens.get(i).token == TOKEN.TYPETOKEN.GTE ||
                        tokens.get(i).token == TOKEN.TYPETOKEN.LT ||
                        tokens.get(i).token == TOKEN.TYPETOKEN.LTE)) {
            i++;
            terme();
        }
    }

    // Terme : variable | number | chaine | true | false | IDENTIFIER(arguments) | (expression)
    private void terme() {
        if (i >= tokens.size()) return;
        TOKEN t = tokens.get(i);
        if (t.token == TOKEN.TYPETOKEN.VARIABLE ||
                t.token == TOKEN.TYPETOKEN.NUMBER ||
                t.token == TOKEN.TYPETOKEN.CHAINE ||
                t.token == TOKEN.TYPETOKEN.TRUE ||
                t.token == TOKEN.TYPETOKEN.FALSE) {
            i++;
        } else if (t.token == TOKEN.TYPETOKEN.IDENTIFIER) {
            i++;
            if (match(TOKEN.TYPETOKEN.LPAREN)) {
                arguments();
                if (!match(TOKEN.TYPETOKEN.RPAREN)) {
                    erreur(") attendu après arguments");
                }
            }
        } else if (t.token == TOKEN.TYPETOKEN.LPAREN) {
            i++;
            expression();
            if (!match(TOKEN.TYPETOKEN.RPAREN)) {
                erreur(") attendu");
            }
        } else {
            erreur("Terme inattendu : " + t.lexeme);
        }
    }

    // Arguments : expression [, expression]*
    private void arguments() {
        if (i < tokens.size() &&
                (tokens.get(i).token == TOKEN.TYPETOKEN.VARIABLE ||
                        tokens.get(i).token == TOKEN.TYPETOKEN.NUMBER ||
                        tokens.get(i).token == TOKEN.TYPETOKEN.CHAINE)) {
            expression();
            while (match(TOKEN.TYPETOKEN.COMMA)) {
                expression();
            }
        }
    }

    // Correspondance d'un token
    private boolean match(TOKEN.TYPETOKEN tokenType) {
        if (i < tokens.size() && tokens.get(i).token == tokenType) {
            i++;
            return true;
        }
        return false;
    }

    // Gestion des erreurs
    private void erreur(String message) {
        erreur = true;
        erreurs.add("Erreur à la position " + i + " : " + message);
    }
}