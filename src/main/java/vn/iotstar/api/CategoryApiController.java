package vn.iotstar.api;

import io.swagger.annotations.ApiParam;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.catalog.CatalogViews.CategoryView;
import vn.iotstar.catalog.CategoryService;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryApiController {
    private final CategoryService categories;

    public CategoryApiController(CategoryService categories) {
        this.categories = categories;
    }

    @GetMapping
    public Response<List<CategoryView>> getAllCategory() {
        return Response.ok("Thành công", categories.list());
    }

    @PostMapping("/getCategory")
    public Response<CategoryView> getCategory(@ApiParam(example = "1") @RequestParam("id") Long id) {
        return Response.ok("Thành công", categories.get(id));
    }

    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<CategoryView> addCategory(
            @ApiParam(example = "Quần Áo Trẻ em") @RequestParam("categoryName") String categoryName,
            @RequestPart(name = "icon", required = false) MultipartFile icon) {
        return Response.ok("Thành công", categories.add(categoryName, icon));
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<CategoryView> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @ApiParam(example = "Quần Áo Trẻ em 2") @RequestParam("categoryName") String categoryName,
            @RequestPart(name = "icon", required = false) MultipartFile icon) {
        return Response.ok("Cập nhật Thành công", categories.update(categoryId, categoryName, icon));
    }

    @DeleteMapping("/deleteCategory")
    public Response<CategoryView> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        return Response.ok("Xóa Thành công", categories.delete(categoryId));
    }
}
