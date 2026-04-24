package com.smartcampus.resources;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response discover() {
        Map<String, Object> discovery = new HashMap<>();

        discovery.put("name", "Smart Campus Sensor & Room Management API");
        discovery.put("version", "1.0.0");
        discovery.put("description", "RESTful API for managing campus rooms and IoT sensors.");
        discovery.put("contact", "admin@smartcampus.westminster.ac.uk");

        Map<String, String> links = new HashMap<>();
        links.put("rooms",    "/api/v1/rooms");
        links.put("sensors",  "/api/v1/sensors");
        links.put("self",     "/api/v1");
        discovery.put("links", links);

        Map<String, String> resources = new HashMap<>();
        resources.put("rooms",   "Manage campus rooms (create, list, fetch, delete).");
        resources.put("sensors", "Manage IoT sensors (create, list, filter by type, readings).");
        discovery.put("resources", resources);

        discovery.put("timestamp", System.currentTimeMillis());

        return Response.ok(discovery).build();
    }
}
