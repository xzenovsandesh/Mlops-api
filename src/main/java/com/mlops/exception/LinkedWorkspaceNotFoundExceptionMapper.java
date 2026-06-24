package com.mlops.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;

/**
 * Maps LinkedWorkspaceNotFoundException → HTTP 422 Unprocessable Entity.
 */
@Provider
public class LinkedWorkspaceNotFoundExceptionMapper
        implements ExceptionMapper<LinkedWorkspaceNotFoundException> {

    @Override
    public Response toResponse(LinkedWorkspaceNotFoundException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", 422);
        error.put("error", "Unprocessable Entity");
        error.put("message", ex.getMessage());
        error.put("invalidWorkspaceId", ex.getWorkspaceId());
        error.put("hint", "Retrieve the list of workspaces via GET /api/v1/workspaces to find a valid workspaceId.");

        return Response.status(422)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
