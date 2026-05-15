package ee.johan.veebipood.service;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import ee.johan.veebipood.entity.Product;
import ee.johan.veebipood.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class CacheService {

    private final ProductRepository productRepository;

    private LoadingCache<Long, Product> productCache = CacheBuilder.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(10, TimeUnit.SECONDS)
            .build(
                    new CacheLoader<Long, Product>() {
                        @Override
                        public Product load(Long key) {
                            // kui caches pole, siis tehakse see koht
                            System.out.println("Votan andmebaasist");
                            return productRepository.findById(key).orElseThrow();
                        }
                    });

    // tuleb p2ring sisse
    public Product getProduct(Long id) throws ExecutionException {
        // saadtakse cache sisse ID, kui on olemas, v2ljastatakse cachest, kui ei ole, tehakse andmebaasi p2ring
        System.out.println("Votan toodet");
        return productCache.get(id);
    }

    public void deleteFromCache(Long id) {
        productCache.invalidate(id);
    }

    public void updateProduct(Product product) {
        productCache.put(product.getId(), product);
    }
}
