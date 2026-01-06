package com.example.benchmark.util;

import com.example.benchmark.service.CategoryService;
import com.example.benchmark.service.ItemService;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import jakarta.ws.rs.core.UriBuilder;
import java.io.IOException;
import java.net.URI;

public class JerseyServer {

    public static final String BASE_URI = "http://localhost:8080/api/";

    private static ResourceConfig buildResourceConfig() {
        return new ResourceConfig()
                .packages("com.example.benchmark.resource")
                .register(org.glassfish.jersey.jackson.JacksonFeature.class)
                // >>> Le bon module Jersey pour la validation <<<
                .register(org.glassfish.jersey.server.validation.ValidationFeature.class)
                // Fournisseur ObjectMapper (JavaTime)
                .register(ObjectMapperProvider.class)
                // Mappers d'erreurs JSON homogènes
                .register(GenericExceptionMapper.class)
                .register(ValidationExceptionMapper.class)
                .register(NotFoundExceptionMapper.class);
    }

    public static HttpServer startServer() {
        ResourceConfig rc = buildResourceConfig();
        URI uri = UriBuilder.fromUri(BASE_URI).build();
        return GrizzlyHttpServerFactory.createHttpServer(uri, rc);
    }

    public static void main(String[] args) throws IOException {
        // Services (initialisent Hibernate via HibernateUtil)
        CategoryService categoryService = new CategoryService();
        ItemService itemService = new ItemService();

        // Lire VM options ou env (pour log)
        String joinFetchProp = System.getProperty("BENCH_JOINFETCH",
                System.getenv().getOrDefault("BENCH_JOINFETCH", "false"));
        boolean joinFetchEnabled = Boolean.parseBoolean(joinFetchProp);

        String dataLoaderProp = System.getProperty("BENCH_DATALOADER",
                System.getenv().getOrDefault("BENCH_DATALOADER", "true"));
        boolean dataLoaderEnabled = Boolean.parseBoolean(dataLoaderProp);

        System.out.println("======================================================");
        System.out.println("Stack A (Jersey) settings:");
        System.out.println(" - BENCH_JOINFETCH   = " + joinFetchEnabled);
        System.out.println(" - BENCH_DATALOADER  = " + dataLoaderEnabled);
        System.out.println(" - Expect JMX javaagent on 9404 (VM option)");
        System.out.println("======================================================");

        if (dataLoaderEnabled) {
            System.out.println("Starting Data Pre-Check (T1-P) for Stack A...");
            new DataLoader(categoryService, itemService).runDataCheck();
            System.out.println("Data Pre-Check finished.");
        }

        HttpServer server = startServer();
        System.out.println("✅ Jersey server started at " + BASE_URI);
        System.out.println("Press ENTER to stop...");

        try {
            System.in.read();
        } finally {
            server.shutdownNow();
            System.out.println("🛑 Server stopped.");
            HibernateUtil.shutdown();
        }
    }
}
