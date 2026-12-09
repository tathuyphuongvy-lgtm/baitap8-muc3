package vn.iotstar.api;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.catalog.CatalogViews.ProductView;
import vn.iotstar.catalog.ProductService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductApiController {
    private final ProductService products;

    public ProductApiController(ProductService products) {
        this.products = products;
    }

    @GetMapping
    public Response<List<ProductView>> getAllProduct() {
        return Response.ok("Thành công", products.list());
    }

    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<ProductView> addProduct(
            @RequestParam("productName") String productName,
            @RequestParam("unitPrice") BigDecimal unitPrice,
            @RequestParam("discount") BigDecimal discount,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") int quantity,
            @RequestParam("status") short status,
            @RequestPart(name = "imageFile", required = false) MultipartFile imageFile) {
        ProductService.Input input = new ProductService.Input(productName, quantity, unitPrice,
                description, discount, status, categoryId);
        return Response.ok("Thành công", products.add(input, imageFile));
    }
}
