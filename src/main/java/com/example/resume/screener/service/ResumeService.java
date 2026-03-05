package com.example.resume.screener.service;

import com.example.resume.screener.entity.Resume;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Optional;

public interface ResumeService {
    Resume saveResume(String name, String email, String phoneNo, MultipartFile resumeFile);
    List<Resume> getAllResumes();
    Optional<Resume> getResumeById(String id);
    Optional<Resume> getResumeByEmail(String email);
    List<Resume> searchResumesByName(String name);
    Resume updateResume(String id, String name, String email, String phoneNo, MultipartFile resumeFile);
    void deleteResume(String id);
    boolean existsByEmail(String email);
}