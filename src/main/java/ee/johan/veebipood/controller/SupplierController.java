package ee.johan.veebipood.controller;

import ee.johan.veebipood.dto.Supplier1Product;
import ee.johan.veebipood.dto.Supplier2Product;
import ee.johan.veebipood.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = {"http://localhost:4200", "https://java-veebipood-front.onrender.com"})
@RestController
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping("supplier1")
    public List<Supplier1Product> getSupplier1Products() {
        return supplierService.getSupplier1Products();
    }

    @GetMapping("supplier2")
    public List<Supplier2Product> getSupplier2Products() {
        return supplierService.getSupplier2Products();
    }
}
