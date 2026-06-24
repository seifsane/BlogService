package com.example.resource.Bounadry;
import com.example.resource.Control.BlogService;
import com.example.resource.Entity.Blog;
import com.example.resource.Entity.Blogger;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import jakarta.annotation.security.RolesAllowed;
import org.eclipse.microprofile.jwt.JsonWebToken;
import com.example.resource.DTO.BlogRequest;
import com.example.resource.DTO.BlogResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;

@SecurityScheme(
        securitySchemeName = "jwt",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)

@Path("/blogs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BlogResource {

    @Inject
    BlogService blogService;

    @Inject
    JsonWebToken jwt;

    private String currentUsername() {
        String upn = jwt.getClaim("upn");
        if (upn != null) return upn;

        String preferred = jwt.getClaim("preferred_username");
        if (preferred != null) return preferred;

        return jwt.getName();
    }


    @GET
    public List<Blog> listAll() {
        return blogService.listAll();
    }


    @GET
    @Path("/{username}")
    public Response getByUsername(@PathParam("username") String username) {
        Blog blog = blogService.findByUsername(username);
        if (blog == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("Error Message", "No blog found for username: " + username))
                    .build();
        }
        return Response.ok(blog).build();
    }

    @POST
    @RolesAllowed("user")
    @Transactional
    public Response create(BlogRequest request) {
        Blogger blogger = Blogger.findById(request.bloggerUsername);
        if (blogger == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("Error Message","This Username isn't a Blogger")).build();
        }

        Blog blog = new Blog();
        blog.setTitle(request.title);
        blog.setBlogger(blogger);
        blog.persist();

        BlogResponse response = new BlogResponse();
        response.id = blog.getId();
        response.title = blog.getTitle();
        response.bloggerUsername = blogger.getUsername();
        response.bloggerName = blogger.getName();
        response.bloggerPosition = blogger.getPosition();

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("user")
    @SecurityRequirement(name = "jwt")
    public Response update(@PathParam("id") Long id, BlogRequest request) {
        Blog blog = Blog.findById(id);
        if (blog == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("Error Message","Blog not found")).build();
        }

        String currentUser = currentUsername();
        if (!blog.getBlogger().getEmail().equals(currentUser)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("Error Message","You Can not Modify a Blog that isn't yours")).build();
        }

        blog.setTitle(request.title);



        BlogResponse response = new BlogResponse();
        response.id = blog.getId();
        response.title = blog.getTitle();
        response.bloggerUsername = blog.getBlogger().getUsername();
        response.bloggerName = blog.getBlogger().getName();
        response.bloggerPosition = blog.getBlogger().getPosition();

        return Response.ok(response).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("admin")
    @SecurityRequirement(name = "jwt")
    public Response delete(@PathParam("id") Long id) {
        Blog blog = Blog.findById(id);
        if (blog == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("Error Message","Blog not found")).build();
        }

        String currentUser = currentUsername();
        if (!blog.getBlogger().getUsername().equals(currentUser)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("Error Message","You Can't Delete Blog That isn't Yours")).build();
        }

        blog.delete();
        return Response.ok(" Blog deleted successfully").build();
    }
    @PUT
    @Path("/{id}/status")
    @RolesAllowed("admin")
    @Transactional
    public Response updateStatus(@PathParam("id") Long id, @QueryParam("status") String status) {
        try {
            Blog.Status newStatus = Blog.Status.valueOf(status.toUpperCase());
            Blog updated = blogService.updateStatus(id, newStatus);
            if (updated == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            return Response.ok(updated).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("Error Message" ,"Invalid status value. Use: PENDING, ACCEPTED, REJECTED"))
                    .build();
        }
    }
}