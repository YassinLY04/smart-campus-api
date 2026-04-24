```md

```


# Smart Campus Sensor & Room Management API

This project is a REST API built using Java, JAX-RS (Jersey), Maven, and Grizzly server.

It is used to manage campus rooms, sensors, and sensor readings.

## Project Overview

The API follows REST principles and uses JSON for requests and responses.

Main resources:

* Rooms
* Sensors
* Sensor Readings

Base URL:

[http://localhost:8080/api/v1](http://localhost:8080/api/v1)

## Technologies Used

* Java 11
* Maven
* Jersey (JAX-RS)
* Grizzly HTTP Server
* Jackson JSON

## Features

* Create, view, and delete rooms
* Create and view sensors
* Filter sensors by type
* Add sensor readings
* View reading history
* Automatically update latest sensor value
* JSON error responses

## API Endpoints

### Discovery

GET /api/v1

### Rooms

GET /rooms
GET /rooms/{roomId}
POST /rooms
DELETE /rooms/{roomId}

### Sensors

GET /sensors
GET /sensors?type=CO2
POST /sensors

### Readings

GET /sensors/{sensorId}/readings
POST /sensors/{sensorId}/readings

## How to Build and Run

Build project:

```bash
mvn clean package
```

Run project:

```bash
java -jar target/smart-campus-api-1.0.0.jar
```

Open API:

[http://localhost:8080/api/v1](http://localhost:8080/api/v1)

## Sample curl Commands

Discovery:

```bash
curl http://localhost:8080/api/v1
```

Get all rooms:

```bash
curl http://localhost:8080/api/v1/rooms
```

Create room:

```bash
curl -X POST http://localhost:8080/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id":"ENG-202","name":"Engineering Lab","capacity":25}'
```

Create sensor:

```bash
curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id":"TEMP-002","type":"Temperature","status":"ACTIVE","currentValue":21.5,"roomId":"ENG-202"}'
```

Filter sensors:

```bash
curl "http://localhost:8080/api/v1/sensors?type=CO2"
```

Add reading:

```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d '{"value":24.3}'
```

Get reading history:

```bash
curl http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

## Error Handling

404 Not Found
409 Conflict
422 Unprocessable Entity
403 Forbidden
500 Internal Server Error

## Report Answers

### Resource Lifecycle

JAX-RS usually creates a new resource object for each request. Shared data should not be stored inside resource classes. This project uses a singleton DataStore so all requests use the same data.

### HATEOAS

HATEOAS means responses include useful links. This helps clients find other endpoints more easily.

### IDs vs Full Objects

Returning only IDs uses less bandwidth. Returning full objects is easier for clients because fewer extra requests are needed.

### DELETE Idempotent

DELETE is idempotent because sending the same request many times gives the same final result. Once deleted, it stays deleted.

### Consumes JSON

If the client sends XML or plain text instead of JSON, the API returns HTTP 415 Unsupported Media Type.

### QueryParam vs Path

Query parameters are better for filtering because they are optional and made for searching collections.

### Sub-Resource Locator

Using a separate reading resource keeps the code clean and easier to manage.

### Why 422

422 is better than 404 because the URL exists, but the JSON contains a roomId that does not exist.

### Stack Trace Risk

Stack traces may expose file paths, package names, classes, and internal logic. This can help attackers.
