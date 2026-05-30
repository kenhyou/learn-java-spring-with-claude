package com.example.taskmanager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The health-check endpoint introduced in Lesson 0.
 */
@RestController
public class HelloController {

    @GetMapping("/")
    public String home() {
        return "Task Manager is running 🚀";
    }
}
