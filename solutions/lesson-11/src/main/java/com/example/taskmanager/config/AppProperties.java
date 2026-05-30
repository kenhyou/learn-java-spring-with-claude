package com.example.taskmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Type-safe binding of the "taskmanager.*" properties. Values come from
 * application.properties, profiles, or environment variables.
 */
@ConfigurationProperties(prefix = "taskmanager")
public record AppProperties(
        int defaultPageSize,
        int maxTitleLength,
        String banner
) {
}
