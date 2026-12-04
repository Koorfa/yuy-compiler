package optimizer;

import ast.expressions.BinaryExpression;
import ast.expressions.Expression;
import ast.expressions.IntegerLiteral;
import lexer.TokenType;

import ast.expressions.BooleanLiteral;
import ast.expressions.RealLiteral;
import ast.expressions.UnaryExpression;
import ast.statements.Statement;
import ast.statements.Assignment;
import ast.statements.ForLoop;
import ast.statements.IfStatement;
import ast.statements.PrintStatement;
import ast.statements.ReturnStatement;
import ast.statements.WhileLoop;
import ast.ASTNode;
import ast.Body;
import ast.Program;
import ast.declarations.Declaration;
import ast.declarations.VariableDeclaration;
import ast.declarations.RoutineDeclaration;

/**
 * Simplifies supported constant unary and binary expressions in the AST.
 */

public class ConstantExpressionOptimizer {

    /**
     * Optimizes global initializers and routine bodies in place.
     *
     * @param program the program to optimize
     */
    public void optimize(Program program) {
        for (Declaration declaration : program.declarations) {

            if (declaration instanceof VariableDeclaration variable
                    && variable.initializer != null) {

                variable.initializer = optimizeExpression(variable.initializer);
            } else if (declaration instanceof RoutineDeclaration routine) {
                if (routine.body != null) {
                    optimizeBody(routine.body);
                }
            }
        }
    }

    /**
     * Optimizes local initializers and supported statements in a body.
     *
     * @param body the body to optimize, or {@code null} when absent
     */
    public void optimizeBody(Body body) {
        if (body == null || body.nodes == null)
            return;

        for (int i = 0; i < body.nodes.size(); i++) {
            ASTNode node = body.nodes.get(i);
            if (node instanceof VariableDeclaration var && var.initializer != null) {
                var.initializer = optimizeExpression(var.initializer);
            } else if (node instanceof Statement stmt) {
                optimizeStatement(stmt);
            }
        }
    }

    /**
     * Simplifies supported statement expressions and recursively visits nested
     * bodies.
     *
     * @param stmt the statement to optimize
     */
    private void optimizeStatement(Statement stmt) {
        switch (stmt) {
            case Assignment assign -> assign.value = optimizeExpression(assign.value);
            case IfStatement ifStmt -> {
                ifStmt.condition = optimizeExpression(ifStmt.condition);
                optimizeBody(ifStmt.thenBody);
                if (ifStmt.elseBody != null) {
                    optimizeBody(ifStmt.elseBody);
                }
            }
            case WhileLoop whileLoop -> {
                whileLoop.condition = optimizeExpression(whileLoop.condition);
                optimizeBody(whileLoop.body);
            }
            case ForLoop forLoop -> {
                forLoop.start = optimizeExpression(forLoop.start);
                if (forLoop.end != null) {
                    forLoop.end = optimizeExpression(forLoop.end);
                }
                optimizeBody(forLoop.body);
            }
            case PrintStatement printStmt -> {
                for (int i = 0; i < printStmt.expressions.size(); i++) {
                    printStmt.expressions.set(i, optimizeExpression(printStmt.expressions.get(i)));
                }
            }
            case ReturnStatement returnStmt -> {
                returnStmt.value = optimizeExpression(returnStmt.value);
            }
            default -> {
            }
        }
    }

    /**
     * Recursively folds supported literal operations, leaving unsupported
     * operations unevaluated.
     *
     * @param expression the expression to simplify
     * @return the simplified expression
     */
    public Expression optimizeExpression(Expression expression) {

        if (expression == null) {
            return null;
        }

        if (expression instanceof UnaryExpression unary) {

            Expression operand = optimizeExpression(unary.getOperand());

            if (operand instanceof IntegerLiteral intLiteral) {
                if (unary.getOperator() == TokenType.MINUS) {
                    return copyAnnotations(
                            unary,
                            new IntegerLiteral(-intLiteral.getValue()));
                }

                if (unary.getOperator() == TokenType.PLUS) {
                    return copyAnnotations(
                            unary,
                            new IntegerLiteral(intLiteral.getValue()));
                }
            }

            if (operand instanceof RealLiteral realLiteral) {
                if (unary.getOperator() == TokenType.MINUS) {
                    return copyAnnotations(
                            unary,
                            new RealLiteral(-realLiteral.getValue()));
                }

                if (unary.getOperator() == TokenType.PLUS) {
                    return copyAnnotations(
                            unary,
                            new RealLiteral(realLiteral.getValue()));
                }
            }

            if (operand instanceof BooleanLiteral bool
                    && unary.getOperator() == TokenType.NOT) {

                return copyAnnotations(
                        unary,
                        new BooleanLiteral(!bool.getValue()));
            }

            return copyAnnotations(
                    unary,
                    new UnaryExpression(
                            unary.getOperator(),
                            operand));
        }

        if (expression instanceof BinaryExpression binary) {

            Expression left = optimizeExpression(binary.getLeft());
            Expression right = optimizeExpression(binary.getRight());

            if (left instanceof IntegerLiteral leftInt
                    && right instanceof IntegerLiteral rightInt) {

                int a = leftInt.getValue();
                int b = rightInt.getValue();

                if (binary.getOperator() == TokenType.PLUS) {
                    return copyAnnotations(binary, new IntegerLiteral(a + b));
                }

                if (binary.getOperator() == TokenType.MINUS) {
                    return copyAnnotations(binary, new IntegerLiteral(a - b));
                }

                if (binary.getOperator() == TokenType.DIVIDE && b != 0) {
                    return copyAnnotations(binary, new IntegerLiteral(a / b));
                }

                if (binary.getOperator() == TokenType.MODULO && b != 0) {
                    return copyAnnotations(binary, new IntegerLiteral(a % b));
                }

                if (binary.getOperator() == TokenType.MULTIPLY) {
                    return copyAnnotations(binary, new IntegerLiteral(a * b));
                }

                if (binary.getOperator() == TokenType.LESS) {
                    return copyAnnotations(binary, new BooleanLiteral(a < b));
                }

                if (binary.getOperator() == TokenType.LESS_EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a <= b));
                }

                if (binary.getOperator() == TokenType.EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a == b));
                }

                if (binary.getOperator() == TokenType.GREATER) {
                    return copyAnnotations(binary, new BooleanLiteral(a > b));
                }

                if (binary.getOperator() == TokenType.GREATER_EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a >= b));
                }

                if (binary.getOperator() == TokenType.NOT_EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a != b));
                }
            }

            if (left instanceof RealLiteral leftReal
                    && right instanceof RealLiteral rightReal) {

                double a = leftReal.getValue();
                double b = rightReal.getValue();

                if (binary.getOperator() == TokenType.PLUS) {
                    return copyAnnotations(binary, new RealLiteral(a + b));
                }

                if (binary.getOperator() == TokenType.MINUS) {
                    return copyAnnotations(binary, new RealLiteral(a - b));
                }

                if (binary.getOperator() == TokenType.MULTIPLY) {
                    return copyAnnotations(binary, new RealLiteral(a * b));
                }

                if (binary.getOperator() == TokenType.DIVIDE && b != 0.0) {
                    return copyAnnotations(binary, new RealLiteral(a / b));
                }

                if (binary.getOperator() == TokenType.LESS) {
                    return copyAnnotations(binary, new BooleanLiteral(a < b));
                }

                if (binary.getOperator() == TokenType.LESS_EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a <= b));
                }

                if (binary.getOperator() == TokenType.GREATER) {
                    return copyAnnotations(binary, new BooleanLiteral(a > b));
                }

                if (binary.getOperator() == TokenType.GREATER_EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a >= b));
                }

                if (binary.getOperator() == TokenType.EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a == b));
                }

                if (binary.getOperator() == TokenType.NOT_EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a != b));
                }
            }

            if (left instanceof BooleanLiteral leftBool
                    && right instanceof BooleanLiteral rightBool) {

                boolean a = leftBool.getValue();
                boolean b = rightBool.getValue();

                if (binary.getOperator() == TokenType.AND) {
                    return copyAnnotations(binary, new BooleanLiteral(a && b));
                }

                if (binary.getOperator() == TokenType.OR) {
                    return copyAnnotations(binary, new BooleanLiteral(a || b));
                }

                if (binary.getOperator() == TokenType.XOR) {
                    return copyAnnotations(binary, new BooleanLiteral(a ^ b));
                }

                if (binary.getOperator() == TokenType.EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a == b));
                }

                if (binary.getOperator() == TokenType.NOT_EQUAL) {
                    return copyAnnotations(binary, new BooleanLiteral(a != b));
                }
            }

            return copyAnnotations(
                    binary,
                    new BinaryExpression(
                            left,
                            binary.getOperator(),
                            right));
        }

        return expression;
    }

    private <T extends Expression> T copyAnnotations(
            Expression source,
            T target) {
        target.resolvedType = source.resolvedType;
        target.conversion = source.conversion;
        return target;
    }
}
