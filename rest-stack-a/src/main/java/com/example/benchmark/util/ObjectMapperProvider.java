package com.example.benchmark.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.hibernate5.jakarta.Hibernate5JakartaModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ObjectMapperProvider implements ContextResolver<ObjectMapper> {
    private final ObjectMapper mapper;

    public ObjectMapperProvider() {
        this.mapper = new ObjectMapper();

        // Dates Java Time en ISO (non timestamp)
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Module Hibernate (Jakarta) pour ignorer les proxys LAZY non initialisés
        Hibernate5JakartaModule hbm = new Hibernate5JakartaModule();
        // Ne pas forcer le lazy-loading
        hbm.disable(Hibernate5JakartaModule.Feature.FORCE_LAZY_LOADING);
        // IMPORTANT: ne PAS sérialiser l'identifiant des proxys non chargés (incompatible Hibernate 6)
        // -> On N'ACTIVE PAS SERIALIZE_IDENTIFIER_FOR_LAZY_NOT_LOADED_OBJECTS
        // Si un proxy n'est pas initialisé, il sera rendu comme null/objet vide selon le contexte.
        mapper.registerModule(hbm);
    }

    @Override
    public ObjectMapper getContext(Class<?> type) {
        return mapper;
    }
}
