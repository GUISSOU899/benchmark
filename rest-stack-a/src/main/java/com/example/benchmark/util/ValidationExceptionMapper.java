package com.example.benchmark.util;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.*;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    @Override
    public Response toResponse(ConstraintViolationException ex) {
        List<Map<String,String>> errors = ex.getConstraintViolations().stream().map(v -> {
            Map<String,String> m = new HashMap<>();
            m.put("path", v.getPropertyPath().toString());
            m.put("message", v.getMessage());
            return m;
        }).toList();
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("errors", errors))
                .build();
    }
}
