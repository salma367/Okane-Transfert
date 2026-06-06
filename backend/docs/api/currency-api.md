CurrencyController API Documentation
--------------------

The CurrencyController is a Spring controller responsible for managing currency entity within the Okhane Transfer system. It provides a complete set of CRUD (Create, Read, Update, Delete) operations to maintain currency data.

Base Path : 
All endpoints in this controller are prefixed with: /api/currencies

API Endpoints Overview : 

# Currency API

| Method | Endpoint | Description | Request Body |
|----------|----------|----------|----------|
| POST | `/api/currencies` | Creates a new currency. | `CurrencyRequestDTO` |
| GET | `/api/currencies/{id}` | Retrieves a specific currency by its unique identifier. | N/A |
| GET | `/api/currencies` | Retrieves a list of all configured currencies. | N/A |
| PUT | `/api/currencies/{id}` | Updates an existing currency by its unique identifier. | `CurrencyRequestDTO` |
| DELETE | `/api/currencies/{id}` | Deletes a specific currency by its unique identifier. | N/A |


Dependencies : 
This controller interacts with the CurrencyService to handle all business logic, data validation, and persistence operations.