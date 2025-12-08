package lexical;

public class TOKEN {
   
    public String lexeme;
    public TYPETOKEN token;

    public TOKEN(String lexeme, TYPETOKEN token) {
        this.lexeme = lexeme;
        this.token = token;
    }
    public String getlexeme(){
        return lexeme;
    }
    public TYPETOKEN getTYPE_TOKEN(){
        return token;
    }    
   
   

  public enum TYPETOKEN{
      
    
    IF,         // if
    ELSE,       // else
    ELSEIF,     // elseif
    WHILE,      // while
    FOR,        // for
    FOREACH,    // foreach
    SWITCH,     // switch
    CASE,       // case
    DO,         // do
    BREAK,      // break
    CONTINUE,   // continue
    FUNCTION,   // function
    RETURN,     // return
    TRUE,       // true
    FALSE,      // false
    
    
    NOM,        
    PRENOM,     
    
    
    IDENTIFIER, 
    VARIABLE, 
    NUMBER,    
    CHAINE,     
    
    
    PLUS,       // +
    MINUS,      // -
    MULT,       // *
    DIV,        // /
    MOD,        // %
    
    
    DIVEQ,      // /=
    MODEQ,      // %=
    MULTEQ,     // *=
    MINUSEQ,    // -=
    PLUSEQ,     // +=
    INCR,       // ++
    DECR,       // --
    
    
    EQUALS,     // =
    EQEQ,       // ==
    NEQ,        // !=
    GT,         // >
    GTE,        // >=
    LT,         // <
    LTE,        // <=
    
    
    AND,        // &&
    OR,         // ||
    NOT,        // !
    
    
    LPAREN,     // (
    RPAREN,     // )
    LBRACE,     // {
    RBRACE,     // }
    LBRACKET,   // [
    RBRACKET,   // ]
    COMMA,      // ,
    SEMICOLON,  // ;
    COLON,      // :
    QUESTION,   // ?
    
    ECHO,       // echo
    
   
    PHP_OPEN,   // <?php
    PHP_CLOSE,  // ?>
    
    
    EOF,        
    
    
    CLASS,      // class
    CONST      // const
   
  }  
}