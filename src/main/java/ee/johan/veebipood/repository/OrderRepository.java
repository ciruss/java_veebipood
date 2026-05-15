package ee.johan.veebipood.repository;

import ee.johan.veebipood.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByPersonId(Long personId);
}
