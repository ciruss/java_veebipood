package ee.johan.veebipood.service;

import ee.johan.veebipood.dto.OrderRowDto;
import ee.johan.veebipood.entity.Order;
import ee.johan.veebipood.entity.OrderRow;
import ee.johan.veebipood.entity.Person;
import ee.johan.veebipood.entity.Product;
import ee.johan.veebipood.repository.OrderRepository;
import ee.johan.veebipood.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public Order saveOrder(List<OrderRowDto> orderRows, Long personId) {
        Order order = new Order();
        Person person = new Person();

        person.setId(personId);

//        order.setOrderRows(orderRows);
        order.setCreated(new Date());
        order.setPerson(person);
        calculateOrderTotalAndSaveOrderRows(order, orderRows);
        return orderRepository.save(order);
    }

    private void calculateOrderTotalAndSaveOrderRows(Order order, List<OrderRowDto> orderRows) {
        double sum = 0;
        List<OrderRow> orderRowsList = new ArrayList<>();

        for (OrderRowDto orderRow : orderRows) {
            Product dbProduct = productRepository.findById(orderRow.productId()).orElseThrow();
            OrderRow orderRowEntity = new OrderRow();

            sum += orderRow.quantity() * dbProduct.getPrice();

            if (orderRow.quantity() <= 0) {
                throw new RuntimeException("Quantity can't be 0 or negative");
            }

            orderRowEntity.setProduct(dbProduct);
            orderRowEntity.setQuantity(orderRow.quantity());
            orderRowsList.add(orderRowEntity);
        }

        order.setTotal(sum);
        order.setOrderRows(orderRowsList);
    }
}
