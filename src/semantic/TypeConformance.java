package semantic;

import ast.declarations.VariableDeclaration;
import ast.expressions.Expression;
import ast.expressions.IntegerLiteral;
import ast.expressions.UnaryExpression;
import ast.types.*;
import java.util.HashSet;
import java.util.Set;
import lexer.TokenType;

/**
 * Checks semantic type compatibility and determines the conversion needed
 * between types.
 */
public class TypeConformance {

    /** Prevents construction of this utility class. */
    private TypeConformance() {
    }

    /**
     * Checks whether a source type conforms to a target type.
     *
     * @param targetType the required target type
     * @param sourceType the actual source type
     * @return the conversion required to use the source type as the target type
     * @throws SemanticException if either type is null or the types are incompatible
     */
    public static Conversion checkConformance(Type targetType, Type sourceType) {
        return checkConformance(targetType, sourceType, null);
    }

    /**
     * Checks whether a source type conforms to a target type, resolving type
     * aliases through the supplied symbol table.
     *
     * @param targetType the required target type
     * @param sourceType the actual source type
     * @param symbolTable the symbol table used to resolve type aliases
     * @return the conversion required to use the source type as the target type
     * @throws SemanticException if a type is invalid or unresolved, or the types
     *                          are incompatible
     */
    public static Conversion checkConformance(
            Type targetType,
            Type sourceType,
            SymbolTable symbolTable
    ) {
        if (targetType == null || sourceType == null) {
            throw new SemanticException("Cannot check conformance for null types");
        }

        if (symbolTable != null) {
            targetType = resolveType(targetType, symbolTable);
            sourceType = resolveType(sourceType, symbolTable);
        } else if (targetType instanceof IdentifierType targetId
                && sourceType instanceof IdentifierType sourceId
                && targetId.name.equals(sourceId.name)) {
            return Conversion.NONE;
        }

        if (targetType instanceof PrimitiveType targetPrim && 
            sourceType instanceof PrimitiveType sourcePrim) {
            return checkPrimitiveConformance(targetPrim, sourcePrim);
        }

        if (targetType instanceof ArrayType targetArr && sourceType instanceof ArrayType sourceArr) {
            if (targetArr.size == null && sourceArr.size == null) {
                return checkConformance(targetArr.elementType, sourceArr.elementType, symbolTable);
            }
            if (targetArr.size != null && sourceArr.size != null && evaluateSize(targetArr, symbolTable) == evaluateSize(sourceArr, symbolTable)) {
                return checkConformance(targetArr.elementType, sourceArr.elementType, symbolTable);
            }
            throw new SemanticException("Array size mismatch: " + getTypeName(targetType) + " and " + getTypeName(sourceType));
        }

        if (targetType instanceof RecordType targetRec && sourceType instanceof RecordType sourceRec) {
             if (targetRec.members.size() != sourceRec.members.size()) {
                throw new SemanticException("Record member count mismatch: " + getTypeName(targetType) + " and " + getTypeName(sourceType));
            }
            for (int i = 0; i < targetRec.members.size(); i++) {
                VariableDeclaration t = targetRec.members.get(i);
                VariableDeclaration s = sourceRec.members.get(i);
                if (!t.name.equals(s.name)) {
                    throw new SemanticException("Record field name mismatch: '" + t.name + "' and '" + s.name + "'");
                }
                checkConformance(t.type, s.type, symbolTable);
            }
            return Conversion.NONE;
        }

        if (targetType == sourceType) {
            return Conversion.NONE;
        }

        throw new SemanticException(
            "Incompatible types: " + getTypeName(targetType) + 
            " and " + getTypeName(sourceType)
        );
    }


    /**
     * Checks conformance for an expression and records the required conversion
     * on that expression.
     *
     * @param expression the expression whose conversion should be annotated
     * @param targetType the required target type
     * @param sourceType the expression's actual type
     * @param symbolTable the symbol table used to resolve type aliases
     * @return the conversion required for the expression
     * @throws SemanticException if the expression is null or the conversion is
     *                          incompatible or invalid
     */
    public static Conversion checkExpressionConformance(
            Expression expression,
            Type targetType,
            Type sourceType,
            SymbolTable symbolTable) {

        if (expression == null) {
            throw new SemanticException(
                    "Cannot check conformance for a null expression"
            );
        }

        Conversion conversion = checkConformance(
                targetType, sourceType, symbolTable
        );

        if (conversion == Conversion.INT_TO_BOOL) {
            Integer literalValue = getSignedIntegerLiteralValue(expression);

            if (literalValue != null
                    && literalValue != 0
                    && literalValue != 1) {
                throw new SemanticException(
                        "Integer literal must be 0 or 1 to be converted to boolean, got "
                                + literalValue
                );
            }
        }

        expression.conversion = conversion;
        return conversion;
    }

    private static Integer getSignedIntegerLiteralValue(Expression expression) {
        if (expression instanceof IntegerLiteral literal) {
            return literal.getValue();
        }
        if (expression instanceof UnaryExpression unary
                && (unary.getOperator() == TokenType.PLUS || unary.getOperator() == TokenType.MINUS)) {
            Integer operandValue = getSignedIntegerLiteralValue(unary.getOperand());
            if (operandValue == null) {
                return null;
            }
            return unary.getOperator() == TokenType.MINUS ? -operandValue : operandValue;
        }
        return null;
    }

    /**
     * Resolves a type and all of its aliases using a symbol table.
     *
     * @param type the type to resolve
     * @param symbolTable the symbol table containing type declarations
     * @return the fully resolved type
     * @throws SemanticException if the type or symbol table is null, the type is
     *                          unknown, or aliases contain a cycle
     */
    public static Type resolveType(Type type, SymbolTable symbolTable) {
        if (type == null) {
            throw new SemanticException("Cannot resolve a null type");
        }
        if (symbolTable == null) {
            throw new SemanticException("Cannot resolve type aliases without a symbol table");
        }
        return resolveType(type, symbolTable, new HashSet<>());
    }

    private static Type resolveType(
            Type type,
            SymbolTable symbolTable,
            Set<String> visitedAliases) {
        if (!(type instanceof IdentifierType identifierType)) {
            return type;
        }

        if (!visitedAliases.add(identifierType.name)) {
            throw new SemanticException("Cyclic type alias: " + identifierType.name);
        }

        Symbol symbol = symbolTable.lookup(identifierType.name);
        if (symbol == null || symbol.getCategory() != SymbolCategory.TYPE) {
            throw new SemanticException("Unknown type: " + identifierType.name);
        }
        return resolveType(symbol.getType(), symbolTable, visitedAliases);
    }

    private static Conversion checkPrimitiveConformance(
            PrimitiveType target,
            PrimitiveType source) {

        String t = target.typeName.toLowerCase();
        String s = source.typeName.toLowerCase();

        if (t.equals(s)) {
            return Conversion.NONE;
        }

        return switch (t) {
            case "integer" -> {
                if (s.equals("real"))
                    yield Conversion.REAL_TO_INT;
                if (s.equals("boolean"))
                    yield Conversion.BOOL_TO_INT;
                throw new SemanticException("Cannot convert " + s + " to " + t);
            }
            case "real" -> {
                if (s.equals("integer"))
                    yield Conversion.INT_TO_REAL;
                if (s.equals("boolean"))
                    yield Conversion.BOOL_TO_REAL;
                throw new SemanticException("Cannot convert " + s + " to " + t);
            }
            case "boolean" -> {
                if (s.equals("integer"))
                    yield Conversion.INT_TO_BOOL;
                if (s.equals("real"))
                    throw new SemanticException("Illegal assignment: cannot convert real to boolean");
                throw new SemanticException("Cannot convert " + s + " to " + t);
            }
            default -> throw new SemanticException("Cannot convert " + s + " to " + t);
        };
    }

    /**
     * Checks whether a type can be used as a boolean.
     *
     * @param type the type to check
     * @return {@code true} if the type is boolean or integer
     */
    public static boolean conformsToBoolean(Type type) {
        if (type instanceof PrimitiveType primitiveType) {
            String name = primitiveType.typeName.toLowerCase();
            return name.equals("boolean") || name.equals("integer");
        }
        return false;
    }

    /**
     * Checks whether a type can be used as a boolean after resolving aliases.
     *
     * @param type the type to check
     * @param symbolTable the symbol table used to resolve type aliases
     * @return {@code true} if the resolved type is boolean or integer
     * @throws SemanticException if the type cannot be resolved
     */
    public static boolean conformsToBoolean(Type type, SymbolTable symbolTable) {
        return conformsToBoolean(resolveType(type, symbolTable));
    }

    /**
     * Checks whether a type can be used as an integer-compatible value.
     *
     * @param type the type to check
     * @return {@code true} if the type is integer, real, or boolean
     */
    public static boolean conformsToInteger(Type type) {
        if (type instanceof PrimitiveType primitiveType) {
            String name = primitiveType.typeName.toLowerCase();
            return name.equals("integer") || name.equals("real") || name.equals("boolean");
        }
        return false;
    }

    /**
     * Checks whether a type can be used as an integer-compatible value after
     * resolving aliases.
     *
     * @param type the type to check
     * @param symbolTable the symbol table used to resolve type aliases
     * @return {@code true} if the resolved type is integer, real, or boolean
     * @throws SemanticException if the type cannot be resolved
     */
    public static boolean conformsToInteger(Type type, SymbolTable symbolTable) {
        return conformsToInteger(resolveType(type, symbolTable));
    }

    private static String getTypeName(Type type) {
        if (type == null) {
            return "null";
        }

        if (type instanceof PrimitiveType p)
            return p.typeName;
        if (type instanceof IdentifierType id)
            return id.name;
        if (type instanceof ArrayType)
            return "array";
        if (type instanceof RecordType)
            return "record";

        return type.getClass().getSimpleName();
    }

    private static int evaluateSize(ArrayType arrayType, SymbolTable symbolTable) {
        if (arrayType.size instanceof IntegerLiteral lit) {
            return lit.getValue();
        }
        throw new SemanticException("Array size must be an integer literal in this context");
    }
}