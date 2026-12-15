package com.example.dbseeding.service;

import com.example.dbseeding.models.inventoryModels.ImageData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Stores the uploaded seeding image in the image volume shared with the
 * image-service, once for every seeded image row. The same picture is then
 * served under each row's own file name.
 */
@Service
public class ImageStorageService {
    // Same content types and extensions as the inventory-service accepts
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/webp", "webp"
    );

    private final Path storagePath;

    /**
     * Creates the service.
     *
     * @param storagePath the folder of the image volume, the same as the image-service's
     */
    public ImageStorageService(@Value("${image.storage.path}") String storagePath){
        this.storagePath = Path.of(storagePath);
    }

    /**
     * Determines the file extension of the uploaded image from its content type.
     *
     * @param image the uploaded image
     * @return the extension without a dot, e.g. {@code jpg}
     * @throws ResponseStatusException 415 if the image type is not supported
     */
    public String getExtension(MultipartFile image){
        String extension = EXTENSIONS.get(image.getContentType());
        if (extension == null) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Image must be png, jpeg or webp");
        return extension;
    }

    /**
     * Writes the uploaded image once for each image row, under the row's file
     * name. Existing files with the same name are replaced.
     *
     * @param image  the uploaded image
     * @param images the seeded image rows, each with its own file name
     * @throws ResponseStatusException 500 if the files cannot be written
     */
    public void storeCopies(MultipartFile image, List<ImageData> images){
        try {
            byte[] content = image.getBytes();
            Files.createDirectories(storagePath);

            for (ImageData imageData : images){
                Path file = storagePath.resolve(imageData.fileName());
                Files.write(file, content);
            }
        } catch (IOException e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store the seeding images");
        }
    }
}
