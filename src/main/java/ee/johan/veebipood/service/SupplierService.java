package ee.johan.veebipood.service;

import ee.johan.veebipood.dto.Supplier1Product;
import ee.johan.veebipood.dto.Supplier2Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final RestTemplate restTemplate;

    public List<Supplier1Product> getSupplier1Products() {
        String url = "https://fakestoreapi.com/products";
        Supplier1Product[] response = restTemplate.exchange(url, HttpMethod.GET, null, Supplier1Product[].class).getBody();

        return Arrays.stream(response)
                .filter(product -> product.getRating().getRate() > 3.0)
                .toList();
    }

    public List<Supplier2Product> getSupplier2Products() {
        String url = "https://api.escuelajs.co/api/v1/products";
        Supplier2Product[] response = restTemplate.exchange(url, HttpMethod.GET, null, Supplier2Product[].class).getBody();

        return Arrays.stream(response)
                .filter(product -> product.getCreationAt().equals(product.getCategory().getCreationAt()))
                .toList();
    }
}
