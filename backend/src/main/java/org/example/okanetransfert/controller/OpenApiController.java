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
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
                                .description("Local Tomcat server")
                ))
                .components(buildComponents())
                .paths(buildPaths());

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

    private Components buildComponents() {
        return new Components()

                .addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                )

                .addSchemas("LoginRequestDTO", loginRequestSchema())
                .addSchemas("LoginResponseDTO", loginResponseSchema())
                .addSchemas("ClientRegisterRequestDTO", clientRegisterRequestSchema())

                .addSchemas("CashRegisterMouvementRequestDTO",  cashRegisterMovementRequestSchema())
                .addSchemas("CashRegisterMouvementResponseDTO", cashRegisterMovementResponseSchema())

                .addSchemas("AdminCreateUserRequestDTO", adminCreateUserRequestSchema())
                .addSchemas("UpdateUserRequestDTO", updateUserRequestSchema())
                .addSchemas("UserResponseDTO", userResponseSchema())

                .addSchemas("ClientResponseDTO", clientResponseSchema())
                .addSchemas("AgentResponseDTO", agentResponseSchema())


                .addSchemas("CurrencyRequestDTO", currencyRequestSchema())
                .addSchemas("CurrencyResponseDTO", currencyResponseSchema())

                .addSchemas("PricingGridRequestDTO", pricingGridRequestSchema())
                .addSchemas("PricingGridResponseDTO", pricingGridResponseSchema())

                .addSchemas("CashRegisterRequestDTO", cashRegisterRequestSchema())
                .addSchemas("CashRegisterResponseDTO", cashRegisterResponseSchema())

                .addSchemas("TransferRequestDTO", transferRequestSchema())
                .addSchemas("TransferResponseDTO", transferResponseSchema())

                .addSchemas("ChangePasswordRequestDTO", changePasswordRequestSchema());
    }

    private Paths buildPaths() {
        return new Paths()

                // AUTH
                .addPathItem("/api/auth/register", new PathItem()
                        .post(publicOperation(
                                "Authentication",
                                "Register client",
                                "Register a new client account.",
                                jsonBody("ClientRegisterRequestDTO"),
                                created("Client registered successfully", "ClientResponseDTO")
                        ))
                )

                .addPathItem("/api/auth/login", new PathItem()
                        .post(publicOperation(
                                "Authentication",
                                "Login",
                                "Authenticate a user and return a JWT token.",
                                jsonBody("LoginRequestDTO"),
                                ok("Login successful", "LoginResponseDTO")
                        ))
                )

                .addPathItem("/api/auth/logout", new PathItem()
                        .post(securedOperation(
                                "Authentication",
                                "Logout",
                                "Logout endpoint. With stateless JWT, the frontend usually deletes the token.",
                                null,
                                noContent("Logout successful")
                        ))
                )

                // ACCOUNT
                .addPathItem("/api/account/me/password", new PathItem()
                        .put(securedOperation(
                                "Account",
                                "Change password",
                                "Change the connected user's password.",
                                jsonBody("ChangePasswordRequestDTO"),
                                okNoBody("Password changed successfully")
                        ))
                )

                // ADMIN USERS
                .addPathItem("/api/admin/users", new PathItem()
                        .post(securedOperation(
                                "Admin - Users",
                                "Create user",
                                "Admin creates a user by specifying the role: ADMIN, AGENT, or CLIENT.",
                                jsonBody("AdminCreateUserRequestDTO"),
                                created("User created successfully", "UserResponseDTO")
                        ))
                        .get(securedOperation(
                                "Admin - Users",
                                "Get all users",
                                "Display all users.",
                                null,
                                okArray("Users retrieved successfully", "UserResponseDTO")
                        ))
                )

                .addPathItem("/api/admin/users/by-role", new PathItem()
                        .get(securedOperation(
                                "Admin - Users",
                                "Get users by role",
                                "Display users filtered by role.",
                                List.of(roleQueryParam()),
                                null,
                                okArray("Users retrieved successfully", "UserResponseDTO")
                        ))
                )

                .addPathItem("/api/admin/users/{id}", new PathItem()
                        .get(securedOperation(
                                "Admin - Users",
                                "Get user by id",
                                "Get a specific user by id.",
                                List.of(pathLong("id", "User id")),
                                null,
                                ok("User retrieved successfully", "UserResponseDTO")
                        ))
                        .put(securedOperation(
                                "Admin - Users",
                                "Update user",
                                "Update a user profile or role-specific information.",
                                List.of(pathLong("id", "User id")),
                                jsonBody("UpdateUserRequestDTO"),
                                ok("User updated successfully", "UserResponseDTO")
                        ))
                )

                .addPathItem("/api/admin/users/{id}/activate", new PathItem()
                        .patch(securedOperation(
                                "Admin - Users",
                                "Activate user",
                                "Set user status to active.",
                                List.of(pathLong("id", "User id")),
                                null,
                                okNoBody("User activated successfully")
                        ))
                )

                .addPathItem("/api/admin/users/{id}/deactivate", new PathItem()
                        .patch(securedOperation(
                                "Admin - Users",
                                "Deactivate user",
                                "Set user status to inactive.",
                                List.of(pathLong("id", "User id")),
                                null,
                                okNoBody("User deactivated successfully")
                        ))
                )

                // ADMIN CURRENCIES
                .addPathItem("/api/admin/currencies", new PathItem()
                        .post(securedOperation(
                                "Admin - Currencies",
                                "Create currency",
                                "Create a new currency.",
                                jsonBody("CurrencyRequestDTO"),
                                created("Currency created successfully", "CurrencyResponseDTO")
                        ))
                        .get(securedOperation(
                                "Admin - Currencies",
                                "Get all currencies",
                                "Display all currencies.",
                                null,
                                okArray("Currencies retrieved successfully", "CurrencyResponseDTO")
                        ))
                )

                .addPathItem("/api/admin/currencies/{id}", new PathItem()
                        .get(securedOperation(
                                "Admin - Currencies",
                                "Get currency by id",
                                "Get a specific currency by id.",
                                List.of(pathLong("id", "Currency id")),
                                null,
                                ok("Currency retrieved successfully", "CurrencyResponseDTO")
                        ))
                        .put(securedOperation(
                                "Admin - Currencies",
                                "Update currency",
                                "Update currency information such as exchange rate or active status.",
                                List.of(pathLong("id", "Currency id")),
                                jsonBody("CurrencyRequestDTO"),
                                ok("Currency updated successfully", "CurrencyResponseDTO")
                        ))
                        .delete(securedOperation(
                                "Admin - Currencies",
                                "Delete currency",
                                "Delete a currency by id.",
                                List.of(pathLong("id", "Currency id")),
                                null,
                                noContent("Currency deleted successfully")
                        ))
                )

                // ADMIN PRICING GRIDS
                .addPathItem("/api/admin/pricing-grids", new PathItem()
                        .post(securedOperation(
                                "Admin - Pricing Grids",
                                "Create pricing grid",
                                "Create a pricing grid for a transfer corridor.",
                                jsonBody("PricingGridRequestDTO"),
                                created("Pricing grid created successfully", "PricingGridResponseDTO")
                        ))
                        .get(securedOperation(
                                "Admin - Pricing Grids",
                                "Get all pricing grids",
                                "Display all pricing grids.",
                                null,
                                okArray("Pricing grids retrieved successfully", "PricingGridResponseDTO")
                        ))
                )

                .addPathItem("/api/admin/pricing-grids/{id}", new PathItem()
                        .get(securedOperation(
                                "Admin - Pricing Grids",
                                "Get pricing grid by id",
                                "Get a specific pricing grid by id.",
                                List.of(pathLong("id", "Pricing grid id")),
                                null,
                                ok("Pricing grid retrieved successfully", "PricingGridResponseDTO")
                        ))
                        .put(securedOperation(
                                "Admin - Pricing Grids",
                                "Update pricing grid",
                                "Update a pricing grid.",
                                List.of(pathLong("id", "Pricing grid id")),
                                jsonBody("PricingGridRequestDTO"),
                                ok("Pricing grid updated successfully", "PricingGridResponseDTO")
                        ))
                        .delete(securedOperation(
                                "Admin - Pricing Grids",
                                "Delete pricing grid",
                                "Delete a pricing grid by id.",
                                List.of(pathLong("id", "Pricing grid id")),
                                null,
                                noContent("Pricing grid deleted successfully")
                        ))
                )

                // AGENT PROFILE
                .addPathItem("/api/agents/me", new PathItem()
                        .get(securedOperation(
                                "Agent",
                                "Get connected agent profile",
                                "Get the profile of the connected agent from JWT.",
                                null,
                                ok("Agent retrieved successfully", "AgentResponseDTO")
                        ))
                )

                .addPathItem("/api/agents/agency/{agencyId}", new PathItem()
                        .get(securedOperation(
                                "Agent",
                                "Get agents by agency",
                                "Display all agents belonging to one agency.",
                                List.of(pathLong("agencyId", "Agency id")),
                                null,
                                okArray("Agents retrieved successfully", "AgentResponseDTO")
                        ))
                )

                // AGENT TRANSFERS
                .addPathItem("/api/agents/transfers", new PathItem()
                        .post(securedOperation(
                                "Agent - Transfers",
                                "Create transfer",
                                "Agent creates a transfer.",
                                jsonBody("TransferRequestDTO"),
                                created("Transfer created successfully", "TransferResponseDTO")
                        ))
                        .get(securedOperation(
                                "Agent - Transfers",
                                "Get all transfers",
                                "Display all transfers.",
                                null,
                                okArray("Transfers retrieved successfully", "TransferResponseDTO")
                        ))
                )

                .addPathItem("/api/agents/transfers/code/{payoutCode}", new PathItem()
                        .get(securedOperation(
                                "Agent - Transfers",
                                "Get transfer by payout code",
                                "Find a transfer using its payout code.",
                                List.of(pathString("payoutCode", "Transfer payout code")),
                                null,
                                ok("Transfer retrieved successfully", "TransferResponseDTO")
                        ))
                )

                .addPathItem("/api/agents/transfers/agent/{agentId}", new PathItem()
                        .get(securedOperation(
                                "Agent - Transfers",
                                "Get transfers by agent",
                                "Display transfers handled by a specific agent.",
                                List.of(pathLong("agentId", "Agent id")),
                                null,
                                okArray("Transfers retrieved successfully", "TransferResponseDTO")
                        ))
                )

                .addPathItem("/api/agents/transfers/{transferId}/cancel", new PathItem()
                        .patch(securedOperation(
                                "Agent - Transfers",
                                "Cancel transfer",
                                "Cancel a transfer if it has not been paid.",
                                List.of(pathLong("transferId", "Transfer id")),
                                null,
                                ok("Transfer cancelled successfully", "TransferResponseDTO")
                        ))
                )

                .addPathItem("/api/agents/transfers/pay/{payoutCode}", new PathItem()
                        .patch(securedOperation(
                                "Agent - Transfers",
                                "Pay transfer",
                                "Pay a pending transfer using its payout code.",
                                List.of(pathString("payoutCode", "Transfer payout code")),
                                null,
                                ok("Transfer paid successfully", "TransferResponseDTO")
                        ))
                )

                // AGENT CASH REGISTERS
                .addPathItem("/api/cash-registers", new PathItem()  //cashRegisterController
                        .post(securedOperation(
                                "Agent - Cash Registers",
                                "Create cash register",
                                "Create a cash register for an agent.",
                                jsonBody("CashRegisterRequestDTO"),
                                created("Cash register created successfully", "CashRegisterResponseDTO")
                        ))
                )

                .addPathItem("/api/cash-registers/{id}", new PathItem() //cashRegisterController
                        .get(securedOperation(
                                "Agent - Cash Registers",
                                "Get cash register by id",
                                "Get a specific cash register by id.",
                                List.of(pathLong("id", "Cash register id")),
                                null,
                                ok("Cash register retrieved successfully", "CashRegisterResponseDTO")
                        ))
                        .put(securedOperation(
                                "Agent - Cash Registers",
                                "Update cash register",
                                "Update a cash register.",
                                List.of(pathLong("id", "Cash register id")),
                                jsonBody("CashRegisterRequestDTO"),
                                ok("Cash register updated successfully", "CashRegisterResponseDTO")
                        ))
                        .delete(securedOperation(
                                "Agent - Cash Registers",
                                "Delete cash register",
                                "Delete a cash register by id.",
                                List.of(pathLong("id", "Cash register id")),
                                null,
                                noContent("Cash register deleted successfully")
                        ))
                )

                .addPathItem("/api/cash-registers/agent/{agentCode}", new PathItem() //cashRegisterController
                        .get(securedOperation(
                                "Agent - Cash Registers",
                                "Get cash registers by agent code",
                                "Display all cash registers for a specific agent code.",
                                List.of(pathString("agentCode", "Agent code")),
                                null,
                                okArray("Cash registers retrieved successfully", "CashRegisterResponseDTO")
                        ))
                )

                .addPathItem("/api/cash-registers/{id}/close", new PathItem()
                        .post(securedOperation( //cashRegisterController
                                "Agent - Cash Registers",
                                "Close cash register",
                                "Close a cash register and calculate the closing balance.",
                                List.of(pathLong("id", "Cash register id")),
                                null,
                                ok("Cash register closed successfully", "CashRegisterResponseDTO")
                        ))
                )

                .addPathItem("/api/cash-registers/{id}/balance", new PathItem()
                        .get(securedOperation(
                                "Agent - Cash Registers",
                                "Calculate cash register balance",
                                "Calculate the current balance of a cash register.",
                                List.of(pathLong("id", "Cash register id")),
                                null,
                                okPrimitive("Balance calculated successfully", "number", "double")
                        ))
                )

                // CLIENT PROFILE
                .addPathItem("/api/clients/me", new PathItem()
                        .get(securedOperation(
                                "Client",
                                "Get connected client profile",
                                "Get the profile of the connected client from JWT.",
                                null,
                                ok("Client retrieved successfully", "ClientResponseDTO")
                        ))
                )

                .addPathItem("/api/clients/me/profile", new PathItem()
                        .put(securedOperation(
                                "Client",
                                "Update connected client profile",
                                "Update the profile of the connected client.",
                                jsonBody("UpdateUserRequestDTO"),
                                ok("Client profile updated successfully", "ClientResponseDTO")
                        ))
                )
                //cash register movements
                .addPathItem("/api/agents/{agentCode}/cash-registers/{cashRegisterId}/movements", new PathItem()
                        .post(securedOperation(
                                "Agent - Cash Register Movements",
                                "Add cash register movement",
                                "Add a movement to a cash register.",
                                jsonBody("CashRegisterMouvementRequestDTO"),
                                created("Cash register movement added successfully", "CashRegisterMouvementResponseDTO")
                        ))
                        .get(securedOperation(
                                "Agent - Cash Register Movements",
                                "Get movements by cash register",
                                "Display all movements for a specific cash register.",
                                null,
                                okArray("Cash register movements retrieved successfully", "CashRegisterMouvementResponseDTO")
                        ))
                )

                 .addPathItem("/api/agents/{agentCode}/cash-registers/{cashRegisterId}/movements/{id}", new PathItem()
                         .get(securedOperation(
                                 "Agent - Cash Register Movements",
                                 "Get movement by id",
                                 "Get a specific cash register movement by id.",
                                 List.of(pathLong("id", "Cash register movement id")),
                                 null,
                                 ok("Cash register movement retrieved successfully", "CashRegisterMouvementResponseDTO")
                         ))
                         .delete(securedOperation(
                                 "Agent - Cash Register Movements",
                                 "Delete movement",
                                 "Delete a cash register movement by id.",
                                 List.of(pathLong("id", "Cash register movement id")),
                                 null,
                                 noContent("Cash register movement deleted successfully")
                         ))
                 )

                // CLIENT TRANSFER HISTORY
                .addPathItem("/api/clients/me/transfers/sent", new PathItem()
                        .get(securedOperation(
                                "Client - Transfers",
                                "Get sent transfers",
                                "Display transfers sent by the connected client.",
                                null,
                                okArray("Sent transfers retrieved successfully", "TransferResponseDTO")
                        ))
                )

                .addPathItem("/api/clients/me/transfers/received", new PathItem()
                        .get(securedOperation(
                                "Client - Transfers",
                                "Get received transfers",
                                "Display transfers where the connected client is the beneficiary.",
                                null,
                                okArray("Received transfers retrieved successfully", "TransferResponseDTO")
                        ))
                );
    }

    // ---------------------------------------------------------------------
    // Operation helpers
    // ---------------------------------------------------------------------

    private Operation publicOperation(
            String tag,
            String summary,
            String description,
            RequestBody requestBody,
            ApiResponses responses
    ) {
        Operation operation = baseOperation(tag, summary, description, requestBody, responses);
        return operation;
    }

    private Operation securedOperation(
            String tag,
            String summary,
            String description,
            RequestBody requestBody,
            ApiResponses responses
    ) {
        return baseOperation(tag, summary, description, requestBody, responses)
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    private Operation securedOperation(
            String tag,
            String summary,
            String description,
            List<Parameter> parameters,
            RequestBody requestBody,
            ApiResponses responses
    ) {
        Operation operation = baseOperation(tag, summary, description, requestBody, responses)
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));

        if (parameters != null) {
            parameters.forEach(operation::addParametersItem);
        }

        return operation;
    }

    private Operation baseOperation(
            String tag,
            String summary,
            String description,
            RequestBody requestBody,
            ApiResponses responses
    ) {
        Operation operation = new Operation()
                .addTagsItem(tag)
                .summary(summary)
                .description(description)
                .responses(responses);

        if (requestBody != null) {
            operation.setRequestBody(requestBody);
        }

        return operation;
    }

    // ---------------------------------------------------------------------
    // Request/response helpers
    // ---------------------------------------------------------------------

    private RequestBody jsonBody(String schemaName) {
        return new RequestBody()
                .required(true)
                .content(new Content().addMediaType(
                        "application/json",
                        new MediaType().schema(ref(schemaName))
                ));
    }

    private ApiResponses ok(String description, String schemaName) {
        return new ApiResponses()
                .addApiResponse("200", jsonResponse(description, ref(schemaName)))
                .addApiResponse("401", new ApiResponse().description("Unauthorized"))
                .addApiResponse("403", new ApiResponse().description("Forbidden"))
                .addApiResponse("404", new ApiResponse().description("Not found"));
    }

    private ApiResponses created(String description, String schemaName) {
        return new ApiResponses()
                .addApiResponse("201", jsonResponse(description, ref(schemaName)))
                .addApiResponse("200", jsonResponse(description, ref(schemaName)))
                .addApiResponse("400", new ApiResponse().description("Bad request"))
                .addApiResponse("401", new ApiResponse().description("Unauthorized"))
                .addApiResponse("403", new ApiResponse().description("Forbidden"));
    }

    private ApiResponses okArray(String description, String schemaName) {
        Schema<?> arraySchema = new Schema<>().type("array");
        arraySchema.setItems(ref(schemaName));

        return new ApiResponses()
                .addApiResponse("200", jsonResponse(description, arraySchema))
                .addApiResponse("401", new ApiResponse().description("Unauthorized"))
                .addApiResponse("403", new ApiResponse().description("Forbidden"));
    }

    private ApiResponses okPrimitive(String description, String type, String format) {
        Schema<?> schema = new Schema<>().type(type).format(format);

        return new ApiResponses()
                .addApiResponse("200", jsonResponse(description, schema))
                .addApiResponse("401", new ApiResponse().description("Unauthorized"))
                .addApiResponse("403", new ApiResponse().description("Forbidden"));
    }

    private ApiResponses okNoBody(String description) {
        return new ApiResponses()
                .addApiResponse("200", new ApiResponse().description(description))
                .addApiResponse("401", new ApiResponse().description("Unauthorized"))
                .addApiResponse("403", new ApiResponse().description("Forbidden"));
    }

    private ApiResponses noContent(String description) {
        return new ApiResponses()
                .addApiResponse("204", new ApiResponse().description(description))
                .addApiResponse("200", new ApiResponse().description(description))
                .addApiResponse("401", new ApiResponse().description("Unauthorized"))
                .addApiResponse("403", new ApiResponse().description("Forbidden"));
    }

    private ApiResponse jsonResponse(String description, Schema<?> schema) {
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType(
                        "application/json",
                        new MediaType().schema(schema)
                ));
    }

    private Schema<?> ref(String schemaName) {
        return new Schema<>().$ref("#/components/schemas/" + schemaName);
    }

    // ---------------------------------------------------------------------
    // Parameter helpers
    // ---------------------------------------------------------------------

    private Parameter pathLong(String name, String description) {
        return new Parameter()
                .name(name)
                .in("path")
                .required(true)
                .description(description)
                .schema(new Schema<>().type("integer").format("int64"));
    }

    private Parameter pathString(String name, String description) {
        return new Parameter()
                .name(name)
                .in("path")
                .required(true)
                .description(description)
                .schema(new Schema<>().type("string"));
    }

    private Parameter roleQueryParam() {
        Schema<String> schema = new Schema<>();
        schema.setType("string");
        schema.setEnum(List.of("ADMIN", "AGENT", "CLIENT"));

        return new Parameter()
                .name("role")
                .in("query")
                .required(true)
                .description("User role")
                .schema(schema);
    }

    // ---------------------------------------------------------------------
    // Schema helpers
    // ---------------------------------------------------------------------

    private Schema<?> loginRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("email", str("admin@test.com"));
        props.put("password", str("123456"));

        return object(props, "email", "password");
    }

    private Schema<?> loginResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("email", str("admin@test.com"));
        props.put("role", str("ADMIN"));
        props.put("token", str("eyJhbGciOiJIUzI1NiJ9..."));
        props.put("tokenType", str("Bearer"));

        return object(props);
    }

    private Schema<?> clientRegisterRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("firstName", str("nassima"));
        props.put("lastName", str("test"));
        props.put("email", str("nassima@test.com"));
        props.put("password", str("123456"));
        props.put("phoneNumber", str("0611111111"));
        props.put("cin", str("AB123456"));

        return object(props, "firstName", "lastName", "email", "password", "phoneNumber", "cin");
    }

    private Schema<?> adminCreateUserRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("firstName", str("agent1"));
        props.put("lastName", str("test"));
        props.put("email", str("agent1.agent@test.com"));
        props.put("password", str("123456"));
        props.put("phoneNumber", str("0600000000"));
        props.put("role", str("AGENT"));
        props.put("cin", str("AB123456"));
        props.put("agentCode", str("AG-0001"));
        props.put("agencyId", integer(1));

        return object(props, "firstName", "lastName", "email", "password", "phoneNumber", "role");
    }

    private Schema<?> updateUserRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("firstName", str("nassima Updated"));
        props.put("lastName", str("Ait lfakir"));
        props.put("email", str("nassima.updated@test.com"));
        props.put("phoneNumber", str("0644444444"));
        props.put("status", bool(true));
        props.put("cin", str("CD987654"));
        props.put("agentCode", str("AG-0002"));
        props.put("agencyId", integer(1));

        return object(props);
    }
    // For simplicity, the agency response schema is defined here, but in a real application, it would be in its own file.
    private Schema<?> agencyResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("name", str("Agence Casablanca"));
        props.put("address", str("123 Rue Hassan II, Casablanca"));
        props.put("active", bool(true));
        props.put("dailyLimit", number(50000));
        return object(props);
    }
    private Schema<?> userResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("firstName", str("agent1"));
        props.put("lastName", str("test"));
        props.put("email", str("agent1.agent@test.com"));
        props.put("phoneNumber", str("0600000000"));
        props.put("role", str("AGENT"));
        props.put("status", bool(true));
        props.put("createdAt", dateTime("2026-06-01T10:00:00"));
        props.put("updatedAt", dateTime("2026-06-01T10:00:00"));

        return object(props);
    }

    private Schema<?> clientResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("firstName", str("nassima"));
        props.put("lastName", str("Ait lfakir"));
        props.put("email", str("nassima@test.com"));
        props.put("phoneNumber", str("0611111111"));
        props.put("role", str("CLIENT"));
        props.put("status", bool(true));
        props.put("cin", str("AB123456"));

        return object(props);
    }

    private Schema<?> agentResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(2));
        props.put("firstName", str("agent1"));
        props.put("lastName", str("test"));
        props.put("email", str("agent1.agent@test.com"));
        props.put("phoneNumber", str("0600000000"));
        props.put("role", str("AGENT"));
        props.put("status", bool(true));
        props.put("agentCode", str("AG-0001"));
        props.put("agencyId", integer(1));

        return object(props);
    }

    private Schema<?> currencyRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("code", str("EUR"));
        props.put("name", str("Euro"));
        props.put("active", bool(true));
        props.put("exchangeRate", number(10.8));

        return object(props, "code", "name", "active", "exchangeRate");
    }

    private Schema<?> currencyResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("code", str("EUR"));
        props.put("name", str("Euro"));
        props.put("active", bool(true));
        props.put("exchangeRate", number(10.8));

        return object(props);
    }

    private Schema<?> pricingGridRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("corridorId", integer(1));
        props.put("amountMin", number(0));
        props.put("amountMax", number(10000));
        props.put("fixedCost", number(20));
        props.put("percentageFee", number(2));
        props.put("agencyShare", number(5));

        return object(props, "corridorId", "amountMin", "amountMax", "fixedCost", "percentageFee", "agencyShare");
    }

    private Schema<?> pricingGridResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("corridorId", integer(1));
        props.put("amountMin", number(0));
        props.put("amountMax", number(10000));
        props.put("fixedCost", number(20));
        props.put("percentageFee", number(2));
        props.put("agencyShare", number(5));

        return object(props);
    }

    private Schema<?> cashRegisterRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("agentCode", str("AG-0001"));
        props.put("agencyId", integer(1));
        props.put("date", date("2026-06-01T10:00:00"));
        props.put("openingBalance", number(5000));
        props.put("closingBalance", number(0));
        props.put("closed", bool(false));

        return object(props, "agentCode", "agencyId", "date", "openingBalance", "closed");
    }

    private Schema<?> cashRegisterResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("agentCode", str("AG-0001"));
        props.put("agencyId", integer(1));
        props.put("date", date("2026-06-01T10:00:00"));
        props.put("openingBalance", number(5000));
        props.put("closingBalance", number(5000));
        props.put("closed", bool(false));

        return object(props);
    }

    private Schema<?> cashRegisterMovementRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("cashRegisterId", integer(1));
        props.put("amount", number(500));
        props.put("type", str("SENDING"));   // SENDING ou PAYOUT
        props.put("date", date("2026-06-01"));

        return object(props, "cashRegisterId", "amount", "type", "date");
    }

    private Schema<?> cashRegisterMovementResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("amount", number(500));
        props.put("type", str("SENDING"));
        props.put("date", date("2026-06-01"));

        return object(props);
    }

    private Schema date(String example) {
        return new Schema<>().type("string").format("date").example(example);
    }

    private Schema<?> transferRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("senderId", integer(1));
        props.put("beneficiaryId", integer(2));
        props.put("agentId", integer(3));
        props.put("sendingCurrencyId", integer(1));
        props.put("receivedCurrencyId", integer(1));
        props.put("pricingGridId", integer(1));
        props.put("sentAmount", number(1000));
        props.put("payoutMethod", str("CASH"));

        return object(props, "senderId", "beneficiaryId", "agentId", "sendingCurrencyId",
                "receivedCurrencyId", "pricingGridId", "sentAmount", "payoutMethod");
    }

    private Schema<?> transferResponseSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("id", integer(1));
        props.put("senderId", integer(1));
        props.put("beneficiaryId", integer(2));
        props.put("agentId", integer(3));
        props.put("sentAmount", number(1000));
        props.put("cost", number(40));
        props.put("receivedAmount", number(960));
        props.put("payoutCode", str("ABC12345"));
        props.put("payoutMethod", str("CASH"));
        props.put("status", str("PENDING"));

        return object(props);
    }

    private Schema<?> changePasswordRequestSchema() {
        Map<String, Schema> props = new LinkedHashMap<>();
        props.put("oldPassword", str("123456"));
        props.put("newPassword", str("newpass123"));
        props.put("confirmPassword", str("newpass123"));

        return object(props, "currentPassword", "newPassword", "confirmPassword");
    }

    private Schema<?> object(Map<String, Schema> properties, String... required) {
        Schema<Object> schema = new Schema<>();
        schema.setType("object");
        schema.setProperties(properties);

        if (required != null && required.length > 0) {
            schema.setRequired(List.of(required));
        }

        return schema;
    }

    private Schema str(String example) {
        return new Schema<>()
                .type("string")
                .example(example);
    }

    private Schema integer(Integer example) {
        return new Schema<>()
                .type("integer")
                .format("int64")
                .example(example);
    }

    private Schema number(double example) {
        return new Schema<>()
                .type("number")
                .format("double")
                .example(example);
    }

    private Schema bool(Boolean example) {
        return new Schema<>()
                .type("boolean")
                .example(example);
    }

    private Schema dateTime(String example) {
        return new Schema<>()
                .type("string")
                .format("date-time")
                .example(example);
    }

}