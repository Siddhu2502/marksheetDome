package com.kmkm.marksheetdome.controller;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kmkm.marksheetdome.service.ExtractionService;

@RestController
public class ExtractionController {
    private final ExtractionService extractionService;

    public ExtractionController(ExtractionService extractionService) {
        this.extractionService = extractionService;
    }

    @PostMapping("/extract")
    @PreAuthorize("hasAuthority('SCOPE_doc:extract:marksheet')")
    public Map<String, String> handleMarksheetExtraction(
            @RequestParam("file") MultipartFile file,
            @RequestParam("mimeType") String mimeType) {
        
        System.out.println("==================== MARKSHEET DOME TRIGGERED ====================");
        System.out.println("File received: " + file.getOriginalFilename());
        System.out.println("Received reliable MIME Type: " + mimeType);
        System.out.println("Validation and Scope Check PASSED.");


        String extractedData = extractionService.extractedDataFromMarksheet(file, mimeType);

        System.out.println("Extracted Data: " + extractedData);
        System.out.println("==================================================================");

        return Map.of(
            "status", "success",
            "message", "Marksheet is processed successfully",
            "extractedData", extractedData
        );
    }

}
