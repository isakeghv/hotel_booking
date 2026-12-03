package com.example.notificationserviceproject.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves the Springwolf UI (Kafka documentation) under /notification/springwolf,
 * so it is reachable through the gateway, which only routes the notification-service's
 * documentation under /notification to this service.
 *
 * <p>The UI files are always packaged at /springwolf, so they are mapped here.
 * The documentation itself (/notification/springwolf/docs) is moved with
 * {@code springwolf.path.base} in application.properties. The UI finds it
 * relative to its own address.
 */
@Configuration
public class SpringwolfConfig implements WebMvcConfigurer {

    private static final String UI_PATH_PATTERN = "/notification/springwolf/**";
    private static final String UI_FILES_LOCATION = "classpath:/META-INF/resources/springwolf/";

    /**
     * Maps the Springwolf UI's files to /notification/springwolf.
     *
     * @param registry where the resource handlers are registered
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(UI_PATH_PATTERN)
                .addResourceLocations(UI_FILES_LOCATION);
    }
}
