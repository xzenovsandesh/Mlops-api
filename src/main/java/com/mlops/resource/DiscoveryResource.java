package com.mlops.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

/**
 * Part 1 - Discovery Endpoint.
 * Serves API metadata at GET /api/v1.
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    @GET
    public Response discover() {
        Map<String, Object> discovery = new HashMap<>();
        discovery.put("api", "MLOps Pipeline Management API");
        discovery.put("version", "1.0.0");
        discovery.put("description",
                "RESTful API for managing ML Workspaces and Machine Learning Models in a cloud-native MLOps environment.");

        Map<String, String> contact = new HashMap<>();
        contact.put("team", "AI Research Lab - Backend Architecture");
        contact.put("email", "mlops-admin@ailab.example.com");
        contact.put("documentation", "https://github.com/your-username/mlops-api/blob/main/README.md");
        discovery.put("contact", contact);

        Map<String, String> resources = new HashMap<>();
        resources.put("workspaces", "/api/v1/workspaces");
        resources.put("models", "/api/v1/models");
        resources.put("metrics_example", "/api/v1/models/{modelId}/metrics");
        discovery.put("resources", resources);

        Map<String, String> links = new HashMap<>();
        links.put("self", "/api/v1");
        links.put("workspaces", "/api/v1/workspaces");
        links.put("models", "/api/v1/models");
        discovery.put("_links", links);

        return Response.ok(discovery).build();
    }
}
