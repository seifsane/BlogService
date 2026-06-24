package com.example.resource.Control;

import com.example.resource.DTO.BlogUpdateDTO;
import com.example.resource.Entity.Blog;
import com.example.resource.Entity.Blogger;
import com.example.resource.Repository.BlogRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class BlogService {
    @Inject
    BlogRepository blogRepository;

    public List<Blog> listAll() {
        return blogRepository.listAll();
    }

    @Transactional
    public Blog addBlog(Blog blog) {
        blog.setUploadDate(LocalDate.now());
        blogRepository.persist(blog);
        return blog;
    }

    public Blog findByUsername(String username) {
        return Blog.find("blogger.username", username).firstResult();
    }

    @Transactional
    public Blog updateBlog(Long id, BlogUpdateDTO dto) {
        Blog blog = Blog.findById(id);
        if (blog == null) return null;

        if (dto.title != null) blog.setTitle(dto.title);
        if (dto.bloggerUsername != null) {
            Blogger blogger = Blogger.find("username", dto.bloggerUsername).firstResult();
            if (blogger != null) blog.setBlogger(blogger);


        }

        return blog;
    }


    @Transactional
    public boolean deleteBlog(Long id, String username) {
        Blog blog = blogRepository.findById(id);
        if (blog == null || !blog.getBlogger().getUsername().equals(username)) {
            return false;
        }
        blogRepository.delete(blog);
        return true;
    }
    @Transactional
    public Blog updateStatus(Long blogId, Blog.Status newStatus) {
        Blog blog = Blog.findById(blogId);
        if (blog == null) {
            return null;
        }
        blog.setStatus(newStatus);
        return blog;
    }
}