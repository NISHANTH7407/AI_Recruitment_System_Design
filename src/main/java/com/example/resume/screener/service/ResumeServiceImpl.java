package com.example.resume.screener.service;

import com.example.resume.screener.entity.Resume;
import com.example.resume.screener.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {
    
    private final ResumeRepository resumeRepository;

    @Override
    public Resume saveResume(String name, String email, String phoneNo, MultipartFile resumeFile) {
        try {
            Resume resume = new Resume();
            resume.setName(name);
            resume.setEmail(email);
            resume.setPhoneNo(phoneNo);
            
            if (resumeFile != null && !resumeFile.isEmpty()) {
                resume.setResume(resumeFile.getBytes());
                resume.setResumeFileName(resumeFile.getOriginalFilename());
            }
            
            return resumeRepository.save(resume);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store resume file", e);
        }
    }

    @Override
    public List<Resume> getAllResumes() {
        return resumeRepository.findAll();
    }

    @Override
    public Optional<Resume> getResumeById(String id) {
        return resumeRepository.findById(id);
    }

    @Override
    public Optional<Resume> getResumeByEmail(String email) {
        return resumeRepository.findByEmail(email);
    }

    @Override
    public List<Resume> searchResumesByName(String name) {
        return resumeRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public Resume updateResume(String id, String name, String email, String phoneNo, MultipartFile resumeFile) {
        Optional<Resume> existingResume = resumeRepository.findById(id);
        if (existingResume.isPresent()) {
            Resume resume = existingResume.get();
            resume.setName(name);
            resume.setEmail(email);
            resume.setPhoneNo(phoneNo);
            
            if (resumeFile != null && !resumeFile.isEmpty()) {
                try {
                    resume.setResume(resumeFile.getBytes());
                    resume.setResumeFileName(resumeFile.getOriginalFilename());
                } catch (IOException e) {
                    throw new RuntimeException("Failed to update resume file", e);
                }
            }
            return resumeRepository.save(resume);
        }
        throw new RuntimeException("Resume not found with id: " + id);
    }

    @Override
    public void deleteResume(String id) {
        resumeRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return resumeRepository.existsByEmail(email);
    }
}