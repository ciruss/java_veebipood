package ee.johan.veebipood.repository;

import ee.johan.veebipood.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// @NonNull ---> Spring Boot 4.0 errori "Non-null type argument is expected" parast
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByActiveTrue(Pageable pageable);

    Page<Product> findAllByCategoryId(Pageable pageable, Long id);

    Page<Product> findByCategoryIdAndActiveTrue(Pageable pageable, Long id);

    List<Product> findByNameContainsIgnoreCaseOrderByIdAsc(String searchTerm);
}
