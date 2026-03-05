package com.example.resume.screener.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "resumes")
public class Resume {
    @Id
    private String id;
    private String name;
    private String email;
    private String phoneNo;
    private byte[] resume; // PDF stored as byte array
    private String resumeFileName;

}