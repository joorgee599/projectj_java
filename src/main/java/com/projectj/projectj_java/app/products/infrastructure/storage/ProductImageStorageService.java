package com.projectj.projectj_java.app.products.infrastructure.storage;

import com.projectj.projectj_java.app.products.domain.exception.ProductException;
import com.projectj.projectj_java.app.products.domain.exception.ProductExceptionMessages;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class ProductImageStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private final Path storageDirectory;
    private final String publicPath;

    public ProductImageStorageService(
            @Value("${app.storage.product-images-dir:storage/product-images}") String storageDirectory,
            @Value("${app.storage.product-images-public-path:/uploads/products}") String publicPath
    ) {
        this.storageDirectory = Paths.get(storageDirectory).toAbsolutePath().normalize();
        this.publicPath = normalizePublicPath(publicPath);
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

    public boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    public String store(MultipartFile file) {
        validate(file);

        String extension = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + extension;
        Path target = storageDirectory.resolve(filename).normalize();

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return publicPath + "/" + filename;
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

    private void validate(MultipartFile file) {
        if (!hasFile(file)) {
            throw new ProductException(HttpStatus.BAD_REQUEST, ProductExceptionMessages.INVALID_IMAGE_FILE.getMessage());
        }

        String contentType = file.getContentType();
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