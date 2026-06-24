package com.example.resource.Repository;
import com.example.resource.Entity.Document;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
@ApplicationScoped
public class DocumentRepository implements PanacheRepository<Document> {
    // 🔹 Find by filename
    public Document findByFilename(String filename) {
        return find("filename", filename).firstResult();
    }

    // 🔹 Find all documents by filetype
    public List<Document> findByFiletype(String filetype) {
        return list("filetype", filetype);
    }

    // 🔹 Delete by filename
    public boolean deleteByFilename(String filename) {
        return delete("filename", filename) > 0;
    }

    // 🔹 Update Base64 content
    public void updateFileBase64(Long id, String newBase64) {
        Document doc = findById(id);
        if (doc != null) {
            doc.setFileBase64(newBase64);
            persist(doc);
        }
    }
}
