package co.com.nequi.api.franchise;

final class FranchiseApiExamples {

    static final String FRANCHISE_ID_EXAMPLE = "6745f1c2e4b0a1b2c3d4e5f6";

    static final String CREATE_REQUEST = """
            {
              "name": "Burger Town"
            }
            """;

    static final String CREATED = """
            {
              "id": "6745f1c2e4b0a1b2c3d4e5f6",
              "name": "Burger Town"
            }
            """;

    static final String INVALID_REQUEST = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "name", "message": "Franchise name is required" }
              ]
            }
            """;

    static final String ALREADY_EXISTS = """
            {
              "title": "Conflict",
              "status": 409,
              "detail": "A franchise with the same name already exists",
              "instance": "/api/v1/franchises",
              "code": "FRANCHISE_ALREADY_EXISTS",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String UNSUPPORTED_MEDIA_TYPE = """
            {
              "title": "Unsupported Media Type",
              "status": 415,
              "detail": "Content-Type must be application/json",
              "instance": "/api/v1/franchises",
              "code": "UNSUPPORTED_MEDIA_TYPE",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String RENAME_REQUEST = """
            {
              "name": "Burger Town Premium"
            }
            """;

    static final String RENAMED = """
            {
              "id": "6745f1c2e4b0a1b2c3d4e5f6",
              "name": "Burger Town Premium"
            }
            """;

    static final String INVALID_RENAME = """
            {
              "title": "Bad Request",
              "status": 400,
              "detail": "Request validation failed",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/name",
              "code": "INVALID_REQUEST",
              "timestamp": "2026-11-25T15:30:00Z",
              "errors": [
                { "field": "name", "message": "Franchise name is required" }
              ]
            }
            """;

    static final String FRANCHISE_NOT_FOUND = """
            {
              "title": "Not Found",
              "status": 404,
              "detail": "Franchise was not found",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/name",
              "code": "FRANCHISE_NOT_FOUND",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String NAME_TAKEN = """
            {
              "title": "Conflict",
              "status": 409,
              "detail": "A franchise with the same name already exists",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/name",
              "code": "FRANCHISE_ALREADY_EXISTS",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    static final String RENAME_UNSUPPORTED_MEDIA_TYPE = """
            {
              "title": "Unsupported Media Type",
              "status": 415,
              "detail": "Content-Type must be application/json",
              "instance": "/api/v1/franchises/6745f1c2e4b0a1b2c3d4e5f6/name",
              "code": "UNSUPPORTED_MEDIA_TYPE",
              "timestamp": "2026-11-25T15:30:00Z"
            }
            """;

    private FranchiseApiExamples() {
    }
}
