package com.mlops.exception;

/**
 * Thrown when a model references a workspaceId that does not exist.
 * Mapped to HTTP 422 Unprocessable Entity by LinkedWorkspaceNotFoundExceptionMapper.
 */
public class LinkedWorkspaceNotFoundException extends RuntimeException {

    private final String workspaceId;

    public LinkedWorkspaceNotFoundException(String workspaceId) {
        super(String.format(
                "The referenced workspace with id '%s' does not exist. " +
                "Please provide a valid workspaceId when registering a model.",
                workspaceId));
        this.workspaceId = workspaceId;
    }

    public String getWorkspaceId() { return workspaceId; }
}
