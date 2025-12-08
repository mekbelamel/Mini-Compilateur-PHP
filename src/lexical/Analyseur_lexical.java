package lexical;
import java.util.List;
import java.util.ArrayList;
import syntaxique.*;

public class Analyseur_lexical {
    

    int i = 0;
    String code;
    String mot;
    private List<String> erreurs = new ArrayList<>();

    public Analyseur_lexical(String code){
        this.code = code;
        mot = "";
    }

    // Vérifie si c est une lettre ou _
    public boolean est_caractere(char c){
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    // Vérifie si c est un chiffre
    public boolean est_chiffre(char c){
        return (c >= '0' && c <= '9');
    }

    // Sauter les espaces et tabulations
    public void sauterBlanc(){
        while(i < code.length() && (code.charAt(i) == ' ' || code.charAt(i) == '\t' || code.charAt(i) == '\r'||code.charAt(i) == '\n')){
            i = i + 1;
        }
    }

    // Ignorer les commentaires
   public void ignorerCommentaire(){
    if (i + 1 < code.length() && code.charAt(i) == '/' && code.charAt(i+1) == '/') {
        // Commentaire sur une ligne
        i = i + 2; // On saute les deux premiers caractères "//"
        while(i < code.length() && code.charAt(i) != '\n') {
            i = i + 1; // On saute les caractères jusqu'à la fin de la ligne
        }
        if (i < code.length()) {
            i = i + 1; // On saute le '\n' pour commencer la ligne suivante
        }
    } else if (i + 1 < code.length() && code.charAt(i) == '/' && code.charAt(i+1) == '*') {
        // Commentaire multi-lignes
        i = i + 2; 
        boolean commentaireTermine = false;
        while (i + 1 < code.length() && !(code.charAt(i) == '*' && code.charAt(i+1) == '/')) {
            i = i + 1; 
        }
        
        if (i + 1 < code.length() && code.charAt(i) == '*' && code.charAt(i+1) == '/') {
            i = i + 2; 
            commentaireTermine = true;
        }
        
        if (!commentaireTermine) {
            // Ajouter l'erreur à la liste d'erreurs
            erreurs.add("Erreur lexicale : Commentaire multi-lignes non terminé à la position " + i);
        }
    }
}

    // Lire un mot (lettres ou chiffres)
    public String lireMot(){
        String res = "";
        while(i < code.length() && (est_caractere(code.charAt(i)) || est_chiffre(code.charAt(i)))){
            res = res + code.charAt(i);
            i = i + 1;
        }
        return res;
    }

    // Lire un opérateur simple (=, +, -, *, /, %, !, >, <)
    public String lireOperateur(){
        String res = "";
        if(i < code.length()){
            char c = code.charAt(i);
            if(c == '=' || c == '+' || c == '-' || c == '*' || c == '/' || c == '%' ||
               c == '!' || c == '>' || c == '<' || c == '&' || c == '|'){
                res = res + c;
                i = i + 1;
            }
        }
        return res;
    }

    // Vérification manuelle des mots-clés
    public TOKEN.TYPETOKEN motCle(String mot){
      switch (mot) {
        case "if":
            return TOKEN.TYPETOKEN.IF;
        case "echo":
            return TOKEN.TYPETOKEN.ECHO;
        case "else":
            return TOKEN.TYPETOKEN.ELSE;
        case "elseif":
            return TOKEN.TYPETOKEN.ELSEIF;
        case "while":
            return TOKEN.TYPETOKEN.WHILE;
        case "do":
            return TOKEN.TYPETOKEN.DO;
        case "for":
            return TOKEN.TYPETOKEN.FOR;
        case "foreach":
            return TOKEN.TYPETOKEN.FOREACH;
        case "switch":
            return TOKEN.TYPETOKEN.SWITCH;
        case "case":
            return TOKEN.TYPETOKEN.CASE;
        case "break":
            return TOKEN.TYPETOKEN.BREAK;
        case "continue":
            return TOKEN.TYPETOKEN.CONTINUE;
        case "function":
            return TOKEN.TYPETOKEN.FUNCTION;
        case "return":
            return TOKEN.TYPETOKEN.RETURN;
        case "true":
            return TOKEN.TYPETOKEN.TRUE;
        case "false":
            return TOKEN.TYPETOKEN.FALSE;
        case "class":
            return TOKEN.TYPETOKEN.CLASS;
        case "const":
            return TOKEN.TYPETOKEN.CONST;
        case "mekbel": {
                    return TOKEN.TYPETOKEN.NOM;    
                    }
        case "amel": {
                        return TOKEN.TYPETOKEN.PRENOM;
                    }
        default:
            return TOKEN.TYPETOKEN.IDENTIFIER; // Par défaut, on considère que c'est un identifiant
    }
    }

    public List<TOKEN> Analyser(){
        List<TOKEN> tokens = new ArrayList<>();
        while(i < code.length()){
            mot = "";
            sauterBlanc();
            ignorerCommentaire();
            if(i >= code.length()) break;
            char c = code.charAt(i);

            // Balise PHP
            if(i + 4 < code.length() && c == '<' && code.charAt(i+1) == '?' && 
                    code.charAt(i+2) == 'p' && code.charAt(i+3) == 'h' && code.charAt(i+4) == 'p'){
                tokens.add(new TOKEN("<?php", TOKEN.TYPETOKEN.PHP_OPEN));
                i = i + 5;
            } else if(i + 1 < code.length() && c == '?' && code.charAt(i+1) == '>'){
                tokens.add(new TOKEN("?>", TOKEN.TYPETOKEN.PHP_CLOSE));
                i = i + 2;
                sauterBlanc();
            } 
            // Variable
            else if(c == '$'){
                mot = mot + c;
                i = i + 1;
                while(i < code.length() && (est_caractere(code.charAt(i)) || est_chiffre(code.charAt(i)))){
                    mot = mot + code.charAt(i);
                    i = i + 1;
                }
                tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.VARIABLE));
            }
            // Mot ou mot-clé
            else if(est_caractere(c)){
                mot = mot + lireMot();
                TOKEN.TYPETOKEN type = motCle(mot);
                tokens.add(new TOKEN(mot, type));
            }
            // Nombre
            else if(est_chiffre(c)){
                mot = "";
                while(i < code.length() && est_chiffre(code.charAt(i))){
                    mot = mot + code.charAt(i);
                    i = i + 1;
                }
                tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.NUMBER));
            }
            // Chaîne
            else if(c == '"' || c == '\''){
    char guillemet = c;
    mot = "" + guillemet;
    i++;
    while(i < code.length() && code.charAt(i) != guillemet){
        mot += code.charAt(i);
        i++;
    }
    if(i < code.length() && code.charAt(i) == guillemet){
        mot += guillemet;
        i++;
        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.CHAINE));
    } else {
        System.err.println("Erreur lexicale : chaîne non terminée à la position " + i);
    }
}
            
            
            // Symboles simples et opérateurs
            else {
                mot = mot + c;
                i = i + 1;
                switch(c){
                    case ';': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.SEMICOLON)); break;
                    case ',': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.COMMA)); break;
                    case '(': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.LPAREN)); break;
                    case ')': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.RPAREN)); break;
                    case '{': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.LBRACE)); break;
                    case '}': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.RBRACE)); break;
                    case '[': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.LBRACKET)); break;
                    case ']': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.RBRACKET)); break;
                    case '?': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.QUESTION)); break;
                    case ':': tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.COLON)); break;
                    case '+': 
                        if(i < code.length() && code.charAt(i) == '+'){
                            mot = mot + code.charAt(i); i = i + 1; 
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.INCR)); }
                        else if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1;
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.PLUSEQ)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.PLUS)); 
                        break;
                    case '-': 
                        if(i < code.length() && code.charAt(i) == '-'){
                            mot = mot + code.charAt(i); i = i + 1;
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.DECR)); }
                        else if(i < code.length() && code.charAt(i) == '='){ 
                            mot = mot + code.charAt(i); i = i + 1;
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.MINUSEQ)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.MINUS)); 
                        break;
                    case '*': 
                        if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1; 
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.MULTEQ)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.MULT)); 
                        break;
                    case '/': 
                        if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1;
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.DIVEQ)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.DIV)); 
                        break;
                    case '%': 
                        if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1; 
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.MODEQ)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.MOD)); 
                        break;
                    case '=': 
                        if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1; 
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.EQEQ)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.EQUALS)); 
                        break;
                    case '!': 
                        if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1;
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.NEQ)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.NOT));
                        break;
                    case '>': 
                        if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1; 
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.GTE)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.GT));
                        break;
                    case '<': 
                        if(i < code.length() && code.charAt(i) == '='){
                            mot = mot + code.charAt(i); i = i + 1;
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.LTE)); }
                        else tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.LT));
                        break;
                    case '&': 
                        if(i < code.length() && code.charAt(i) == '&'){ 
                            mot = mot + code.charAt(i); i = i + 1; 
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.AND)); }
                        break;
                    case '|': 
                        if(i < code.length() && code.charAt(i) == '|'){ mot = mot + code.charAt(i); i = i + 1;
                        tokens.add(new TOKEN(mot, TOKEN.TYPETOKEN.OR)); }
                        break;
                        
                         default:
                    // Erreur caractère inattendu (non reconnu)
                    erreurs.add("Erreur lexicale : caractère inattendu '" + c + "' à la position " + i);
                }
            }
        }
         if (!erreurs.isEmpty()) {
        for (String erreur : erreurs) {
            System.out.println(erreur);
        }
    }
        
        return tokens;
    }
}
