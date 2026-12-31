package petstore.data;

/** The product risks from docs/TEST-STRATEGY.md. Every test names the one it guards, as a TestNG group. */
public final class Risk {

    public static final String STOCK = "R1-stock";
    public static final String SALE = "R2-sale";
    public static final String ORDER = "R3-order";
    public static final String USER = "R4-user";
    public static final String ACCESS = "R5-access";
    public static final String CONTRACT = "R6-contract";
    public static final String ERRORS = "R7-errors";

    private Risk() {}
}
