CorridorController API Documentation
--------------------

The CorridorController is a Spring controller designed to manage corridor entity within the Okhane Transfer system. It facilitates the management of this entity by exposing standard endpoints for creation, retrieval, and deletion.

Base Path : 
All endpoints in this controller are prefixed with: /api/corridors

API Endpoints Overview :

# Corridor API

| Method | Endpoint | Description | Request Body |
|----------|----------|----------|----------|
| POST | `/api/corridors` | Creates a new corridor between a source country and a destination country. | `CorridorRequestDTO` |
| GET | `/api/corridors/{id}` | Retrieves a specific corridor by its unique identifier. | N/A |
| GET | `/api/corridors` | Retrieves a list of all configured corridors. | N/A |
| DELETE | `/api/corridors/{id}` | Deletes a corridor identified by its unique identifier. | N/A |


Dependencies : 
This controller interacts with the CorridorService to handle all business logic, data validation, and persistence operations.