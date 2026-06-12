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
        Paths paths = buildAgencyPaths();
        buildNotificationPaths().forEach(paths::addPathItem);
        buildAuditPaths().forEach(paths::addPathItem);
        buildCurrencyPaths().forEach(paths::addPathItem);
        buildCorridorPaths().forEach(paths::addPathItem);
        buildPricingGridPaths().forEach(paths::addPathItem);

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
                .paths(paths)
                .components(new Components()
                        .addSchemas("AgencyRequestDTO", agencyRequestSchema())
                        .addSchemas("AgencyResponseDTO", agencyResponseSchema())
                        // Notification
                        .addSchemas("NotificationRequestDTO", notificationRequestSchema())
                        .addSchemas("NotificationResponseDTO", notificationResponseSchema())
                        // Audit
                        .addSchemas("JournalAuditRequestDTO", auditRequestSchema())
                        .addSchemas("JournalAuditResponseDTO", auditResponseSchema())

                        .addSecuritySchemes("bearer", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Bearer token for authentication")
                        )
                        .addSchemas("CurrencyRequestDTO", currencyRequestSchema())
                        .addSchemas("CurrencyResponseDTO", currencyResponseSchema())
                        .addSchemas("CorridorRequestDTO", corridorRequestSchema())
                        .addSchemas("CorridorResponseDTO", corridorResponseSchema())
                        .addSchemas("PricingGridRequestDTO", pricingGridRequestSchema())
                        .addSchemas("PricingGridResponseDTO", pricingGridResponseSchema())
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


    //notification
    private Paths buildNotificationPaths() {

        Paths paths = new Paths();

        paths.addPathItem("/api/notifications",

                new PathItem()

                        .post(new Operation()
                                .summary("Send notification")
                                .description("Send SMS or Email notification")
                                .tags(List.of("Notification"))
                                .requestBody(
                                        jsonBody("NotificationRequestDTO")
                                )
                                .responses(new ApiResponses()

                                        .addApiResponse("201",
                                                new ApiResponse()
                                                        .description("Notification sent")
                                                        .content(
                                                                new Content()
                                                                        .addMediaType(
                                                                                "application/json",
                                                                                new MediaType()
                                                                                        .schema(
                                                                                                new Schema<>()
                                                                                                        .$ref("#/components/schemas/NotificationResponseDTO")
                                                                                        )
                                                                        )
                                                        )
                                        )

                                        .addApiResponse("400",
                                                new ApiResponse()
                                                        .description("Invalid request")
                                        )
                                )
                        )

                        .get(new Operation()
                                .summary("Get all notifications")
                                .description("Retrieve all notifications")
                                .tags(List.of("Notification"))
                                .responses(new ApiResponses()

                                        .addApiResponse("200",
                                                new ApiResponse()
                                                        .description("Notifications retrieved")
                                        )
                                )
                        )
        );

        paths.addPathItem(
                "/api/notifications/transfer/{transferId}",

                new PathItem()
                        .get(new Operation()

                                .summary("Get transfer notifications")

                                .description(
                                        "Retrieve notifications linked to a transfer"
                                )

                                .tags(List.of("Notification"))

                                .addParametersItem(
                                        pathParam(
                                                "transferId",
                                                "Transfer ID"
                                        )
                                )

                                .responses(
                                        new ApiResponses()
                                                .addApiResponse(
                                                        "200",
                                                        new ApiResponse()
                                                                .description(
                                                                        "Notifications retrieved"
                                                                )
                                                )
                                )
                        )
        );

        return paths;
    }

    //audit
    private Paths buildAuditPaths() {

        Paths paths = new Paths();

        paths.addPathItem("/api/audits",

                new PathItem()

                        .post(new Operation()

                                .summary("Create audit log")

                                .description(
                                        "Create a journal audit entry"
                                )

                                .tags(List.of("Journal Audit"))

                                .requestBody(
                                        jsonBody("JournalAuditRequestDTO")
                                )

                                .responses(
                                        new ApiResponses()

                                                .addApiResponse(
                                                        "201",
                                                        new ApiResponse()
                                                                .description(
                                                                        "Audit created"
                                                                )
                                                                .content(
                                                                        new Content()
                                                                                .addMediaType(
                                                                                        "application/json",
                                                                                        new MediaType()
                                                                                                .schema(
                                                                                                        new Schema<>()
                                                                                                                .$ref("#/components/schemas/JournalAuditResponseDTO")
                                                                                                )
                                                                                )
                                                                )
                                                )
                                )
                        )
        );

        paths.addPathItem(
                "/api/audits/agency/{agencyId}",

                new PathItem()

                        .get(new Operation()

                                .summary(
                                        "Get audits by agency"
                                )

                                .tags(
                                        List.of(
                                                "Journal Audit"
                                        )
                                )

                                .addParametersItem(
                                        pathParam(
                                                "agencyId",
                                                "Agency ID"
                                        )
                                )

                                .responses(
                                        new ApiResponses()
                                                .addApiResponse(
                                                        "200",
                                                        new ApiResponse()
                                                                .description(
                                                                        "Audit list retrieved"
                                                                )
                                                )
                                )
                        )
        );

        paths.addPathItem(
                "/api/audits/agent/{agentId}",
                new PathItem()
                        .get(new Operation()

                                .summary(
                                        "Get audits by agent"
                                )

                                .tags(
                                        List.of(
                                                "Journal Audit"
                                        )
                                )

                                .addParametersItem(
                                        pathParam(
                                                "agentId",
                                                "Agent ID"
                                        )
                                )

                                .responses(
                                        new ApiResponses()
                                                .addApiResponse(
                                                        "200",
                                                        new ApiResponse()
                                                                .description(
                                                                        "Audit list retrieved"
                                                                )
                                                )
                                )
                        )
        );

        paths.addPathItem(
                "/api/audits/transfer/{transferId}",
                new PathItem()
                        .get(new Operation()

                                .summary(
                                        "Get audits by transfer"
                                )

                                .tags(
                                        List.of(
                                                "Journal Audit"
                                        )
                                )

                                .addParametersItem(
                                        pathParam(
                                                "transferId",
                                                "Transfer ID"
                                        )
                                )

                                .responses(
                                        new ApiResponses()
                                                .addApiResponse(
                                                        "200",
                                                        new ApiResponse()
                                                                .description(
                                                                        "Audit list retrieved"
                                                                )
                                                )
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

    private Schema<?> notificationRequestSchema() {

        ObjectSchema schema = new ObjectSchema();

        schema.addProperty(
                "transferId",
                new Schema<>()
                        .type("integer")
                        .format("int64")
        );

        schema.addProperty(
                "channel",
                new StringSchema()
                        .example("SMS")
        );

        schema.addProperty(
                "type",
                new StringSchema()
                        .example("STATUS_UPDATE")
        );

        schema.addProperty(
                "message",
                new StringSchema()
                        .example("Transfer validated")
        );

        return schema;
    }

    private Schema<?> notificationResponseSchema() {

        ObjectSchema schema = new ObjectSchema();

        schema.addProperty("id",
                new Schema<>()
                        .type("integer")
                        .format("int64"));

        schema.addProperty("channel",
                new StringSchema());

        schema.addProperty("type",
                new StringSchema());

        schema.addProperty("message",
                new StringSchema());

        schema.addProperty("sentAt",
                new StringSchema());

        return schema;
    }

    private Schema<?> auditRequestSchema() {

        ObjectSchema schema = new ObjectSchema();

        schema.addProperty("action",
                new StringSchema()
                        .example("TRANSFER_CREATED"));

        schema.addProperty("detail",
                new StringSchema()
                        .example("Transfer #1001 created"));

        schema.addProperty("agencyId",
                new Schema<>()
                        .type("integer")
                        .format("int64"));

        schema.addProperty(
                "agentCode",
                new StringSchema()
                        .example("AGT001"));

        schema.addProperty("transferId",
                new Schema<>()
                        .type("integer")
                        .format("int64"));

        return schema;
    }

    private Schema<?> auditResponseSchema() {

        ObjectSchema schema = new ObjectSchema();

        schema.addProperty("id",
                new Schema<>()
                        .type("integer")
                        .format("int64"));

        schema.addProperty("action",
                new StringSchema());

        schema.addProperty("detail",
                new StringSchema());

        schema.addProperty("timeStamp",
                new StringSchema());

        schema.addProperty("agencyId",
                new Schema<>()
                        .type("integer")
                        .format("int64"));

        schema.addProperty(
                "agentCode",
                new StringSchema()
                        .example("AGT001"));

        schema.addProperty("transferId",
                new Schema<>()
                        .type("integer")
                        .format("int64"));

        return schema;
    }

    private Schema<?> currencyRequestSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("code", new StringSchema().example("MAD"));
        schema.addProperty("name", new StringSchema().example("Moroccan Dirham"));
        schema.addProperty("active", new Schema<>().type("boolean").example(true));
        schema.addProperty("exchangeRate", new Schema<>().type("number").format("double").example(1.0));
        return schema;
    }

    private Schema<?> currencyResponseSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("id", new Schema<>().type("integer").format("int64"));
        schema.addProperty("code", new StringSchema());
        schema.addProperty("name", new StringSchema());
        schema.addProperty("active", new Schema<>().type("boolean"));
        schema.addProperty("exchangeRate", new Schema<>().type("number").format("double"));
        return schema;
    }

    private Schema<?> corridorRequestSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("sourceCountryId", new Schema<>().type("integer").format("int64").example(1));
        schema.addProperty("destinationCountryId", new Schema<>().type("integer").format("int64").example(2));
        schema.addProperty("active", new Schema<>().type("boolean").example(true));
        return schema;
    }

    private Schema<?> corridorResponseSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("id", new Schema<>().type("integer").format("int64"));
        schema.addProperty("sourceCountryName", new StringSchema());
        schema.addProperty("destinationCountryName", new StringSchema());
        schema.addProperty("active", new Schema<>().type("boolean"));
        return schema;
    }

    private Schema<?> pricingGridRequestSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("corridorId", new Schema<>().type("integer").format("int64"));
        schema.addProperty("amountMin", new Schema<>().type("number").format("double").example(0));
        schema.addProperty("amountMax", new Schema<>().type("number").format("double").example(1000));
        schema.addProperty("fixedCost", new Schema<>().type("number").format("double").example(10));
        schema.addProperty("percentageFee", new Schema<>().type("number").format("double").example(2.5));
        schema.addProperty("agencyShare", new Schema<>().type("number").format("double").example(1.0));
        return schema;
    }

    private Schema<?> pricingGridResponseSchema() {
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty("id", new Schema<>().type("integer").format("int64"));
        schema.addProperty("corridorId", new Schema<>().type("integer").format("int64"));
        schema.addProperty("sourceCountry", new StringSchema());
        schema.addProperty("destinationCountry", new StringSchema());
        schema.addProperty("amountMin", new Schema<>().type("number").format("double"));
        schema.addProperty("amountMax", new Schema<>().type("number").format("double"));
        schema.addProperty("fixedCost", new Schema<>().type("number").format("double"));
        schema.addProperty("percentageFee", new Schema<>().type("number").format("double"));
        schema.addProperty("agencyShare", new Schema<>().type("number").format("double"));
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

    //Currency
    private Paths buildCurrencyPaths() {
        Paths paths = new Paths();

        paths.addPathItem("/api/currencies", new PathItem()
                .post(new Operation()
                        .summary("Create currency")
                        .description("Create a new currency")
                        .tags(List.of("Currency"))
                        .requestBody(jsonBody("CurrencyRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("201", new ApiResponse().description("Currency created")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CurrencyResponseDTO")))))
                                .addApiResponse("400", new ApiResponse().description("Invalid input"))))
                .get(new Operation()
                        .summary("Get all currencies")
                        .description("Retrieve all currencies")
                        .tags(List.of("Currency"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Currencies retrieved"))))
        );
        paths.addPathItem("/api/currencies/{id}", new PathItem()
                .get(new Operation()
                        .summary("Get currency by ID")
                        .tags(List.of("Currency"))
                        .addParametersItem(pathParam("id", "Currency ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Currency retrieved")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CurrencyResponseDTO")))))
                                .addApiResponse("404", new ApiResponse().description("Currency not found"))))
                .put(new Operation()
                        .summary("Update currency")
                        .tags(List.of("Currency"))
                        .addParametersItem(pathParam("id", "Currency ID"))
                        .requestBody(jsonBody("CurrencyRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Currency updated"))))
                .delete(new Operation()
                        .summary("Delete currency")
                        .tags(List.of("Currency"))
                        .addParametersItem(pathParam("id", "Currency ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Currency deleted"))))
        );

        return paths;
    }

    //Corridor
    private Paths buildCorridorPaths() {
        Paths paths = new Paths();

        paths.addPathItem("/api/corridors", new PathItem()
                .post(new Operation()
                        .summary("Create corridor")
                        .description("Create a new transfer corridor")
                        .tags(List.of("Corridor"))
                        .requestBody(jsonBody("CorridorRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("201", new ApiResponse().description("Corridor created")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CorridorResponseDTO")))))))
                .get(new Operation()
                        .summary("Get all corridors")
                        .tags(List.of("Corridor"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Corridors retrieved"))))
        );
        paths.addPathItem("/api/corridors/{id}", new PathItem()
                .get(new Operation()
                        .summary("Get corridor by ID")
                        .tags(List.of("Corridor"))
                        .addParametersItem(pathParam("id", "Corridor ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Corridor retrieved")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/CorridorResponseDTO")))))))
                .delete(new Operation()
                        .summary("Delete corridor")
                        .tags(List.of("Corridor"))
                        .addParametersItem(pathParam("id", "Corridor ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Corridor deleted"))))
        );
        return paths;

    }

    //Pricing grid
    private Paths buildPricingGridPaths() {
        Paths paths = new Paths();

        paths.addPathItem("/api/pricing-grids", new PathItem()
                .post(new Operation()
                        .summary("Create pricing grid")
                        .description("Create a new pricing grid")
                        .tags(List.of("Pricing Grid"))
                        .requestBody(jsonBody("PricingGridRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("201", new ApiResponse().description("Pricing grid created")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/PricingGridResponseDTO")))))))
                .get(new Operation()
                        .summary("Get all pricing grids")
                        .tags(List.of("Pricing Grid"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Pricing grids retrieved"))))
        );
        paths.addPathItem("/api/pricing-grids/{id}", new PathItem()
                .get(new Operation()
                        .summary("Get pricing grid by ID")
                        .tags(List.of("Pricing Grid"))
                        .addParametersItem(pathParam("id", "Pricing grid ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Pricing grid retrieved")
                                        .content(new Content().addMediaType("application/json",
                                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/PricingGridResponseDTO")))))))
                .put(new Operation()
                        .summary("Update pricing grid")
                        .tags(List.of("Pricing Grid"))
                        .addParametersItem(pathParam("id", "Pricing grid ID"))
                        .requestBody(jsonBody("PricingGridRequestDTO"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Pricing grid updated"))))
                .delete(new Operation()
                        .summary("Delete pricing grid")
                        .tags(List.of("Pricing Grid"))
                        .addParametersItem(pathParam("id", "Pricing grid ID"))
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Pricing grid deleted"))))
        );

        return paths;
    }



    }