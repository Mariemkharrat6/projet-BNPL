package com.bnpl.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;

import java.util.HashSet;
import java.util.Set;

@ApplicationPath("/api")
public class RestApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();

        // Ressources REST
        classes.add(com.bnpl.rest.resource.UserResource.class);
        classes.add(com.bnpl.rest.resource.PaymentResource.class);
        classes.add(com.bnpl.rest.resource.NotificationResource.class);

        // Filtre CORS
        classes.add(com.bnpl.filter.CorsFilter.class);

        // Configuration Jackson pour LocalDateTime
        classes.add(JacksonConfig.class);

        return classes;
    }

    @Provider
    public static class JacksonConfig implements ContextResolver<ObjectMapper> {
        private final ObjectMapper mapper;

        public JacksonConfig() {
            mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
        }

        @Override
        public ObjectMapper getContext(Class<?> type) {
            return mapper;
        }
    }
}
