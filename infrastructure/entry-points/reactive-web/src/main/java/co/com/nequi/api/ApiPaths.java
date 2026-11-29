package co.com.nequi.api;

public final class ApiPaths {

    public static final String FRANCHISE_ID = "franchiseId";
    public static final String STORE_ID = "storeId";
    public static final String PRODUCT_ID = "productId";

    public static final String FRANCHISES = "/api/v1/franchises";
    public static final String FRANCHISE_NAME = FRANCHISES + "/{" + FRANCHISE_ID + "}/name";
    public static final String STORES = FRANCHISES + "/{" + FRANCHISE_ID + "}/stores";
    public static final String TOP_STOCK_PRODUCTS = STORES + "/top-stock-products";
    public static final String STORE = STORES + "/{" + STORE_ID + "}";
    public static final String STORE_NAME = STORE + "/name";
    public static final String PRODUCTS = STORE + "/products";
    public static final String PRODUCT = PRODUCTS + "/{" + PRODUCT_ID + "}";
    public static final String PRODUCT_STOCK = PRODUCT + "/stock";
    public static final String PRODUCT_NAME = PRODUCT + "/name";

    private ApiPaths() {
    }
}
