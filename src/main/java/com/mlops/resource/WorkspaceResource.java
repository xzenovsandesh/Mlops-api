package com.mlops.resource;

import com.mlops.exception.ResourceNotFoundException;
import com.mlops.exception.WorkspaceNotEmptyException;
import com.mlops.model.MLWorkspace;
import com.mlops.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collection;
import java.util.UUID;

/**
 * Part 2 - Workspace Resource.
 * Manages ML Workspaces at /api/v1/workspaces.
 *
 * @ApplicationPath annotation is set at class level so all methods inherit
 * @Produces(MediaType.APPLICATION_JSON). Individual methods can override this
 * by placing their own @Produces annotation — for instance, a method that
 * returns plain text or XML could override just that method without touching others.
 */
@Path("/workspaces")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WorkspaceResource {

    private final DataStore store = DataStore.getInstance();

    /**
     * GET /api/v1/workspaces
     * Returns all ML workspaces.
     *
     * Cache-Control headers (max-age=60) tell clients/proxies they may cache the response
     * for 60 seconds, reducing repeated server hits for mostly-static workspace lists.
     */
    @GET
    public Response getAllWorkspaces() {
        Collection<MLWorkspace> all = store.getAllWorkspaces();
        return Response.ok(all)
                .header("Cache-Control", "max-age=60, must-revalidate")
                .build();
    }

    /**
     * GET /api/v1/workspaces/{workspaceId}
     * Returns a specific workspace by ID.
     */
    @GET
    @Path("/{workspaceId}")
    public Response getWorkspace(@PathParam("workspaceId") String workspaceId) {
        MLWorkspace ws = store.getWorkspace(workspaceId);
        if (ws == null) {
            throw new ResourceNotFoundException("MLWorkspace", workspaceId);
        }
        return Response.ok(ws).build();
    }

    /**
     * POST /api/v1/workspaces
     * Creates a new workspace. The server generates the unique ID.
     */
    @POST
    public Response createWorkspace(MLWorkspace workspace) {
        if (workspace == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Request body is required.\"}")
                    .build();
        }
        // Server generates ID — prevents client-side ID injection
        String generatedId = "WS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        workspace.setId(generatedId);
        store.saveWorkspace(workspace);

        return Response.status(Response.Status.CREATED)
                .entity(workspace)
                .build();
    }

    /**
     * DELETE /api/v1/workspaces/{workspaceId}
     * Deletes a workspace ONLY if it has no models assigned.
     * Business rule: prevents orphaned model data.
     */
    @DELETE
    @Path("/{workspaceId}")
    public Response deleteWorkspace(@PathParam("workspaceId") String workspaceId) {
        MLWorkspace ws = store.getWorkspace(workspaceId);
        if (ws == null) {
            throw new ResourceNotFoundException("MLWorkspace", workspaceId);
        }

        // Business Logic Constraint: Cannot delete a workspace with models
        if (ws.getModelIds() != null && !ws.getModelIds().isEmpty()) {
            throw new WorkspaceNotEmptyException(workspaceId, ws.getModelIds().size());
        }

        store.deleteWorkspace(workspaceId);
        return Response.noContent().build(); // 204 No Content on success
    }

    /**
     * HEAD /api/v1/workspaces/{workspaceId}
     * Checks existence of a workspace without downloading the full body.
     * Clients use HEAD to save bandwidth when they only need to verify existence.
     */
    @HEAD
    @Path("/{workspaceId}")
    public Response headWorkspace(@PathParam("workspaceId") String workspaceId) {
        MLWorkspace ws = store.getWorkspace(workspaceId);
        if (ws == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok().build();
    }
}
