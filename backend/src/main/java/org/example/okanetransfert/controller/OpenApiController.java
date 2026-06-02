package org.example.okanetransfert.controller;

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

        Paths paths = new Paths();

        // POST /api/countries - Create Country
        paths.addPathItem("/api/countries", new PathItem()
                .post(new Operation()
                        .summary("Create a new country")
                        .description("Creates a new country with the provided details")
                        .tags(List.of("Country"))
                        .requestBody(jsonBody("CountryRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("201", new ApiResponse()
                                        .description("Country created successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CountryResponseDTO")))))
                                .addApiResponse("400", new ApiResponse().description("Invalid input"))
                        )
                )
                .get(new Operation()
                        .summary("Get all countries")
                        .description("Retrieves a list of all countries")
                        .tags(List.of("Country"))
                        .responses(ok200("List of countries successfully retrieved"))
                )
        );

        // GET /api/countries/{id}
        paths.addPathItem("/api/countries/{id}", new PathItem()
                .get(new Operation()
                        .summary("Get country by ID")
                        .description("Retrieves a specific country by its ID")
                        .tags(List.of("Country"))
                        .parameters(List.of(pathParam("id", "Country ID")))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Country found")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CountryResponseDTO")))))
                                .addApiResponse("404", new ApiResponse().description("Country not found"))
                        )
                )
                .put(new Operation()
                        .summary("Update a country")
                        .description("Updates an existing country with the provided details")
                        .tags(List.of("Country"))
                        .parameters(List.of(pathParam("id", "Country ID")))
                        .requestBody(jsonBody("CountryRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Country updated successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CountryResponseDTO")))))
                                .addApiResponse("400", new ApiResponse().description("Invalid input"))
                                .addApiResponse("404", new ApiResponse().description("Country not found"))
                        )
                )
                .delete(new Operation()
                        .summary("Delete a country")
                        .description("Deletes a country by its ID")
                        .tags(List.of("Country"))
                        .parameters(List.of(pathParam("id", "Country ID")))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Country deleted successfully"))
                                .addApiResponse("404", new ApiResponse().description("Country not found"))
                        )
                )
        );

        // POST /api/countries/{countryId}/agencies/{agencyId}
        paths.addPathItem("/api/countries/{countryId}/agencies/{agencyId}", new PathItem()
                .post(new Operation()
                        .summary("Add agency to country")
                        .description("Associates an agency with a country")
                        .tags(List.of("Country"))
                        .parameters(List.of(
                                pathParam("countryId", "Country ID"),
                                pathParam("agencyId", "Agency ID")
                        ))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Agency added to country successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CountryResponseDTO")))))
                                .addApiResponse("404", new ApiResponse().description("Country or Agency not found"))
                        )
                )
                .delete(new Operation()
                        .summary("Remove agency from country")
                        .description("Removes the association between an agency and a country")
                        .tags(List.of("Country"))
                        .parameters(List.of(
                                pathParam("countryId", "Country ID"),
                                pathParam("agencyId", "Agency ID")
                        ))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Agency removed from country successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CountryResponseDTO")))))
                                .addApiResponse("404", new ApiResponse().description("Country or Agency not found"))
                        )
                )
        );

        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("Okane Transfer API")
                        .version("1.0")
                        .description("REST API for the Okane Transfer System"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080" + contextPath)
                                .description("Local server")
                ))
                .paths(paths);

        return Json.pretty(openAPI);
    }

    @GetMapping(value = "/v3/api-docs/swagger-config", produces = "application/json;charset=UTF-8")
    public String swaggerConfig(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        return "{"
                + "\"url\": \"" + contextPath + "/v3/api-docs\","
                + "\"dom_id\": \"#swagger-ui\","
                + "\"layout\": \"StandaloneLayout\""
                + "}";
    }

    // ── helpers ────────────────────────────────

    private ApiResponses ok200(String description) {
        return new ApiResponses().addApiResponse("200", new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json",
                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/CountryResponseDTO")))));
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