package ee.johan.veebipood.controller;

import ee.johan.veebipood.entity.Product;
import ee.johan.veebipood.repository.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"http://localhost:4200", "https://java-veebipood-front.onrender.com"})
@RestController
@AllArgsConstructor
public class ProductController {

    private ProductRepository productRepository;

//    @Autowired
//    public ProductController(ProductRepository productRepository) {
//        this.productRepository = productRepository;
//    }

    // default localhost:8080
    @GetMapping("products/admin")
    public List<Product> getAdminProducts(@RequestParam String searchTerm) {
        return productRepository.findByNameContainsIgnoreCaseOrderByIdAsc(searchTerm);
    }

    // Pageable --> automaatselt sellised parameetrid nagu page-1   size=10     sort=id,asc
    @GetMapping("products")
    public Page<Product> getProducts(@RequestParam(required = false) Long categoryId, Pageable pageable) {
        if (categoryId == null) {
            return productRepository.findByActiveTrue(pageable);
        } else {
            return productRepository.findByCategoryIdAndActiveTrue(pageable, categoryId);
        }
    }

    @GetMapping("products/{id}")
    public Product getOneProduct(@PathVariable Long id) {
        return productRepository.findById(id).orElseThrow();
    }

    @PostMapping("products")
    public Product addProduct(@RequestBody Product product) {
        if (product.getId() != null) {
            throw new RuntimeException("Cannot add product with ID");
        }
        return productRepository.save(product);
    }

    // localhost:8080/products/1
    @DeleteMapping("products/{id}")
    public List<Product> deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return productRepository.findAll();
    }

//    localhost:8080/products?id=1
//    @DeleteMapping("products")
//    public List<Product> deleteProduct(@RequestParam Long id) {
//        productRepository.deleteById(id);
//        return productRepository.findAll();
//    }

    @PutMapping("products")
    public Product editProduct(@RequestBody Product product) {
        if (product.getId() == null) {
            throw new RuntimeException("Cannot add product without ID");
        }
        return productRepository.save(product);
    }

    @PatchMapping("products-active")
    public List<Product> updateProductActiveState(@RequestParam Long id) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setActive(!product.isActive());
        productRepository.save(product);

        return productRepository.findAll();
    }
}
