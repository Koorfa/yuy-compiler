package ast.expressions;

import lexer.TokenType;

/**
 * Represents an operation with a single operand.
 */
public class UnaryExpression extends Expression {

    private final TokenType operator;
    private final Expression operand;

    /**
     * Creates a unary expression.
     *
     * @param operator the unary operator
     * @param operand the operand expression
     */
    public UnaryExpression(TokenType operator, Expression operand) {
        this.operator = operator;
        this.operand = operand;
    }

    /**
     * Gets the unary operator.
     *
     * @return the operator token type
     */
    public TokenType getOperator() {
        return operator;
    }

    /**
     * Gets the operand.
     *
     * @return the operand expression
     */
    public Expression getOperand() {
        return operand;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        System.out.println(indent + "UnaryExpression: " + operator + annotations());
        operand.print(indent + "    ");
    }
}