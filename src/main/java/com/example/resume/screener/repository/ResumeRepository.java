package com.example.resume.screener.repository;

import com.example.resume.screener.entity.Resume;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends MongoRepository<Resume, String> {
    Optional<Resume> findByEmail(String email);
    List<Resume> findByNameContainingIgnoreCase(String name);
    boolean existsByEmail(String email);
}