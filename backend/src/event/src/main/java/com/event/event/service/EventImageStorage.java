package com.event.event.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EventImageStorage {
    private static final Logger log = LoggerFactory.getLogger(EventImageStorage.class);
    private final Path directory;

    public EventImageStorage(@Value("${app.event-images.dir}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String suffix = extension != null && extension.matches("[a-zA-Z0-9]{1,10}")
            ? "." + extension.toLowerCase(Locale.ROOT) : "";
        String path = UUID.randomUUID() + suffix;
        try (InputStream contents = file.getInputStream()) {
            Files.createDirectories(directory);
            Files.copy(contents, directory.resolve(path));
            return path;
        } catch (IOException exception) {
            delete(path);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the event image", exception);
        }
    }

    public Resource load(String path) {
        if (path != null) {
            Resource image = new FileSystemResource(directory.resolve(path));
            if (image.isReadable()) {
                return image;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event image not found");
    }

    public void delete(String path) {
        if (path != null) {
            try {
                Files.deleteIfExists(directory.resolve(path));
            } catch (IOException exception) {
                log.warn("Could not remove event image {}", path, exception);
            }
        }
    }
}
