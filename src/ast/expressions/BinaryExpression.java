package ast.expressions;

import lexer.TokenType;

/**
 * Represents an operation with two operands.
 */
public class BinaryExpression extends Expression {

    private final Expression left;
    private final TokenType operator;
    private final Expression right;

    /**
     * Creates a binary expression.
     *
     * @param left the left operand
     * @param operator the binary operator
     * @param right the right operand
     */
    public BinaryExpression(Expression left, TokenType operator, Expression right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    /**
     * Gets the left operand.
     *
     * @return the left expression
     */
    public Expression getLeft() {
        return left;
    }

    /**
     * Gets the binary operator.
     *
     * @return the operator token type
     */
    public TokenType getOperator() {
        return operator;
    }

    /**
     * Gets the right operand.
     *
     * @return the right expression
     */
    public Expression getRight() {
        return right;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        System.out.println(indent + "BinaryExpression: " + operator + annotations());
        left.print(indent + "    ");
        right.print(indent + "    ");
    }
}