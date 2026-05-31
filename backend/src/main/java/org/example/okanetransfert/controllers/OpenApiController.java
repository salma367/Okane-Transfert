package org.example.okanetransfert.controllers;

import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OpenApiController {

    @GetMapping(value = "/v3/api-docs", produces = "application/json;charset=UTF-8")
    public String apiDocs(HttpServletRequest request) {
        String contextPath = request.getContextPath(); // Ex: "/backend_war"

        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("School Management API")
                        .version("1.0")
                        .description("REST API for the School Management System"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080" + contextPath)
                                .description("Local server")
                ))
                .paths(new Paths()); // Crée un objet Paths vide mais valide

        return Json.pretty(openAPI);
    }

    @GetMapping(value = "/v3/api-docs/swagger-config", produces = "application/json;charset=UTF-8")
    public String swaggerConfig(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        // Configuration JSON minimale requise par Swagger UI pour pointer vers votre JSON d'API
        return "{"
                + "\"url\": \"" + contextPath + "/v3/api-docs\","
                + "\"dom_id\": \"#swagger-ui\","
                + "\"layout\": \"StandaloneLayout\""
                + "}";
    }

    // ── helpers (utiles pour quand vous ajouterez vos endpoints manuellement) ────────────────────────────────

    private ApiResponses ok200(String description) {
        return new ApiResponses().addApiResponse("200", new ApiResponse().description(description));
    }

    private ApiResponse noContent() {
        return new ApiResponse().description("No content");
    }

    private RequestBody jsonBody(String schemaName) {
        return new RequestBody().content(new Content().addMediaType("application/json",
                new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + schemaName))));
    }

    private Parameter pathParam(String name, String description) {
        return new Parameter().name(name).in("path").required(true)
                .description(description).schema(new Schema<>().type("integer").format("int64"));
    }

    private Parameter queryParam(String name, String description) {
        return new Parameter().name(name).in("query").required(true)
                .description(description).schema(new Schema<>().type("number").format("double"));
    }
}