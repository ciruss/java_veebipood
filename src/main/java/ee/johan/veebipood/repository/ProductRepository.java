package ee.johan.veebipood.repository;

import ee.johan.veebipood.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// @NonNull ---> Spring Boot 4.0 errori "Non-null type argument is expected" parast
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    List<Product> findAllByCategoryId(Long id);

    List<Product> findByCategoryIdAndActiveTrue(Long id);

}
