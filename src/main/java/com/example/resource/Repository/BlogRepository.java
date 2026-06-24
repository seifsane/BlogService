package com.example.resource.Repository;
import  io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import com.example.resource.Entity.Blog;
@ApplicationScoped
public class BlogRepository implements PanacheRepository<Blog> {

}
