grammar OMH;

program
    : statement* EOF
    ;

statement
    : varDecl
    | assignStmt
    | printStmt
    | printMoj3sStmt
    | functionDecl
    | returnStmt
    | exprStmt
    ;

varDecl
    : kind=VAR ID COLON type ASSIGN expression
    | kind=VAL ID COLON type ASSIGN expression
    | kind=VAR ID COLON type
    | kind=VAL ID COLON type
    ;

assignStmt
    : assignment
    ;

assignment
    : ID ASSIGN expression
    ;

printStmt
    : PRINTLN LPAREN expression? RPAREN
    ;

printMoj3sStmt
    : PRINT_MOJ3S LPAREN expression? RPAREN
    ;

functionDecl
    : FUN ID LPAREN parameterList? RPAREN (COLON type)? LBRACE statement* RBRACE
    ;

parameterList
    : parameter (COMMA parameter)*
    ;

parameter
    : ID COLON type
    ;

returnStmt
    : RETURN expression?
    ;

exprStmt
    : expression
    ;

type
    : TYPE_INT
    | TYPE_DOUBLE
    | TYPE_STRING
    | TYPE_BOOL
    | ID
    ;

expression
    : left=expression op=(MUL | DIV) right=expression           # MulDivExpr
    | left=expression op=(ADD | SUB) right=expression           # AddSubExpr
    | ID LPAREN argumentList? RPAREN                            # FunctionCallExpr
    | INT                                                       # IntExpr
    | DOUBLE                                                    # DoubleExpr
    | STRING                                                    # StringExpr
    | BOOL                                                      # BoolExpr
    | ID                                                        # IdExpr
    | LPAREN expression RPAREN                                  # ParenExpr
    ;

argumentList
    : expression (COMMA expression)*
    ;

// Lexer Rules

FUN      : 'fun';
RETURN   : 'return';
LBRACE   : '{';
RBRACE   : '}';
COMMA    : ',';

VAR      : 'var';
VAL      : 'val';
PRINTLN  : 'println';
PRINT_MOJ3S : 'printMoj3s';

TYPE_INT    : 'int';
TYPE_DOUBLE : 'double';
TYPE_STRING : 'string';
TYPE_BOOL   : 'bool';

ASSIGN   : '=';
COLON    : ':';
LPAREN   : '(';
RPAREN   : ')';
ADD      : '+';
SUB      : '-';
MUL      : '*';
DIV      : '/';

BOOL     : 'true' | 'false';
ID       : [a-zA-Z_][a-zA-Z0-9_]*;
INT      : [0-9]+;
DOUBLE   : [0-9]+ '.' [0-9]+;
STRING   : '"' (~["\r\n])* '"';

COMMENT  : '//' ~[\r\n]* -> skip;
WS       : [ \t\r\n]+ -> skip;
