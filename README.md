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

### Part 1: Service Architecture & Setup

**Q: Explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton?**

So by default, JAX-RS creates a brand new instance of a resource class for every single incoming request. It's not a singleton unless you explicitly tell it to be. This means any data you store inside the resource class just disappears after the request is done — which is kind of a problem if you need data to stick around.

To handle this, the project uses a `DataStore` class that follows the singleton pattern. There's only one instance of it, accessed through `getInstance()`, and all the resource classes share that same object. So rooms, sensors, readings — all of it stays alive across requests because it's not tied to the resource class lifecycle.

It also means multiple clients hitting the API at the same time all read from and write to the same data, which keeps things consistent.

---

**Q: Why is HATEOAS considered a hallmark of advanced RESTful design? How does it benefit client developers compared to static documentation?**

HATEOAS basically means the API tells the client what it can do next, right inside the response. Instead of a client having to memorize every endpoint from some documentation, the API just includes links to available actions or related resources.

In this project, the discovery endpoint returns links like where to find rooms or sensors. So a client can just start at the root and figure out the rest from there.

The big advantage over static docs is that if something changes — like an endpoint URL gets updated — clients that follow links still work fine. With static docs, you'd have to update both the API and the documentation and hope every developer re-reads it. It basically makes the API self-describing, which is pretty neat.

---

### Part 2: Room Management

**Q: What are the implications of returning only IDs versus full room objects when listing rooms?**

Returning just IDs keeps the response really small, which is good for bandwidth. But the downside is the client then has to make a separate request for each ID to actually get useful information — this is the classic N+1 problem and it can get slow fast.

Returning full room objects is more practical most of the time since you get everything in one go. In this project the room objects are pretty lightweight anyway, so there's no real reason to hold back the full data. It just makes things simpler for whoever's consuming the API.

---

**Q: Is the DELETE operation idempotent in your implementation?**

Yeah, DELETE is idempotent. The idea is that no matter how many times you send the same delete request, the end result is the same — the room is gone.

First time you call it, the room gets deleted. If you somehow send it again, you'll probably get a 404 since the room doesn't exist anymore. But the server state didn't change between the first and second call — the room was already deleted. So technically it is idempotent even if the response code differs.

---

### Part 3: Sensor Operations & Linking

**Q: What happens if a client sends text/plain or application/xml when the method uses @Consumes(APPLICATION_JSON)?**

JAX-RS checks the `Content-Type` header before it even lets the request reach the method. So if a method says `@Consumes(MediaType.APPLICATION_JSON)` and the client sends `text/plain` or `application/xml`, JAX-RS just rejects it right there and sends back a **415 Unsupported Media Type**.

Nothing in the application logic runs. It's a built-in check which is actually pretty useful because it stops garbage input from even getting close to your code.

---

**Q: Why is @QueryParam better than putting the filter in the URL path?**

Filters are optional — they don't identify a specific resource, they narrow down a collection. So putting them in the path doesn't really make semantic sense.

Using `@QueryParam` is the cleaner approach:

```http
GET /sensors?type=CO2
```

That clearly reads as "give me all sensors, filtered by type." And if you want multiple filters, you just chain them:

```http
/sensors?type=CO2&status=ACTIVE
```

If you tried doing that with path params it'd get messy really quickly. Query params are just more flexible and better suited for filtering use cases.

---

### Part 4: Deep Nesting with Sub-Resources

**Q: What are the benefits of the Sub-Resource Locator pattern?**

The main thing is it keeps the code organized and not all crammed into one giant class. In this project, sensor readings are managed through their own separate resource instead of piling that logic into the sensor class.

This means each class has a clear responsibility. It's also easier to maintain — if something about readings changes, you only touch the readings resource. And you can do validation at the parent level, like confirming the sensor actually exists before passing the request down to the readings resource. Pretty clean way to structure things.

---

### Part 5: Error Handling, Exception Mapping & Logging

**Q: Why is 422 more accurate than 404 for a missing reference in a JSON payload?**

404 means the resource wasn't found at the URL — like the endpoint doesn't exist. But in this case, the endpoint is fine. The problem is that the data inside the request body is referencing something that doesn't exist, like a `roomId` that was never created.

That's a validation failure, not a routing failure. 422 Unprocessable Entity is specifically meant for situations where the request is structurally fine but the content can't be processed. So it's just a more accurate and honest status code for this scenario.

---

**Q: What are the security risks of exposing Java stack traces?**

Stack traces are basically a map of your application's internals. They can show things like:

- Class and package names
- What framework or library versions you're using
- File paths on the server
- The exact flow of execution
- Database-related class names or queries

If someone with bad intentions gets that information, they can start figuring out what vulnerabilities might exist in your specific setup. It's way more information than they should ever have.

The right approach is to log the full details internally where only your team can see them, and just send the client a generic error message like "something went wrong."

---

**Q: Why use JAX-RS filters for logging instead of putting Logger.info() in every method?**

Because writing `Logger.info()` in every single method is repetitive and messy. You'd end up with the same boilerplate spread across dozens of methods, and if you ever need to change how logging works you'd have to update it everywhere.

Logging is a cross-cutting concern — it applies to all requests regardless of what they're doing. Filters handle that centrally, so one filter logs every incoming request and another logs every response. The resource classes themselves stay clean and focused on actual business logic. It's just a much better separation of concerns.
