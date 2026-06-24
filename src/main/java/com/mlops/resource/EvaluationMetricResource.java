package com.mlops.resource;

import com.mlops.exception.ModelDeprecatedException;
import com.mlops.exception.ResourceNotFoundException;
import com.mlops.model.EvaluationMetric;
import com.mlops.model.MachineLearningModel;
import com.mlops.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.UUID;

/**
 * Part 4 - EvaluationMetric Sub-Resource.
 * Manages evaluation metrics for a specific model.
 * Accessed via the sub-resource locator in ModelResource.
 *
 * Path context: /api/v1/models/{modelId}/metrics
 *
 * @Produces at class level means ALL methods return JSON by default.
 * A method can override this by placing its own @Produces — e.g.,
 *   @Produces(MediaType.TEXT_PLAIN) if you wanted to return a CSV summary.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EvaluationMetricResource {

    private final String modelId;
    private final DataStore store = DataStore.getInstance();

    public EvaluationMetricResource(String modelId) {
        this.modelId = modelId;
    }

    /**
     * GET /api/v1/models/{modelId}/metrics
     * Returns the full evaluation history for the specified model.
     */
    @GET
    public Response getMetrics() {
        // Validate the parent model exists
        MachineLearningModel model = store.getModel(modelId);
        if (model == null) {
            throw new ResourceNotFoundException("MachineLearningModel", modelId);
        }

        List<EvaluationMetric> metricList = store.getMetricsForModel(modelId);
        return Response.ok(metricList).build();
    }

    /**
     * POST /api/v1/models/{modelId}/metrics
     * Appends a new evaluation metric record for the model.
     *
     * Side effect: Updates latestAccuracy on the parent model to ensure
     * data consistency across the API.
     *
     * Throws ModelDeprecatedException (→ 403) if the model is DEPRECATED.
     */
    @POST
    public Response addMetric(EvaluationMetric metric) {
        // Validate parent model exists
        MachineLearningModel model = store.getModel(modelId);
        if (model == null) {
            throw new ResourceNotFoundException("MachineLearningModel", modelId);
        }

        // State constraint: DEPRECATED models cannot accept new metrics
        if ("DEPRECATED".equalsIgnoreCase(model.getStatus())) {
            throw new ModelDeprecatedException(modelId);
        }

        if (metric == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Request body with accuracyScore is required.\"}")
                    .build();
        }

        // Server generates ID and timestamp
        metric.setId(UUID.randomUUID().toString());
        metric.setTimestamp(System.currentTimeMillis());

        // Persist the metric
        store.addMetric(modelId, metric);

        // Side effect: update the model's latestAccuracy field
        model.setLatestAccuracy(metric.getAccuracyScore());
        store.saveModel(model);

        return Response.status(Response.Status.CREATED)
                .entity(metric)
                .build();
    }
}
