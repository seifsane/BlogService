package com.example.resource.Bounadry;

import com.example.resource.Entity.Blogger;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.util.List;
import java.util.stream.Collectors;
@Path("/bloggers")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BloggerResource {

    @GET
    public List<Blogger> getAll() {
        return Blogger.listAll().stream()
                .map(b -> {
                    Blogger blogger = (Blogger) b;
                    blogger.setPassword(null); // don’t leak password
                    return blogger;
                })
                .collect(Collectors.toList());
    }

    @GET
    @Path("/{username}")
    @RolesAllowed("admin")
    public Response getBlogger(@PathParam("username") String username, @Context SecurityContext ctx) {
        Blogger blogger = Blogger.findById(username);
        if (blogger == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        String loggedUser = ctx.getUserPrincipal().getName();
        boolean isAdmin = ctx.isUserInRole("admin");

        if (!isAdmin && !loggedUser.equals(username)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        blogger.setPassword(null);
        return Response.ok(blogger).build();
    }
}
