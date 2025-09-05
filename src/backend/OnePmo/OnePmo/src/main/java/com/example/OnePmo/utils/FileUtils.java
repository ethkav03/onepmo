package com.example.OnePmo.utils;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FileUtils {
    public String extractTextFromFile(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty()) throw new IOException("Invalid file name");

        if (fileName.endsWith(".txt")) {
            return new String(file.getBytes());
        } else if (fileName.endsWith(".docx")) {
            return extractTextFromDocx(file.getInputStream());
        } else {
            throw new IOException("Unsupported file format. Only .txt and .docx are supported.");
        }
    }

    private String extractTextFromDocx(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            return paragraphs.stream().map(XWPFParagraph::getText).collect(Collectors.joining("\n"));
        }
    }
}
