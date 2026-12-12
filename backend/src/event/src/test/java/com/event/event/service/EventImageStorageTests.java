package com.event.event.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

class EventImageStorageTests {
    @TempDir
    Path directory;

    @Test
    void storesImageAtAGeneratedRelativePathAndCanReadAndDeleteIt() throws Exception {
        BufferedImage original = new BufferedImage(12, 8, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(original, "png", output);
        MockMultipartFile file = new MockMultipartFile("image", "user-filename.png", "image/png", output.toByteArray());
        EventImageStorage storage = new EventImageStorage(directory.toString());

        String path = storage.store(file);

        assertThat(path).matches("[0-9a-f-]{36}\\.png");
        try (var savedFile = storage.load(path).getInputStream()) {
            BufferedImage saved = ImageIO.read(savedFile);
            assertThat(saved.getWidth()).isEqualTo(12);
            assertThat(saved.getHeight()).isEqualTo(8);
        }
        storage.delete(path);
        assertThatThrownBy(() -> storage.load(path)).isInstanceOfSatisfying(ResponseStatusException.class,
            error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void preservesOriginalBytesOutsideTheFormerFormatAndSizeLimits() throws Exception {
        byte[] contents = new byte[6 * 1024 * 1024];
        contents[0] = 42;
        MockMultipartFile file = new MockMultipartFile("image", "cover.webp", "image/webp", contents);
        EventImageStorage storage = new EventImageStorage(directory.toString());

        String path = storage.store(file);

        assertThat(path).matches("[0-9a-f-]{36}\\.webp");
        try (var savedFile = storage.load(path).getInputStream()) {
            assertThat(savedFile.readAllBytes()).isEqualTo(contents);
        }
    }
}
