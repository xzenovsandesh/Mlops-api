package com.mlops.store;

import com.mlops.model.EvaluationMetric;
import com.mlops.model.MLWorkspace;
import com.mlops.model.MachineLearningModel;

import java.util.*;

/**
 * Singleton in-memory data store.
 * Uses HashMap and ArrayList as required — NO database technology.
 * Pre-populated with sample data for demonstration purposes.
 */
public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    // Primary data structures
    private final Map<String, MLWorkspace> workspaces = new HashMap<>();
    private final Map<String, MachineLearningModel> models = new HashMap<>();
    // Key: modelId -> List of EvaluationMetrics
    private final Map<String, List<EvaluationMetric>> metrics = new HashMap<>();

    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    // -------------------------------------------------------------------------
    // Workspace operations
    // -------------------------------------------------------------------------

    public Collection<MLWorkspace> getAllWorkspaces() {
        return workspaces.values();
    }

    public MLWorkspace getWorkspace(String id) {
        return workspaces.get(id);
    }

    public void saveWorkspace(MLWorkspace workspace) {
        workspaces.put(workspace.getId(), workspace);
    }

    public boolean deleteWorkspace(String id) {
        return workspaces.remove(id) != null;
    }

    public boolean workspaceExists(String id) {
        return workspaces.containsKey(id);
    }

    // -------------------------------------------------------------------------
    // Model operations
    // -------------------------------------------------------------------------

    public Collection<MachineLearningModel> getAllModels() {
        return models.values();
    }

    public MachineLearningModel getModel(String id) {
        return models.get(id);
    }

    public void saveModel(MachineLearningModel model) {
        models.put(model.getId(), model);
        // Initialise metrics list for this model if absent
        metrics.putIfAbsent(model.getId(), new ArrayList<>());
    }

    public boolean deleteModel(String id) {
        metrics.remove(id);
        return models.remove(id) != null;
    }

    public boolean modelExists(String id) {
        return models.containsKey(id);
    }

    // -------------------------------------------------------------------------
    // EvaluationMetric operations
    // -------------------------------------------------------------------------

    public List<EvaluationMetric> getMetricsForModel(String modelId) {
        return metrics.getOrDefault(modelId, new ArrayList<>());
    }

    public void addMetric(String modelId, EvaluationMetric metric) {
        metrics.computeIfAbsent(modelId, k -> new ArrayList<>()).add(metric);
    }

    // -------------------------------------------------------------------------
    // Seed data
    // -------------------------------------------------------------------------

    private void seedData() {
        // Workspaces
        MLWorkspace ws1 = new MLWorkspace("WS-VISION-01", "Computer Vision Lab", 500);
        MLWorkspace ws2 = new MLWorkspace("WS-NLP-02", "Natural Language Processing Team", 300);
        MLWorkspace ws3 = new MLWorkspace("WS-EMPTY-03", "Empty Research Workspace", 100);
        workspaces.put(ws1.getId(), ws1);
        workspaces.put(ws2.getId(), ws2);
        workspaces.put(ws3.getId(), ws3);

        // Models
        MachineLearningModel m1 = new MachineLearningModel(
                "MOD-0001", "TensorFlow", "DEPLOYED", 0.94, "WS-VISION-01");
        MachineLearningModel m2 = new MachineLearningModel(
                "MOD-0002", "PyTorch", "TRAINING", 0.78, "WS-VISION-01");
        MachineLearningModel m3 = new MachineLearningModel(
                "MOD-0003", "Scikit-Learn", "DEPRECATED", 0.65, "WS-NLP-02");
        MachineLearningModel m4 = new MachineLearningModel(
                "MOD-0004", "PyTorch", "DEPLOYED", 0.91, "WS-NLP-02");

        models.put(m1.getId(), m1);
        models.put(m2.getId(), m2);
        models.put(m3.getId(), m3);
        models.put(m4.getId(), m4);

        ws1.addModelId("MOD-0001");
        ws1.addModelId("MOD-0002");
        ws2.addModelId("MOD-0003");
        ws2.addModelId("MOD-0004");

        // Seed some evaluation metrics
        metrics.put("MOD-0001", new ArrayList<>(Arrays.asList(
                new EvaluationMetric(UUID.randomUUID().toString(), System.currentTimeMillis() - 86400000L, 0.90),
                new EvaluationMetric(UUID.randomUUID().toString(), System.currentTimeMillis() - 43200000L, 0.94)
        )));
        metrics.put("MOD-0002", new ArrayList<>());
        metrics.put("MOD-0003", new ArrayList<>(Arrays.asList(
                new EvaluationMetric(UUID.randomUUID().toString(), System.currentTimeMillis() - 172800000L, 0.65)
        )));
        metrics.put("MOD-0004", new ArrayList<>());
    }
}
