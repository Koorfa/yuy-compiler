package lexer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Provides a standalone command-line driver for testing the lexer.
 */
public class Main {
    /**
     * Reads a source file and prints its tokens.
     *
     * @param args command-line arguments containing the source file path
     */
    public static void main(String[] args) {
        try {
            Path path = Paths.get(args[0]);
            String content = Files.readString(path);
            System.out.println(path);
            runTest(content);
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Please provide a file path as an argument.");
        }
    }

    /**
     * Tokenizes the supplied source and prints tokens or a lexer error.
     *
     * @param source the source text to tokenize
     */
    private static void runTest(String source) {
        try {
            Lexer lexer = new Lexer(source);
            List<Token> tokens = lexer.tokenize();

            for (Token token : tokens) {
                System.out.println(token);
            }
        } catch (LexerException e) {
            System.out.println(e.getMessage());
        }

        System.out.println();
    }
}