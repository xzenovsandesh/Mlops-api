package com.mlops.exception;

/**
 * Thrown when attempting to delete a Workspace that still contains Models.
 * Mapped to HTTP 409 Conflict by WorkspaceNotEmptyExceptionMapper.
 */
public class WorkspaceNotEmptyException extends RuntimeException {

    private final String workspaceId;

    public WorkspaceNotEmptyException(String workspaceId, int modelCount) {
        super(String.format(
                "Workspace '%s' cannot be deleted because it still contains %d model(s). " +
                "Remove or reassign all models before deleting the workspace.",
                workspaceId, modelCount));
        this.workspaceId = workspaceId;
    }

    public String getWorkspaceId() { return workspaceId; }
}
