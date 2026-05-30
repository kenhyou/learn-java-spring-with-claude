package com.example.taskmanager.controller;

import com.example.taskmanager.config.AppProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The health-check endpoint. Its message is now configurable via taskmanager.banner.
 */
@RestController
public class HelloController {

    private final AppProperties props;

    public HelloController(AppProperties props) {
        this.props = props;
    }

    @GetMapping("/")
    public String home() {
        return props.banner();
    }
}
