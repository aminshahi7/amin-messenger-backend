package com.aminmessenger.mymessenger.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;

@Service
public class CloudinaryService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final String PROFILE_PICTURE_FOLDER = "amin-messenger/profile-pictures";

    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final RestClient restClient = RestClient.create();

    public CloudinaryService(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
    }

    public String uploadProfilePicture(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return null;
        }

        if (image.getSize() > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Profilbild darf höchstens 5 MB groß sein.");
        }

        String contentType = image.getContentType();
        if (!MediaType.IMAGE_JPEG_VALUE.equals(contentType)
                && !MediaType.IMAGE_PNG_VALUE.equals(contentType)
                && !"image/webp".equals(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Erlaubt sind JPEG-, PNG- und WebP-Bilder.");
        }

        if (cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Profilbild-Upload ist serverseitig nicht konfiguriert.");
        }

        long timestamp = Instant.now().getEpochSecond();
        Map<String, String> signedParameters = new TreeMap<>();
        signedParameters.put("folder", PROFILE_PICTURE_FOLDER);
        signedParameters.put("timestamp", Long.toString(timestamp));

        try {
            byte[] imageBytes = image.getBytes();
            ByteArrayResource fileResource = new ByteArrayResource(imageBytes) {
                @Override
                public String getFilename() {
                    return switch (contentType) {
                        case MediaType.IMAGE_JPEG_VALUE -> "profile-picture.jpg";
                        case MediaType.IMAGE_PNG_VALUE -> "profile-picture.png";
                        default -> "profile-picture.webp";
                    };
                }
            };

            HttpHeaders fileHeaders = new HttpHeaders();
            fileHeaders.setContentType(MediaType.parseMediaType(contentType));
            fileHeaders.setContentDispositionFormData("file", fileResource.getFilename());

            LinkedMultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
            form.add("file", new HttpEntity<>(fileResource, fileHeaders));
            signedParameters.forEach(form::add);
            form.add("api_key", apiKey);
            form.add("signature", sign(signedParameters));

            CloudinaryUploadResponse response = restClient.post()
                    .uri("https://api.cloudinary.com/v1_1/{cloudName}/image/upload", cloudName)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(form)
                    .retrieve()
                    .body(CloudinaryUploadResponse.class);

            if (response == null || response.secureUrl() == null || response.secureUrl().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Cloudinary hat keine Bild-URL zurückgegeben.");
            }
            return response.secureUrl();
        } catch (IOException exception) {
            throw new IllegalStateException("Profilbild konnte nicht gelesen werden.", exception);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Profilbild konnte nicht bei Cloudinary gespeichert werden.", exception);
        }
    }

    private String sign(Map<String, String> parameters) {
        String canonicalParameters = parameters.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .reduce((first, second) -> first + "&" + second)
                .orElseThrow();

        try {
            byte[] digest = MessageDigest.getInstance("SHA-1")
                    .digest((canonicalParameters + apiSecret).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-1 is not available.", exception);
        }
    }

    private record CloudinaryUploadResponse(@JsonProperty("secure_url") String secureUrl) {}
}
