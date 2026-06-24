package com.mlops.resource;

import com.mlops.exception.LinkedWorkspaceNotFoundException;
import com.mlops.exception.ResourceNotFoundException;
import com.mlops.model.MachineLearningModel;
import com.mlops.model.MLWorkspace;
import com.mlops.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Part 3 & 4 - Model Resource.
 * Manages Machine Learning Models at /api/v1/models.
 * Implements a sub-resource locator for /api/v1/models/{modelId}/metrics.
 */
@Path("/models")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ModelResource {

    private final DataStore store = DataStore.getInstance();

    /**
     * GET /api/v1/models
     * Returns all models, with optional filtering by status query parameter.
     *
     * Example: GET /api/v1/models?status=DEPLOYED
     *
     * URL encoding: clients must percent-encode special characters in query params.
     * E.g., "Scikit Learn & Tools" → "Scikit%20Learn%20%26%20Tools"
     * This is required because spaces and & have special meaning in URLs.
     */
    @GET
    public Response getAllModels(@QueryParam("status") String status) {
        Collection<MachineLearningModel> all = store.getAllModels();

        if (status != null && !status.isBlank()) {
            String normalised = status.toUpperCase();
            all = all.stream()
                    .filter(m -> normalised.equals(m.getStatus()))
                    .collect(Collectors.toList());
        }

        return Response.ok(all).build();
    }

    /**
     * GET /api/v1/models/{modelId}
     * Returns a specific model by ID.
     */
    @GET
    @Path("/{modelId}")
    public Response getModel(@PathParam("modelId") String modelId) {
        MachineLearningModel model = store.getModel(modelId);
        if (model == null) {
            throw new ResourceNotFoundException("MachineLearningModel", modelId);
        }
        return Response.ok(model).build();
    }

    /**
     * POST /api/v1/models
     * Registers a new model.
     *
     * Validates that the referenced workspaceId actually exists.
     * The server generates the unique model ID (UUID-based) —
     * this prevents client-side ID injection attacks and ensures
     * global uniqueness and namespace control.
     *
     * Throws LinkedWorkspaceNotFoundException (→ 422) if workspaceId is invalid.
     */
    @POST
    public Response createModel(MachineLearningModel model) {
        if (model == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Request body is required.\"}")
                    .build();
        }

        // Dependency validation: workspace must exist
        if (model.getWorkspaceId() == null || model.getWorkspaceId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"workspaceId is required.\"}")
                    .build();
        }

        if (!store.workspaceExists(model.getWorkspaceId())) {
            throw new LinkedWorkspaceNotFoundException(model.getWorkspaceId());
        }

        // Server generates ID — prevents client-side injection
        String generatedId = "MOD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        model.setId(generatedId);

        // Default status to TRAINING if not provided
        if (model.getStatus() == null || model.getStatus().isBlank()) {
            model.setStatus("TRAINING");
        }

        store.saveModel(model);

        // Link the model to its workspace
        MLWorkspace ws = store.getWorkspace(model.getWorkspaceId());
        if (ws != null) {
            ws.addModelId(generatedId);
            store.saveWorkspace(ws);
        }

        return Response.status(Response.Status.CREATED).entity(model).build();
    }

    /**
     * DELETE /api/v1/models/{modelId}
     * Deletes a model and removes it from its parent workspace's model list.
     */
    @DELETE
    @Path("/{modelId}")
    public Response deleteModel(@PathParam("modelId") String modelId) {
        MachineLearningModel model = store.getModel(modelId);
        if (model == null) {
            throw new ResourceNotFoundException("MachineLearningModel", modelId);
        }

        // Remove from parent workspace
        MLWorkspace ws = store.getWorkspace(model.getWorkspaceId());
        if (ws != null) {
            ws.removeModelId(modelId);
            store.saveWorkspace(ws);
        }

        store.deleteModel(modelId);
        return Response.noContent().build();
    }

    /**
     * Sub-resource locator: /api/v1/models/{modelId}/metrics
     *
     * JAX-RS invokes this method to get the sub-resource instance, then dispatches
     * the request to the appropriate method on EvaluationMetricResource.
     * This keeps concerns separated and enables the deep nesting pattern.
     */
    @Path("/{modelId}/metrics")
    public EvaluationMetricResource getMetricResource(@PathParam("modelId") String modelId) {
        return new EvaluationMetricResource(modelId);
    }
}
