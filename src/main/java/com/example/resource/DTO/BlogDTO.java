package com.example.resource.DTO;

public class BlogDTO {
    private Long id;
    private String title;
    private String fileBase64;
    private String bloggerUsername;

    public BlogDTO() {
    }

    public BlogDTO(Long id, String title, String bloggerUsername) {
        this.id = id;
        this.title = title;
        this.bloggerUsername = bloggerUsername;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getBloggerUsername() {
        return bloggerUsername;
    }
    public void setBloggerUsername(String bloggerUsername) {
        this.bloggerUsername = bloggerUsername;

    }
    public String getFileBase64() {
        return fileBase64;
    }

    public void setFileBase64(String fileBase64) {
        this.fileBase64 = fileBase64;
    }
}
