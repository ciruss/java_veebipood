package ee.johan.veebipood.controller;

import ee.johan.veebipood.dto.OrderRowDto;
import ee.johan.veebipood.dto.ParcelMachine;
import ee.johan.veebipood.dto.PaymentLink;
import ee.johan.veebipood.entity.Order;
import ee.johan.veebipood.repository.OrderRepository;
import ee.johan.veebipood.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    @GetMapping("orders")
    public List<Order> getOrders() {
        return orderRepository.findAll();
    }

    @GetMapping("my-orders")
    public List<Order> getPersonOrders() {
        Long personId = Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
        return orderRepository.findByPersonId(personId);
    }

    // success- https://example.com/?order_reference=dadwdjjj9&payment_reference=852add52c107f438d2e660d94c32e50af7fb7b7fc3c892ea5743264fae9d84f4
    // fail-  https://example.com/?order_reference=dadwdjjj10&payment_reference=453ace94c682329ac032ee9fed3779c7127129df35ba1fd4ad04e4e543e3b79e

    @PostMapping("orders")
    public PaymentLink addOrder(@RequestBody List<OrderRowDto> orderRows) {
        Long personId = Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
        Order order = orderService.saveOrder(orderRows, personId);
        //enne maksmist salvestamine:
        // 1. et saaks k2tte ID
        // 2. kui raha l2heb maha aga see makstud info ei joua meieni

        return orderService.pay(order.getTotal(), order.getId());
    }

    @PatchMapping("check-payment")
    public Order checkPayment(@RequestParam String orderReference, String paymentReference) {
        return orderService.checkPayment(orderReference, paymentReference);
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
