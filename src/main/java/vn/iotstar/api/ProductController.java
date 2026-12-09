package vn.iotstar.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.iotstar.storage.FileSystemStorageService;

@RestController
@RequestMapping("/admin/products")
public class ProductController {
    private final FileSystemStorageService storage;

    public ProductController(FileSystemStorageService storage) {
        this.storage = storage;
    }

    @GetMapping(value = "/images/{filename}", produces = {MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_JPEG_VALUE})
    public ResponseEntity<byte[]> image(@PathVariable String filename) {
        var image = storage.load(filename);
        return ResponseEntity.ok().contentType(image.type())
                .header("X-Content-Type-Options", "nosniff").body(image.bytes());
    }
}
