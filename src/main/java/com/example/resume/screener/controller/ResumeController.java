package com.example.resume.screener.controller;

import com.example.resume.screener.entity.Resume;
import com.example.resume.screener.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {
    
    private final ResumeService resumeService;
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<Resume> createResume(
        @RequestParam String name,
        @RequestParam String email,
        @RequestParam String phoneNo,
        @RequestParam MultipartFile resume) {

    try {

        if (resumeService.existsByEmail(email)) {
            return ResponseEntity.badRequest().build();
        }

        Resume savedResume = resumeService.saveResume(name, email, phoneNo, resume);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedResume);

    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
}

    @GetMapping
    public ResponseEntity<List<Resume>> getAllResumes() {
        List<Resume> resumes = resumeService.getAllResumes();
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resume> getResumeById(@PathVariable String id) {
        Optional<Resume> resume = resumeService.getResumeById(id);
        return resume.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Resume> getResumeByEmail(@PathVariable String email) {
        Optional<Resume> resume = resumeService.getResumeByEmail(email);
        return resume.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Resume>> searchResumesByName(@RequestParam String name) {
        List<Resume> resumes = resumeService.searchResumesByName(name);
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadResume(@PathVariable String id) {
        Optional<Resume> resume = resumeService.getResumeById(id);
        if (resume.isPresent()) {
            Resume r = resume.get();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + r.getResumeFileName() + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(r.getResume());
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Resume> updateResume(
            @PathVariable String id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phoneNo,
            @RequestParam(required = false) MultipartFile resume) {
        
        try {
            Resume updatedResume = resumeService.updateResume(id, name, email, phoneNo, resume);
            return ResponseEntity.ok(updatedResume);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(value = "/bulk", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createMultipleResumes(
            @RequestParam("names") List<String> names,
            @RequestParam("emails") List<String> emails,
            @RequestParam("phoneNos") List<String> phoneNos,
            @RequestParam("resumes") List<MultipartFile> resumes) {
        
        try {
            if (names.size() != emails.size() || emails.size() != phoneNos.size() || phoneNos.size() != resumes.size()) {
                return ResponseEntity.badRequest().body("All lists must have the same size");
            }
            
            List<Resume> savedResumes = new ArrayList<>();
            for (int i = 0; i < names.size(); i++) {
                if (!resumeService.existsByEmail(emails.get(i))) {
                    Resume savedResume = resumeService.saveResume(names.get(i), emails.get(i), phoneNos.get(i), resumes.get(i));
                    savedResumes.add(savedResume);
                }
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(savedResumes);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating resumes: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(@PathVariable String id) {
        resumeService.deleteResume(id);
        return ResponseEntity.noContent().build();
    }
}