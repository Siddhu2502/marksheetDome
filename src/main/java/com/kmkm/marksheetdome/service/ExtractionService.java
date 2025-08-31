package com.kmkm.marksheetdome.service;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;

@Service
public class ExtractionService {
    private final Client geminiClient;
    private final String modelName;

    private static final String EXTRACTION_PROMPT = """
            You are an expert Optical Character Recognition (OCR) system specializing in Extracting data from a marksheet (10th standard only).
            Your task is to analyze the provided file and extract the following specific fields from the marksheet:
            1. Full Name
            2. Mother's Name
            3. Father's Name 
            4. Date of Birth (in DD/MM/YYYY format)
            
            Return the result as a single, clean string in the format:
            "Name: [Full Name], DOB: [Date of Birth], MotherName: [Mother's Name], FatherName: [Father's Name]"
            Do not include any other explanatory text or labels.
            """;

    public ExtractionService(Client geminiClient, @Value("${gemini.model.name}") String modelName){
        this.geminiClient = geminiClient;
        this.modelName = modelName;
    }

    public String extractedDataFromMarksheet(MultipartFile file, String mimeType){
        try {
            byte[] fileBytes  = file.getBytes();

            Part promPart = Part.fromText(EXTRACTION_PROMPT);
            Part filePart = Part.fromBytes(fileBytes, mimeType);

            List<Content> contentList = List.of(Content.fromParts(promPart, filePart));

            System.out.println("files sent to gemini for processing");

            GenerateContentResponse response = this.geminiClient.models
                                                .generateContent(this.modelName, contentList, null);

            System.out.println("response received");

            return response.text();

        } catch (IOException ioe) {
            ioe.printStackTrace();
            ioe.getMessage();
            throw new RuntimeException("Failed to read file", ioe);
        } catch (Exception e){
            e.printStackTrace();
            e.getMessage();
            throw new RuntimeException("Error during API CALL", e);
        }
    }
}
