package com.example.benchmark.util;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable e) {
        return Response.serverError()
                .entity(Map.of("error", e.getClass().getSimpleName(), "message", String.valueOf(e.getMessage())))
                .build();
    }
}
