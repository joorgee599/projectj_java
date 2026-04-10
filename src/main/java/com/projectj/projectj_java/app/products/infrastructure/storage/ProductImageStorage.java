package com.projectj.projectj_java.app.products.infrastructure.storage;

import com.projectj.projectj_java.app.products.domain.exception.ProductException;
import com.projectj.projectj_java.app.products.domain.exception.ProductExceptionMessages;
import com.projectj.projectj_java.app.products.domain.port.out.ImageStoragePort;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class ProductImageStorage implements ImageStoragePort {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private final Path storageDirectory;
    private final String publicPath;
    private final String baseUrl;

    public ProductImageStorage(
            @Value("${app.storage.product-images-dir:storage/product-images}") String storageDirectory,
            @Value("${app.storage.product-images-public-path:/uploads/products}") String publicPath,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.storageDirectory = Paths.get(storageDirectory).toAbsolutePath().normalize();
        this.publicPath = normalizePublicPath(publicPath);
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @PostConstruct
    void init() {
        try {
            Files.createDirectories(storageDirectory);
        } catch (IOException exception) {
            throw new ProductException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProductExceptionMessages.IMAGE_STORAGE_ERROR.getMessage()
            );
        }
    }

    public String store(InputStream content, String originalFilename, String contentType) {
        validate(contentType, originalFilename);

        String extension = getExtension(originalFilename);
        String filename = UUID.randomUUID() + extension;
        Path target = storageDirectory.resolve(filename).normalize();

        try {
            Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
            return baseUrl + publicPath + "/" + filename;
        } catch (IOException exception) {
            throw new ProductException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ProductExceptionMessages.IMAGE_STORAGE_ERROR.getMessage()
            );
        }
    }

    public void deleteByUrl(String imageUrl) {
        if (!StringUtils.hasText(imageUrl)) {
            return;
        }

        String pathValue = imageUrl;
        try {
            if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                pathValue = URI.create(imageUrl).getPath();
            }
        } catch (IllegalArgumentException ignored) {
            return;
        }

        if (!StringUtils.hasText(pathValue) || !pathValue.startsWith(publicPath + "/")) {
            return;
        }

        deleteByPublicPath(pathValue);
    }

    public void deleteByPublicPath(String relativePublicPath) {
        if (!StringUtils.hasText(relativePublicPath) || !relativePublicPath.startsWith(publicPath + "/")) {
            return;
        }

        String filename = relativePublicPath.substring((publicPath + "/").length());
        if (!StringUtils.hasText(filename)) {
            return;
        }

        Path filePath = storageDirectory.resolve(filename).normalize();
        if (!filePath.startsWith(storageDirectory)) {
            return;
        }

        try {
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
        }
    }

    public Path getStorageDirectory() {
        return storageDirectory;
    }

    public String getPublicPath() {
        return publicPath;
    }

    private void validate(String contentType, String originalFilename) {
        if (!StringUtils.hasText(contentType) || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new ProductException(HttpStatus.BAD_REQUEST, ProductExceptionMessages.INVALID_IMAGE_FILE.getMessage());
        }
    }

    private String getExtension(String originalFilename) {
        String cleanName = StringUtils.cleanPath(originalFilename == null ? "" : originalFilename);
        int extensionIndex = cleanName.lastIndexOf('.');
        return extensionIndex >= 0 ? cleanName.substring(extensionIndex) : "";
    }

    private String normalizePublicPath(String configuredPath) {
        String value = StringUtils.hasText(configuredPath) ? configuredPath.trim() : "/uploads/products";
        if (!value.startsWith("/")) {
            value = "/" + value;
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}