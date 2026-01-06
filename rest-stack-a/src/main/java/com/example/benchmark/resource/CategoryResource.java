package com.example.benchmark.resource;

import java.util.List;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.example.benchmark.model.Category;
import com.example.benchmark.model.Item;
import com.example.benchmark.service.CategoryService;
import com.example.benchmark.service.ItemService;

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private final CategoryService service = new CategoryService();
    private final ItemService itemService = new ItemService(); // Service nécessaire

    @GET
    public List<Category> getAll(@QueryParam("page") @DefaultValue("1") int page,
                                 @QueryParam("size") @DefaultValue("20") int size) {
        return service.getAll(page, size);
    }

    @GET
    @Path("/{id}")
    public Category getById(@PathParam("id") Long id) {
        return service.getById(id);
    }

    // Endpoint relationnel paginé (conforme au CdC)
    @GET
    @Path("/{id}/items")
    public List<Item> getItemsByCategory(@PathParam("id") Long id,
                                         @QueryParam("page") @DefaultValue("1") int page,
                                         @QueryParam("size") @DefaultValue("20") int size) {

        Category category = service.getById(id);
        if (category == null) {
            throw new NotFoundException("Category with id " + id + " not found.");
        }

        return itemService.getByCategoryIdWithJoinFetch(id, page, size);
    }

    @POST
    public Response create(@jakarta.validation.Valid Category category) {
        Category saved = service.createOrUpdate(category);
        return Response.status(Response.Status.CREATED).entity(saved).build();
    }

    @PUT
    @Path("/{id}")
    public Category update(@PathParam("id") Long id, @jakarta.validation.Valid Category category) {
        category.setId(id);
        return service.createOrUpdate(category);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        Category category = service.getById(id);
        if (category != null) {
            service.delete(category);
            return Response.noContent().build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}