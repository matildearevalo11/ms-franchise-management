package co.com.nequi.api.store;

final class StoreApiExamples {

    static final String ADD_REQUEST = """
            {
              "name": "Downtown"
            }
            """;

    static final String CREATED = """
            {
              "id": "c4d5e6f7-1a2b-4c3d-8e9f-0a1b2c3d4e5f",
              "name": "Downtown",
              "franchiseId": "7b2e1c3a-9d4f-4b8e-a1c2-5f6e7d8c9b0a"
            }
            """;

    static final String INVALID_REQUEST = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/not-a-uuid/stores",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "franchiseId", "message": "must be a valid UUID" }
              ]
            }
            """;

    static final String FRANCHISE_NOT_FOUND = """
            {
              "title": "Not Found",
              "status": 404,
              "detail": "Franchise was not found",
              "instance": "/api/v1/franchises/7b2e1c3a-9d4f-4b8e-a1c2-5f6e7d8c9b0a/stores",
              "code": "FRANCHISE_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String ALREADY_EXISTS = """
            {
              "title": "Conflict",
              "status": 409,
              "detail": "A store with the same name already exists in the franchise",
              "instance": "/api/v1/franchises/7b2e1c3a-9d4f-4b8e-a1c2-5f6e7d8c9b0a/stores",
              "code": "STORE_ALREADY_EXISTS",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String UNSUPPORTED_MEDIA_TYPE = """
            {
              "title": "Unsupported Media Type",
              "status": 415,
              "detail": "Content-Type must be application/json",
              "instance": "/api/v1/franchises/7b2e1c3a-9d4f-4b8e-a1c2-5f6e7d8c9b0a/stores",
              "code": "UNSUPPORTED_MEDIA_TYPE",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    private StoreApiExamples() {
    }
}
