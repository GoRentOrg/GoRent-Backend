package com.gorent.gorent.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Profile pictures: one square 256x256 JPEG per user at uploads/avatars/{userId}.jpg. */
@Service
public class AvatarService {
    private static final int SIZE = 256;
    private final Path dir;

    public AvatarService(@Value("${app.upload.dir}") String uploadDir) {
        this.dir = Path.of(uploadDir).resolve("avatars").toAbsolutePath().normalize();
    }

    private Path file(Long userId) { return dir.resolve(userId + ".jpg"); }

    public boolean has(Long userId) { return userId != null && Files.isRegularFile(file(userId)); }

    /** Cache-busting URL, or null when the user has no picture. */
    public String url(Long userId) {
        if (!has(userId)) return null;
        try { return "/avatar/" + userId + "?v=" + Files.getLastModifiedTime(file(userId)).toMillis(); }
        catch (IOException e) { return "/avatar/" + userId; }
    }

    public Path path(Long userId) { return has(userId) ? file(userId) : null; }

    public void save(Long userId, MultipartFile upload) {
        if (upload == null || upload.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a picture first");
        if (upload.getSize() > 5L * 1024 * 1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The picture must be smaller than 5 MB");
        BufferedImage src;
        try (InputStream in = upload.getInputStream()) {
            src = ImageIO.read(in);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That file is not a valid picture");
        }
        if (src == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a JPG, PNG or GIF picture");
        int side = Math.min(src.getWidth(), src.getHeight());
        BufferedImage crop = src.getSubimage((src.getWidth() - side) / 2, (src.getHeight() - side) / 2, side, side);
        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, SIZE, SIZE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(crop, 0, 0, SIZE, SIZE, null);
        g.dispose();
        try {
            Files.createDirectories(dir);
            if (!ImageIO.write(out, "jpg", file(userId).toFile())) throw new IOException("no jpg writer");
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the picture");
        }
    }

    public void delete(Long userId) {
        try { Files.deleteIfExists(file(userId)); } catch (IOException ignored) { }
    }
}
