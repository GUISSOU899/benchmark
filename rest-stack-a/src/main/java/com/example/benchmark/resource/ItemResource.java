package com.example.benchmark.resource;

import java.util.List;

import com.example.benchmark.dto.ItemDTO;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.example.benchmark.model.Item;
import com.example.benchmark.service.ItemService;

@Path("/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemResource {

    private final ItemService service = new ItemService();

    /**
     * Récupère les items avec pagination et filtrage par catégorie.
     * Exemples :
     * 1. GET /items?page=1&size=20 (Liste complète)
     * 2. GET /items?categoryId=10&page=1&size=20 (Filtrage simple)
     * 3. GET /items?categoryId=10&page=1&size=20&joinFetch=true (Filtrage optimisé)
     */
    @GET
    public List<Item> getItems(
            @QueryParam("categoryId") Long categoryId, // <--- Paramètre de filtre optionnel
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("joinFetch") @DefaultValue("false") boolean joinFetch // <--- Flag N+1
    ) {
        if (categoryId != null) {
            // Cas 2 & 3 : Filtrage par CategoryId (mode baseline ou optimisé)
            if (joinFetch) {
                return service.getByCategoryIdWithJoinFetch(categoryId, page, size);
            } else {
                return service.getByCategoryId(categoryId, page, size);
            }
        } else {
            // Cas 1 : Liste complète (GET /items)
            return service.getAll(page, size);
        }
    }

    // --- Les autres méthodes (GET par ID, POST, PUT, DELETE) restent inchangées ---

    @GET
    @Path("/{id}")
    public Item getById(@PathParam("id") Long id) {
        return service.getById(id);
    }

    // L'ancien endpoint GET /items/category/{categoryId} est maintenant obsolète.
    // Il peut être supprimé pour éviter toute ambiguïté lors des tests.

    @POST
    public Response create(@jakarta.validation.Valid Item item) {
        // ... (Logique inchangée)
        Item saved = service.createOrUpdate(item);
        return Response.status(Response.Status.CREATED).entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public Item update(@PathParam("id") Long id, @jakarta.validation.Valid Item item) {
        // ... (Logique inchangée)
        item.setId(id);
        return service.createOrUpdate(item);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        // ... (Logique inchangée)
        Item item = service.getById(id);
        if (item != null) {
            service.delete(item);
            return Response.noContent().build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
    @GET
    @Path("/dto")
    public List<ItemDTO> getItemsDto(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("20") int size
    ) {
        return service.getAllDto(page, size);
    }

}