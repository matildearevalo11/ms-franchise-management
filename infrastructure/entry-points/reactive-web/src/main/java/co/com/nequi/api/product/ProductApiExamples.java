package co.com.nequi.api.product;

final class ProductApiExamples {

    static final String FRANCHISE_ID_EXAMPLE = "6745f1c2e4b0a1b2c3d4e5f6";
    static final String STORE_ID_EXAMPLE = "6745f1c2e4b0a1b2c3d4e5f7";
    static final String PRODUCT_ID_EXAMPLE = "6745f1c2e4b0a1b2c3d4e5f8";

    static final String ADD_REQUEST = """
            {
              "name": "Double Burger",
              "stock": 50
            }
            """;

    static final String CREATED = """
            {
              "id": "6745f1c2e4b0a1b2c3d4e5f8",
              "name": "Double Burger",
              "stock": 50,
              "storeId": "6745f1c2e4b0a1b2c3d4e5f7"
            }
            """;

    static final String INVALID_REQUEST = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "name", "message": "Product name is required" },
                { "field": "stock", "message": "Product stock must be greater than or equal to 0" }
              ]
            }
            """;

    static final String STORE_NOT_FOUND = """
            {
              "title": "Not Found",
              "status": 404,
              "detail": "Store was not found in the franchise",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products",
              "code": "STORE_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String ALREADY_EXISTS = """
            {
              "title": "Conflict",
              "status": 409,
              "detail": "A product with the same name already exists in the store",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products",
              "code": "PRODUCT_ALREADY_EXISTS",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String UNSUPPORTED_MEDIA_TYPE = """
            {
              "title": "Unsupported Media Type",
              "status": 415,
              "detail": "Content-Type must be application/json",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products",
              "code": "UNSUPPORTED_MEDIA_TYPE",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String INVALID_PRODUCT_ID = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/123",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "productId", "message": "Product id must be a valid ObjectId" }
              ]
            }
            """;

    static final String PRODUCT_NOT_FOUND = """
            {
              "title": "Not Found",
              "status": 404,
              "detail": "Product was not found in the store",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8",
              "code": "PRODUCT_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String STOCK_REQUEST = """
            {
              "stock": 120
            }
            """;

    static final String STOCK_UPDATED = """
            {
              "id": "6745f1c2e4b0a1b2c3d4e5f8",
              "name": "Double Burger",
              "stock": 120,
              "storeId": "6745f1c2e4b0a1b2c3d4e5f7"
            }
            """;

    static final String INVALID_STOCK = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8/stock",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "stock", "message": "Product stock must be greater than or equal to 0" }
              ]
            }
            """;

    static final String STOCK_PRODUCT_NOT_FOUND = """
            {
              "title": "Not Found",
              "status": 404,
              "detail": "Product was not found in the store",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8/stock",
              "code": "PRODUCT_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String STOCK_UNSUPPORTED_MEDIA_TYPE = """
            {
              "title": "Unsupported Media Type",
              "status": 415,
              "detail": "Content-Type must be application/json",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8/stock",
              "code": "UNSUPPORTED_MEDIA_TYPE",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String RENAME_REQUEST = """
            {
              "name": "Double Cheeseburger"
            }
            """;

    static final String RENAMED = """
            {
              "id": "6745f1c2e4b0a1b2c3d4e5f8",
              "name": "Double Cheeseburger",
              "stock": 120,
              "storeId": "6745f1c2e4b0a1b2c3d4e5f7"
            }
            """;

    static final String INVALID_RENAME = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8/name",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "name", "message": "Product name is required" }
              ]
            }
            """;

    static final String RENAME_PRODUCT_NOT_FOUND = """
            {
              "title": "Not Found",
              "status": 404,
              "detail": "Product was not found in the store",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8/name",
              "code": "PRODUCT_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String NAME_TAKEN = """
            {
              "title": "Conflict",
              "status": 409,
              "detail": "A product with the same name already exists in the store",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8/name",
              "code": "PRODUCT_ALREADY_EXISTS",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String RENAME_UNSUPPORTED_MEDIA_TYPE = """
            {
              "title": "Unsupported Media Type",
              "status": 415,
              "detail": "Content-Type must be application/json",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/6745f1c2e4b0a1b2c3d4e5f7/products/6745f1c2e4b0a1b2c3d4e5f8/name",
              "code": "UNSUPPORTED_MEDIA_TYPE",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String TOP_STOCK_PRODUCTS = """
            [
              {
                "storeId": "6745f1c2e4b0a1b2c3d4e5f7",
                "storeName": "Downtown",
                "product": {
                  "id": "6745f1c2e4b0a1b2c3d4e5f8",
                  "name": "Double Burger",
                  "stock": 120
                }
              },
              {
                "storeId": "6745f1c2e4b0a1b2c3d4e5f9",
                "storeName": "Uptown",
                "product": {
                  "id": "6745f1c2e4b0a1b2c3d4e5fa",
                  "name": "Large Fries",
                  "stock": 80
                }
              }
            ]
            """;

    static final String INVALID_FRANCHISE_ID = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/not-an-object-id/stores/top-stock-products",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "franchiseId", "message": "Franchise id must be a valid ObjectId" }
              ]
            }
            """;

    static final String FRANCHISE_NOT_FOUND = """
            {
              "title": "Not Found",
              "status": 404,
              "detail": "Franchise was not found",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores/top-stock-products",
              "code": "FRANCHISE_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    private ProductApiExamples() {
    }
}
