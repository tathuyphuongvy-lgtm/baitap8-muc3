package vn.iotstar.storage;

import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.catalog.CatalogException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class FileSystemStorageService {
    private static final Logger LOGGER = LoggerFactory.getLogger(FileSystemStorageService.class);
    private static final Pattern GENERATED_NAME = Pattern.compile("p[0-9a-f-]{36}\\.(?i:png|jpe?g)");
    private static final long MAX_PIXELS = 12_000_000;

    private final Path root;

    public FileSystemStorageService(StorageProperties properties) {
        this.root = properties.location().toAbsolutePath().normalize();
    }

    public void init() throws IOException {
        Files.createDirectories(root);
    }

    public String store(MultipartFile file) {
        byte[] bytes;
        String canonicalExtension;
        try {
            bytes = file.getBytes();
            canonicalExtension = verifyImage(bytes);
        } catch (IOException | IllegalArgumentException exception) {
            throw invalidImage();
        }

        String originalExtension = FilenameUtils.getExtension(file.getOriginalFilename());
        String extension = matchesFormat(originalExtension, canonicalExtension) ? originalExtension : canonicalExtension;
        String filename = "p" + UUID.randomUUID() + "." + extension;
        Path destination = root.resolve(filename);
        boolean created = false;
        try (var output = Files.newOutputStream(destination, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            created = true;
            output.write(bytes);
        } catch (IOException exception) {
            if (created) {
                remove(filename);
            }
            throw new CatalogException(HttpStatus.INTERNAL_SERVER_ERROR, "Không lưu được ảnh.");
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    remove(filename);
                }
            }
        });
        return filename;
    }

    public void deleteAfterCommit(String filename) {
        if (filename == null) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                remove(filename);
            }
        });
    }

    public StoredImage load(String filename) {
        if (!GENERATED_NAME.matcher(filename).matches()) {
            throw missingImage();
        }
        Path file = root.resolve(filename);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw missingImage();
        }
        try {
            MediaType type = filename.toLowerCase(Locale.ROOT).endsWith(".png")
                    ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
            return new StoredImage(type, Files.readAllBytes(file));
        } catch (IOException exception) {
            throw missingImage();
        }
    }

    private boolean matchesFormat(String originalExtension, String canonicalExtension) {
        return originalExtension != null && (originalExtension.equalsIgnoreCase(canonicalExtension)
                || (canonicalExtension.equals("jpg") && originalExtension.equalsIgnoreCase("jpeg")));
    }

    private void remove(String filename) {
        if (!GENERATED_NAME.matcher(filename).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(filename));
        } catch (IOException exception) {
            LOGGER.warn("Could not remove unused image {}", filename, exception);
        }
    }

    private String verifyImage(byte[] bytes) throws IOException {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw invalidImage();
            }
            ImageReader reader = readers.next();
            try {
                String extension = switch (reader.getFormatName()) {
                    case "JPEG" -> "jpg";
                    case "png" -> "png";
                    default -> throw invalidImage();
                };
                reader.setInput(input, true, true);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > MAX_PIXELS) {
                    throw new CatalogException(HttpStatus.BAD_REQUEST, "Ảnh tối đa 12 megapixel.");
                }
                reader.read(0);
                return extension;
            } finally {
                reader.dispose();
            }
        }
    }

    private CatalogException invalidImage() {
        return new CatalogException(HttpStatus.BAD_REQUEST, "Chọn tệp ảnh PNG hoặc JPEG hợp lệ.");
    }

    private CatalogException missingImage() {
        return new CatalogException(HttpStatus.NOT_FOUND, "Không tìm thấy ảnh.");
    }

    public record StoredImage(MediaType type, byte[] bytes) {}
}
