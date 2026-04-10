package com.projectj.projectj_java.app.products.domain.port.out;

import java.io.InputStream;

public interface ImageStoragePort {
    String store(InputStream content, String originalFilename, String contentType);
    void deleteByUrl(String imageUrl);
    void deleteByPublicPath(String relativePublicPath);
}
