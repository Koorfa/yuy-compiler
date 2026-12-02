package parser;

import ast.expressions.BinaryExpression;
import ast.expressions.Expression;
import ast.expressions.IntegerLiteral;
import java.util.List;
import lexer.*;

/**
 * Provides a standalone demonstration of parser lookahead and expression AST printing.
 */
public class ParserTest {

    /**
     * Prints lookahead tokens and a manually constructed expression tree.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        String source = "var x : integer is 5";

        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.tokenize();

        Parser parser = new Parser(tokens);

        System.out.println("Current: " + parser.peek());
        System.out.println("Next: " + parser.peekNext());

        Expression expression =
                new BinaryExpression(
                        new IntegerLiteral(5),
                        TokenType.PLUS,
                        new BinaryExpression(
                                new IntegerLiteral(3),
                                TokenType.MULTIPLY,
                                new IntegerLiteral(2)
                        )
                );

        System.out.println("AST:");
        expression.print("");

    }


}