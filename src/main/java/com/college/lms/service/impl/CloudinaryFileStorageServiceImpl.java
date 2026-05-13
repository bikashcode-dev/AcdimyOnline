package com.college.lms.service.impl;

import com.college.lms.dto.response.FileUploadResponse;
import com.college.lms.exception.BadRequestException;
import com.college.lms.service.FileStorageService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Set;

@Service
public class CloudinaryFileStorageServiceImpl implements FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx", "ppt", "pptx", "txt");

    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final String folder;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CloudinaryFileStorageServiceImpl(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret,
            @Value("${cloudinary.assignment-folder:lms_assignments}") String folder) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.folder = folder;
    }

    @Override
    public FileUploadResponse uploadDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please choose a document to upload");
        }
        if (!hasCloudinaryConfig()) {
            throw new BadRequestException("Cloudinary config missing. Set cloud name, api key, and api secret first.");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "document" : file.getOriginalFilename());
        String extension = getExtension(originalName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only PDF, DOC, DOCX, PPT, PPTX, and TXT files are allowed");
        }

        long timestamp = System.currentTimeMillis() / 1000;
        String signature = generateSignature(timestamp);
        String uploadUrl = "https://api.cloudinary.com/v1_1/" + cloudName + "/raw/upload";

        ByteArrayResource fileResource;
        try {
            fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return originalName;
                }
            };
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read uploaded document", exception);
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", fileResource);
        body.add("api_key", apiKey);
        body.add("timestamp", String.valueOf(timestamp));
        body.add("signature", signature);
        body.add("folder", folder);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        ResponseEntity<String> response = restTemplate.exchange(
                uploadUrl,
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                String.class
        );

        try {
            JsonNode node = objectMapper.readTree(response.getBody());
            return FileUploadResponse.builder()
                    .fileName(originalName)
                    .fileUrl(node.path("secure_url").asText())
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .build();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not parse document upload response", exception);
        }
    }

    private boolean hasCloudinaryConfig() {
        return !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();
    }

    private String generateSignature(long timestamp) {
        String payload = "folder=" + folder + "&timestamp=" + timestamp + apiSecret;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Could not sign Cloudinary request", exception);
        }
    }

    private String getExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot < 0 || lastDot == fileName.length() - 1) {
            throw new BadRequestException("Document must have a valid extension");
        }
        return fileName.substring(lastDot + 1);
    }
}
