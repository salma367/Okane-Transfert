package org.example.okanetransfert.controller;

import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OpenApiController {

    @GetMapping(value = "/v3/api-docs", produces = "application/json;charset=UTF-8")
    public String apiDocs(HttpServletRequest request) {
        String contextPath = request.getContextPath();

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
                .paths(buildAgencyPaths())
                .components(new Components()
                        .addSchemas("AgencyRequestDTO", agencyRequestSchema())
                        .addSchemas("AgencyResponseDTO", agencyResponseSchema())
                        .addSecuritySchemes("bearer", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Bearer token for authentication")
                        )
                )
                .addSecurityItem(new SecurityRequirement().addList("bearer"));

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

    // ── Build Paths for Agency Endpoints ────────────────────────────────

    private Paths buildAgencyPaths() {
        Paths paths = new Paths();

        // POST /api/agencies
        paths.addPathItem("/api/agencies", new PathItem()
                .post(new Operation()
                        .summary("Create a new agency")
                        .description("Create a new agency with optional agents and countries")
                        .tags(List.of("Agency"))
                        .requestBody(jsonBody("AgencyRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("201", new ApiResponse()
                                        .description("Agency created successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/AgencyResponseDTO"))))
                                )
                                .addApiResponse("400", new ApiResponse().description("Invalid input"))
                        )
                )
                // GET /api/agencies
                .get(new Operation()
                        .summary("Get all agencies")
                        .description("Retrieve a list of all agencies")
                        .tags(List.of("Agency"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("List of agencies retrieved successfully")
                                )
                        )
                )
        );

        // GET /api/agencies/{id}
        paths.addPathItem("/api/agencies/{id}", new PathItem()
                .get(new Operation()
                        .summary("Get agency by ID")
                        .description("Retrieve a specific agency by its ID")
                        .tags(List.of("Agency"))
                        .addParametersItem(pathParam("id", "Agency ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Agency retrieved successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/AgencyResponseDTO"))))
                                )
                                .addApiResponse("404", new ApiResponse().description("Agency not found"))
                        )
                )
                // PUT /api/agencies/{id}
                .put(new Operation()
                        .summary("Update agency")
                        .description("Update an existing agency (partial update)")
                        .tags(List.of("Agency"))
                        .addParametersItem(pathParam("id", "Agency ID"))
                        .requestBody(jsonBody("AgencyRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Agency updated successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/AgencyResponseDTO"))))
                                )
                                .addApiResponse("404", new ApiResponse().description("Agency not found"))
                        )
                )
                // DELETE /api/agencies/{id}
                .delete(new Operation()
                        .summary("Delete agency")
                        .description("Delete an agency and detach all associated agents")
                        .tags(List.of("Agency"))
                        .addParametersItem(pathParam("id", "Agency ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Agency deleted successfully"))
                                .addApiResponse("404", new ApiResponse().description("Agency not found"))
                        )
                )
        );

        // PATCH /api/agencies/{id}/activate
        paths.addPathItem("/api/agencies/{id}/activate", new PathItem()
                .patch(new Operation()
                        .summary("Activate agency")
                        .description("Activate an agency")
                        .tags(List.of("Agency"))
                        .addParametersItem(pathParam("id", "Agency ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Agency activated successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/AgencyResponseDTO"))))
                                )
                                .addApiResponse("404", new ApiResponse().description("Agency not found"))
                        )
                )
        );

        // PATCH /api/agencies/{id}/deactivate
        paths.addPathItem("/api/agencies/{id}/deactivate", new PathItem()
                .patch(new Operation()
                        .summary("Deactivate agency")
                        .description("Deactivate an agency")
                        .tags(List.of("Agency"))
                        .addParametersItem(pathParam("id", "Agency ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse()
                                        .description("Agency deactivated successfully")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/AgencyResponseDTO"))))
                                )
                                .addApiResponse("404", new ApiResponse().description("Agency not found"))
                        )
                )
        );

        // POST /api/agencies/{agencyId}/agents/{agentCode}
        paths.addPathItem("/api/agencies/{agencyId}/agents/{agentCode}", new PathItem()
                .post(new Operation()
                        .summary("Attach agent to agency")
                        .description("Attach a single agent to an agency")
                        .tags(List.of("Agency Agents"))
                        .addParametersItem(pathParam("agencyId", "Agency ID"))
                        .addParametersItem(new Parameter().name("agentCode").in("path").required(true)
                                .description("Agent code").schema(new StringSchema()))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Agent attached successfully"))
                                .addApiResponse("404", new ApiResponse().description("Agency or agent not found"))
                                .addApiResponse("409", new ApiResponse().description("Agent already attached to another agency"))
                        )
                )
                // DELETE /api/agencies/{agencyId}/agents/{agentCode}
                .delete(new Operation()
                        .summary("Detach agent from agency")
                        .description("Detach a single agent from an agency")
                        .tags(List.of("Agency Agents"))
                        .addParametersItem(pathParam("agencyId", "Agency ID"))
                        .addParametersItem(new Parameter().name("agentCode").in("path").required(true)
                                .description("Agent code").schema(new StringSchema()))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Agent detached successfully"))
                                .addApiResponse("404", new ApiResponse().description("Agency or agent not found"))
                                .addApiResponse("409", new ApiResponse().description("Agent not attached to this agency"))
                        )
                )
        );

        // POST /api/agencies/{agencyId}/agents
        paths.addPathItem("/api/agencies/{agencyId}/agents", new PathItem()
                .post(new Operation()
                        .summary("Attach multiple agents to agency")
                        .description("Attach multiple agents to an agency")
                        .tags(List.of("Agency Agents"))
                        .addParametersItem(pathParam("agencyId", "Agency ID"))
                        .requestBody(new RequestBody()
                                .content(new Content().addMediaType("application/json",
                                        new MediaType().schema(new Schema<>().type("array")
                                                .items(new StringSchema()))))
                                .description("Array of agent codes"))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Agents attached successfully"))
                                .addApiResponse("404", new ApiResponse().description("Agency or one or more agents not found"))
                        )
                )
                // DELETE /api/agencies/{agencyId}/agents
                .delete(new Operation()
                        .summary("Detach multiple agents from agency")
                        .description("Detach multiple agents from an agency")
                        .tags(List.of("Agency Agents"))
                        .addParametersItem(pathParam("agencyId", "Agency ID"))
                        .requestBody(new RequestBody()
                                .content(new Content().addMediaType("application/json",
                                        new MediaType().schema(new Schema<>().type("array")
                                                .items(new StringSchema()))))
                                .description("Array of agent codes"))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Agents detached successfully"))
                                .addApiResponse("404", new ApiResponse().description("Agency or one or more agents not found"))
                        )
                )
        );

        return paths;
    }

    // ── Schemas ────────────────────────────────

    private Schema<?> agencyRequestSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("name", new StringSchema().description("Agency name").example("Central Agency"));
        schema.addProperty("address", new StringSchema().description("Agency address").example("123 Main St"));
        schema.addProperty("active", new Schema<>().type("boolean").description("Active status").example(true));
        schema.addProperty("dailyLimit", new Schema<>().type("number").format("double").description("Daily transaction limit").example(10000.00));
        schema.addProperty("countryIds", new Schema<>().type("array").items(new Schema<>().type("integer").format("int64")).description("Country IDs"));
        schema.addProperty("agentCodes", new Schema<>().type("array").items(new StringSchema()).description("Agent codes"));
        return schema;
    }

    private Schema<?> agencyResponseSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("id", new Schema<>().type("integer").format("int64").description("Agency ID"));
        schema.addProperty("name", new StringSchema().description("Agency name"));
        schema.addProperty("address", new StringSchema().description("Agency address"));
        schema.addProperty("active", new Schema<>().type("boolean").description("Active status"));
        schema.addProperty("dailyLimit", new Schema<>().type("number").format("double").description("Daily transaction limit"));
        schema.addProperty("countryIds", new Schema<>().type("array").items(new Schema<>().type("integer").format("int64")));
        schema.addProperty("agentCodes", new Schema<>().type("array").items(new StringSchema()));
        return schema;
    }

    // ── Helpers ────────────────────────────────

    private RequestBody jsonBody(String schemaName) {
        return new RequestBody()
                .content(new Content().addMediaType("application/json",
                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + schemaName))));
    }

    private Parameter pathParam(String name, String description) {
        return new Parameter()
                .name(name)
                .in("path")
                .required(true)
                .description(description)
                .schema(new Schema<>().type("integer").format("int64"));
    }
}