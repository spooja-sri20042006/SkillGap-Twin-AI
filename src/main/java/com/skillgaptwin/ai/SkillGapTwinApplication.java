package com.skillgaptwin.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for SkillGap Twin AI.
 *
 * Single Spring Boot monolithic application serving both the static HTML/CSS/JS
 * frontend and REST APIs under one configurable port (default: 8090).
 */
@SpringBootApplication
public class SkillGapTwinApplication {

    public static void main(String[] args) {
        SpringApplication.run(SkillGapTwinApplication.class, args);
    }
}
