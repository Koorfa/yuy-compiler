package ast.expressions;

/**
 * Represents an indexed access to an array element.
 */
public class ArrayAccess extends ModifiablePrimary {

    private final ModifiablePrimary array;
    private final Expression index;

    /**
     * Gets the array being accessed.
     *
     * @return the array expression
     */
    public ModifiablePrimary getArray() {return array;}
    /**
     * Gets the array index.
     *
     * @return the index expression
     */
    public Expression getIndex() {return index;}

    /**
     * Creates an array access expression.
     *
     * @param array the array expression
     * @param index the index expression
     */
    public ArrayAccess(ModifiablePrimary array, Expression index) {
        this.array = array;
        this.index = index;
    }

    /**
     * Prints this expression and its AST children, if any.
     *
     * @param indent indentation to prepend to each printed line
     */
    @Override
    public void print(String indent) {
        System.out.println(indent + "ArrayAccess" + annotations());
        array.print(indent + "    ");
        index.print(indent + "    ");
    }
}