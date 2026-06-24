package com.example.resource.Bounadry;

import com.example.resource.Control.TokenResponse;
import com.example.resource.Entity.Blogger;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import com.example.resource.DTO.LoginRequestDTO;
import java.util.HashMap;
import java.util.Map;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)

public class AuthResources {


        @POST
        @Path("/signup")
        @Transactional
        public Response signUp(Blogger blogger) {

            if (blogger.getEmail() == null || blogger.getEmail().isBlank()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("Error Message","Email can't be Empty")).build();
            }

            if (blogger.getUsername() == null || blogger.getUsername().isBlank()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("Error Message","Username can't be Empty")).build();
            }

            if (blogger.getPassword() == null || blogger.getPassword().isBlank()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("Error Message","Password can't be Empty")).build();
            }

            // Check duplicates for email
            if (Blogger.find("email", blogger.getEmail()).firstResult() != null) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(Map.of("Error Message","This Email already exist")).build();
            }

            // Check duplicates for username
            if (Blogger.find("username", blogger.getUsername()).firstResult() != null) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(Map.of("Error Message","This Username already exist")).build();
            }


            blogger.setPassword(BcryptUtil.bcryptHash(blogger.getPassword()));
            blogger.persist();

            // Return a safe DTO (exclude password)
            Map<String, Object> response = new HashMap<>();
            response.put("username", blogger.getUsername());
            response.put("email", blogger.getEmail());
            response.put("role", blogger.getRole());

            return Response.status(Response.Status.CREATED).entity(response).build();
        }


    @POST
    @Path("/signin")
    public Response signIn(LoginRequestDTO request) {
        if (request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("Error Message","Email and Password are required")).build();
        }

        Blogger blogger = Blogger.find("email", request.getEmail()).firstResult();

        if (blogger == null || !BcryptUtil.matches(request.getPassword(), blogger.getPassword())) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("Error Message","Invalid email or password")).build();
        }

        String token = Jwt.issuer("blogger-app")
                .upn(blogger.getEmail())
                .groups(blogger.getRole())
                .sign();

        return Response.ok(new TokenResponse(token)).build();
    }

    @GET
    @Path("/token")
    @Produces(MediaType.TEXT_PLAIN)
    public String generateToken(@QueryParam("username") String username,
                                @QueryParam("role") @DefaultValue("user") String role) {

        if (username == null || username.isEmpty()) {
            throw new WebApplicationException("username is required", Response.Status.BAD_REQUEST);
        }

        return Jwt.issuer("blogger-app")
                .upn(username)
                .groups(role)
                .sign();
    }
}