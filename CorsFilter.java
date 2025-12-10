package com.bnpl.filter;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

@Provider
public class CorsFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {

        // Permettre toutes les origines (en production, spécifier les domaines autorisés)
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");

        // Méthodes HTTP autorisées
        responseContext.getHeaders().add("Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS, HEAD");

        // Headers autorisés
        responseContext.getHeaders().add("Access-Control-Allow-Headers",
                "Origin, Content-Type, Accept, Authorization, X-Requested-With");

        // Credentials
        responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");

        // Age max du cache preflight
        responseContext.getHeaders().add("Access-Control-Max-Age", "3600");
    }
}
