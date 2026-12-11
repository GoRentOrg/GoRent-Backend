package com.gorent.gorent.services;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.gorent.gorent.DTOs.ImageFile;
import com.gorent.gorent.DTOs.ImageResponse;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleImage;
import com.gorent.gorent.repository.VehicleImageRepository;
import com.gorent.gorent.repository.VehicleRepository;

@Service
public class VehicleImageService {

    public static final int MAX_FILES_PER_REQUEST = 5;
    public static final long MAX_FILE_SIZE_BYTES = 2L * 1024 * 1024; // 2MB

    private enum ImageType {
        JPEG("jpg", MediaType.IMAGE_JPEG),
        PNG("png", MediaType.IMAGE_PNG),
        GIF("gif", MediaType.IMAGE_GIF),
        WEBP("webp", MediaType.parseMediaType("image/webp"));

        final String extension;
        final MediaType mediaType;

        ImageType(String extension, MediaType mediaType) {
            this.extension = extension;
            this.mediaType = mediaType;
        }

        static MediaType fromFileName(String fileName) {
            for (ImageType type : values()) {
                if (fileName.endsWith("." + type.extension)) {
                    return type.mediaType;
                }
            }
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private final Path root;
    private final VehicleImageRepository images;
    private final VehicleRepository vehicles;

    public VehicleImageService(@Value("${app.upload.dir}") String uploadDir,
                        VehicleImageRepository images,
                        VehicleRepository vehicles) {
        this.root = Path.of(uploadDir).resolve("vehicle-images").toAbsolutePath().normalize();
        this.images = images;
        this.vehicles = vehicles;
    }

    @PostConstruct
    void init() throws IOException {
        Files.createDirectories(root);
    }

    @Transactional
    public List<ImageResponse> store(Long vehicleId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No files provided");
        }
        if (files.size() > MAX_FILES_PER_REQUEST) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "At most " + MAX_FILES_PER_REQUEST + " images per request");
        }
        if (!vehicles.existsById(vehicleId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
        }

        // Validate everything first, so nothing is written if one file is bad.
        List<ImageType> types = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empty file");
            }
            if (file.getSize() > MAX_FILE_SIZE_BYTES) {
                throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE,
                        "Each image must be at most 2 MB");
            }
            types.add(detectType(file));
        }

        Vehicle vehicle = vehicles.getReferenceById(vehicleId);
        boolean assignThumbnail = !images.existsByVehicleAndThumbnailTrue(vehicle);

        List<Path> written = new ArrayList<>();
        try {
            List<VehicleImage> entities = new ArrayList<>();
            for (int i = 0; i < files.size(); i++) {
                String storedName = UUID.randomUUID() + "." + types.get(i).extension;
                Path target = root.resolve(storedName).normalize();
                try (InputStream in = files.get(i).getInputStream()) {
                    Files.copy(in, target);
                }
                written.add(target);
                // first image becomes the thumbnail if the vehicle has none yet
                entities.add(new VehicleImage(vehicle, storedName, assignThumbnail && i == 0));
            }
            return images.saveAllAndFlush(entities).stream()
                    .map(e -> new ImageResponse(e.getImageId(), Boolean.TRUE.equals(e.getThumbnail())))
                    .toList();
        } catch (IOException e) {
            deleteQuietly(written);
            throw new UncheckedIOException(e);
        } catch (RuntimeException e) {
            deleteQuietly(written);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public ImageFile load(Long imageId) {
        VehicleImage image = images.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String name = image.getImagePath();
        Path path = root.resolve(name).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new ImageFile(new PathResource(path), ImageType.fromFileName(name));
    }

    /** Detects the real type from the file's first bytes. The client-sent type is not trusted. */
    private static ImageType detectType(MultipartFile file) {
        byte[] h;
        try (InputStream in = file.getInputStream()) {
            h = in.readNBytes(12);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (matches(h, 0, 0xFF, 0xD8, 0xFF)) {
            return ImageType.JPEG;
        }
        if (matches(h, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
            return ImageType.PNG;
        }
        if (matches(h, 0, 'G', 'I', 'F', '8') && (matches(h, 4, '7', 'a') || matches(h, 4, '9', 'a'))) {
            return ImageType.GIF;
        }
        if (matches(h, 0, 'R', 'I', 'F', 'F') && matches(h, 8, 'W', 'E', 'B', 'P')) {
            return ImageType.WEBP;
        }
        throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Allowed types: JPEG, PNG, GIF, WebP");
    }

    private static boolean matches(byte[] data, int offset, int... expected) {
        if (data.length < offset + expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if ((data[offset + i] & 0xFF) != expected[i]) {
                return false;
            }
        }
        return true;
    }

    private static void deleteQuietly(List<Path> paths) {
        for (Path path : paths) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException ignored) {
                // nothing more we can do
            }
        }
    }
}