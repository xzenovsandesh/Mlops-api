package com.mlops;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * JAX-RS Application entry point.
 * Sets the versioned base path for the entire API.
 */
@ApplicationPath("/api/v1")
public class MLOpsApplication extends Application {
    // Jersey auto-discovers all resources, providers and filters
    // via package scanning configured in Main.java
}
