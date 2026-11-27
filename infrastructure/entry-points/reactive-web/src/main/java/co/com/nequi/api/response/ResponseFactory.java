package co.com.nequi.api.response;

import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

public final class ResponseFactory {

    private ResponseFactory() {
    }

    public static Mono<ServerResponse> created(ServerRequest request, String id, Object body) {
        return ServerResponse.created(request.uriBuilder().path("/{id}").build(id))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }

    public static Mono<ServerResponse> ok(Object body) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }
}
