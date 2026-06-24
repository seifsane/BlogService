package com.example.resource.Bounadry;
import com.example.resource.Entity.Document;
import com.example.resource.Repository.DocumentRepository;
import jakarta.transaction.Transactional;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Base64;

@Path("/documents")
@Consumes(MediaType.MULTIPART_FORM_DATA)
@Produces(MediaType.APPLICATION_JSON)
public class DocumentResource {
    @Inject
    DocumentRepository documentRepository;
    @GET
    @Path("/{filename}")
    public Response getDocumentByFilename(@PathParam("filename") String filename) {
        var document = documentRepository.findByFilename(filename);
        if (document == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Document with filename '" + filename + "' not found.")
                    .build();
        }
        return Response.ok(document).build();
    }
    @POST
    @Transactional
    public Document upload(@FormParam("file") byte[] fileData,
                           @FormParam("filename") String filename,
                           @FormParam("filetype") String filetype) {
        Document doc = new Document();
        doc.setFileName(filename);
        doc.setFileType(filetype);
        doc.setFileBase64(Base64.getEncoder().encodeToString(fileData));

        documentRepository.persist(doc);
        return doc;
    }

}
