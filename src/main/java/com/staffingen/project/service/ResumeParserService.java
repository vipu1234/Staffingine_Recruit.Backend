package com.staffingen.project.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResumeParserService {

    // Skill keywords grouped by category
    private static final Map<String, List<String>> SKILL_CATEGORIES = Map.of(
        "Languages", List.of("java", "python", "javascript", "typescript", "c++", "c#", "go", "rust", "kotlin", "swift", "php", "ruby"),
        "Frontend", List.of("react", "angular", "vue", "html", "css", "tailwind", "bootstrap", "next.js", "redux"),
        "Backend", List.of("spring boot", "spring", "node.js", "express", "django", "flask", "rest api", "microservices", "graphql"),
        "Database", List.of("mysql", "postgresql", "mongodb", "redis", "oracle", "sql server", "hibernate", "jpa"),
        "Cloud", List.of("aws", "azure", "gcp", "docker", "kubernetes", "jenkins", "ci/cd", "terraform"),
        "Tools", List.of("git", "linux", "agile", "scrum", "jira", "maven", "gradle", "postman")
    );

    /**
     * Extract text from a PDF resume file
     */
    public String extractText(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    /**
     * Extract skills found in the resume text
     */
    public List<String> extractSkills(String resumeText) {
        String lowerText = resumeText.toLowerCase();
        List<String> foundSkills = new ArrayList<>();

        for (Map.Entry<String, List<String>> category : SKILL_CATEGORIES.entrySet()) {
            for (String skill : category.getValue()) {
                if (lowerText.contains(skill)) {
                    foundSkills.add(skill);
                }
            }
        }

        return foundSkills.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Calculate match percentage based on skills found vs desired role requirements
     */
    public int calculateMatchPercent(List<String> extractedSkills, String desiredRole) {
        // Define required skills per role
        Map<String, List<String>> roleRequirements = Map.of(
            "Software Engineering Intern", List.of("java", "python", "html", "css", "git", "sql"),
            "Java Backend Developer", List.of("java", "spring boot", "spring", "mysql", "rest api", "hibernate", "jpa", "maven", "docker"),
            "React UI Architect", List.of("react", "javascript", "typescript", "html", "css", "redux", "next.js", "tailwind", "git")
        );

        List<String> required = roleRequirements.getOrDefault(desiredRole, 
            List.of("java", "python", "javascript", "react", "spring boot", "mysql"));

        if (required.isEmpty()) return 50;

        long matchCount = extractedSkills.stream()
            .filter(skill -> required.stream().anyMatch(req -> req.equalsIgnoreCase(skill)))
            .count();

        int percent = (int) ((matchCount * 100) / required.size());
        return Math.min(percent, 100);
    }
}
