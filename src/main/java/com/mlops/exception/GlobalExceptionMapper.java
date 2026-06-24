package com.mlops.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Global safety-net ExceptionMapper.
 * Catches ALL unhandled Throwables (NullPointerException, IndexOutOfBoundsException, etc.)
 * and returns a clean HTTP 500 response — ensuring no raw stack traces are ever leaked.
 *
 * JAX-RS resolution order: specific mappers are always chosen first; this mapper
 * only fires when no more-specific mapper is registered for the thrown type.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        // Log the full stack trace server-side for observability
        LOGGER.log(Level.SEVERE, "Unhandled exception intercepted by GlobalExceptionMapper", ex);

        Map<String, Object> error = new HashMap<>();
        error.put("status", 500);
        error.put("error", "Internal Server Error");
        error.put("message", "An unexpected server error occurred. Please contact the API administrator.");
        error.put("exceptionType", ex.getClass().getSimpleName());

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
