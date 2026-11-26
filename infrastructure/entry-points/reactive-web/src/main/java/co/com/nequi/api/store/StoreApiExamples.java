package co.com.nequi.api.store;

final class StoreApiExamples {

    static final String ADD_REQUEST = """
            {
              "name": "Downtown"
            }
            """;

    static final String CREATED = """
            {
              "id": "6745f1c2e4b0a1b2c3d4e5f7",
              "name": "Downtown",
              "franchiseId": "6745f1c2e4b0a1b2c3d4e5f6"
            }
            """;

    static final String INVALID_REQUEST = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/not-an-object-id/stores",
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
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores",
              "code": "FRANCHISE_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String ALREADY_EXISTS = """
            {
              "title": "Conflict",
              "status": 409,
              "detail": "A store with the same name already exists in the franchise",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores",
              "code": "STORE_ALREADY_EXISTS",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String UNSUPPORTED_MEDIA_TYPE = """
            {
              "title": "Unsupported Media Type",
              "status": 415,
              "detail": "Content-Type must be application/json",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/stores",
              "code": "UNSUPPORTED_MEDIA_TYPE",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    private StoreApiExamples() {
    }
}
