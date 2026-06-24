package com.mlops.filter;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * API Observability Filter.
 *
 * Implements both ContainerRequestFilter and ContainerResponseFilter to log
 * every incoming request and outgoing response.
 *
 * Valuable metadata extracted for debugging:
 *   - ContainerRequestContext  → getUriInfo().getRequestUri() : full URI including query params
 *   - ContainerRequestContext  → getMethod()                  : HTTP verb (GET, POST, DELETE, etc.)
 *   - ContainerRequestContext  → getHeaders()                 : all request headers (e.g. Content-Type, Accept)
 *   - ContainerResponseContext → getStatus()                  : HTTP response status code
 *   - ContainerResponseContext → getHeaders()                 : response headers (e.g. Content-Type, Location)
 */
@Provider
public class ApiLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(ApiLoggingFilter.class.getName());

    // ThreadLocal stores the request start time so we can compute latency in the response phase
    private static final ThreadLocal<Long> requestStartTime = new ThreadLocal<>();

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // Record start time for latency calculation
        requestStartTime.set(System.currentTimeMillis());

        String method = requestContext.getMethod();
        String uri    = requestContext.getUriInfo().getRequestUri().toString();
        String accept = requestContext.getHeaderString("Accept");
        String contentType = requestContext.getHeaderString("Content-Type");

        LOGGER.info(String.format(
                "[REQUEST]  %s %s | Accept: %s | Content-Type: %s",
                method, uri, accept, contentType));
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {

        int statusCode   = responseContext.getStatus();
        String method    = requestContext.getMethod();
        String uri       = requestContext.getUriInfo().getRequestUri().toString();
        String mediaType = responseContext.getMediaType() != null
                ? responseContext.getMediaType().toString() : "N/A";

        long latencyMs = 0;
        Long start = requestStartTime.get();
        if (start != null) {
            latencyMs = System.currentTimeMillis() - start;
            requestStartTime.remove(); // Prevent ThreadLocal leak
        }

        LOGGER.info(String.format(
                "[RESPONSE] %s %s | Status: %d | Content-Type: %s | Latency: %dms",
                method, uri, statusCode, mediaType, latencyMs));
    }
}
