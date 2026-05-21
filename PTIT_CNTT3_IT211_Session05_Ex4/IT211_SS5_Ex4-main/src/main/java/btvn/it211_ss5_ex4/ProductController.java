package btvn.it211_ss5_ex4;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // 1. Lấy danh sách sản phẩm (Hỗ trợ phân trang & sắp xếp: GET /api/products?page=0&size=5)
    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return ResponseEntity.ok(products);
    }

    // 2. Lấy chi tiết sản phẩm theo ID (GET /api/products/{id})
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Optional<Product> product = productRepository.findById(id);

        return product.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 3. Thêm sản phẩm mới (POST /api/products)
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct); // 201 Created
    }

    // 4. Cập nhật toàn bộ sản phẩm (PUT /api/products/{id})
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateFull(@PathVariable Long id, @Valid @RequestBody Product productDetails) {
        // Kiểm tra xem id có tồn tại không
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build(); // 404 Not Found
        }

        // Giữ nguyên id cũ để ghi đè đúng bản ghi
        productDetails.setId(id);

        // Lưu cập nhật
        Product updatedProduct = productRepository.save(productDetails);
        return ResponseEntity.ok(updatedProduct); // 200 OK
    }

    // 5. Cập nhật một phần (PATCH /api/products/{id})
    @PatchMapping("/{id}")
    public ResponseEntity<Product> updatePartial(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        // Tìm product từ DB
        Optional<Product> optionalProduct = productRepository.findById(id);

        if (optionalProduct.isEmpty()) {
            return ResponseEntity.notFound().build(); // 404 Not Found
        }

        Product existingProduct = optionalProduct.get();

        // Duyệt updates, cập nhật giá trị tương ứng
        updates.forEach((key, value) -> {
            Field field = ReflectionUtils.findField(Product.class, key);
            if (field != null) {
                field.setAccessible(true);
                // Xử lý riêng biệt nếu trường gửi lên là số thập phân
                if (field.getType().equals(Double.class) || field.getType().equals(double.class)) {
                    ReflectionUtils.setField(field, existingProduct, Double.valueOf(value.toString()));
                } else {
                    ReflectionUtils.setField(field, existingProduct, value);
                }
            }
        });

        // Lưu lại product
        Product savedProduct = productRepository.save(existingProduct);
        return ResponseEntity.ok(savedProduct); // 200 OK
    }

    // 6. Xóa sản phẩm (DELETE /api/products/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // Kiểm tra tồn tại
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build(); // 404 Not Found
        }

        // Xóa bằng repository
        productRepository.deleteById(id);

        // Trả về 204 No Content
        return ResponseEntity.noContent().build();
    }
}