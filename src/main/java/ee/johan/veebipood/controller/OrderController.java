package ee.johan.veebipood.controller;

import ee.johan.veebipood.dto.OrderRowDto;
import ee.johan.veebipood.dto.ParcelMachine;
import ee.johan.veebipood.entity.Order;
import ee.johan.veebipood.repository.OrderRepository;
import ee.johan.veebipood.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"http://localhost:4200", "https://java-veebipood-front.onrender.com"})
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    @GetMapping("orders")
    public List<Order> getOrders() {
        return orderRepository.findAll();
    }

    @PostMapping("orders")
    public Order addOrder(@RequestParam Long personId, @RequestBody List<OrderRowDto> orderRows) {
        return orderService.saveOrder(orderRows, personId);
    }

    @DeleteMapping("orders/{id}")
    public List<Order> deleteOrder(@PathVariable Long id) {
        orderRepository.deleteById(id);
        return orderRepository.findAll();
    }

    @GetMapping("parcelMachines")
    public List<ParcelMachine> getParcelMachines(@RequestParam String country) {
        return orderService.getParcelMachines(country);
    }
}
