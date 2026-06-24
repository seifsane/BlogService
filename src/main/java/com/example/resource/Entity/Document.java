package com.example.resource.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name="documents")
public class Document {
    @Lob
    @Column(name = "file_base64", columnDefinition = "TEXT")
    private String fileBase64;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_type")
    private String fileType;
    public String getFileBase64() {
        return fileBase64;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFileType() {
        return fileType;
    }
    public void setFileBase64(String fileBase64) {
        this.fileBase64 = fileBase64;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
}
