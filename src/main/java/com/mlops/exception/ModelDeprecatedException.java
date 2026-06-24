package com.mlops.exception;

/**
 * Thrown when attempting to post metrics to a DEPRECATED model.
 * Mapped to HTTP 403 Forbidden by ModelDeprecatedExceptionMapper.
 */
public class ModelDeprecatedException extends RuntimeException {

    private final String modelId;

    public ModelDeprecatedException(String modelId) {
        super(String.format(
                "Model '%s' is DEPRECATED and no longer accepts new evaluation metrics. " +
                "Only TRAINING or DEPLOYED models can receive metric updates.",
                modelId));
        this.modelId = modelId;
    }

    public String getModelId() { return modelId; }
}
