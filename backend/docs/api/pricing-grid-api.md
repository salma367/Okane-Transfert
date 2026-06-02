PricingGridController API Documentation
--------------------

The PricingGridController is a Spring controller responsible for managing pricing grid entity. It provides standard CRUD (Create, Read, Update, Delete) operations via HTTP endpoints.

Base Path : 
All endpoints in this controller are prefixed with: /api/pricing-grids

API Endpoints Overview : 

| Method | Endpoint | Description | Request Body |
|----------|----------|----------|----------|
| POST | `/api/pricing-grids` | Creates a new pricing grid. | `PricingGridRequestDTO` |
| GET | `/api/pricing-grids/{id}` | Retrieves a specific pricing grid by ID. | N/A |
| GET | `/api/pricing-grids` | Retrieves all pricing grids. | N/A |
| PUT | `/api/pricing-grids/{id}` | Updates an existing pricing grid by ID. | `PricingGridRequestDTO` |
| DELETE | `/api/pricing-grids/{id}` | Deletes a specific pricing grid by ID. | N/A |

Dependencies :
This controller relies on the PricingGridService for business logic execution and data persistence coordination.