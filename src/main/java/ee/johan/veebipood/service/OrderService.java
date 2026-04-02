package ee.johan.veebipood.service;

import ee.johan.veebipood.dto.*;
import ee.johan.veebipood.entity.Order;
import ee.johan.veebipood.entity.OrderRow;
import ee.johan.veebipood.entity.Person;
import ee.johan.veebipood.entity.Product;
import ee.johan.veebipood.repository.OrderRepository;
import ee.johan.veebipood.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final RestTemplate restTemplate;

    @Value("${everypay.prefix}")
    private String orderPrefix;

    public Order saveOrder(List<OrderRowDto> orderRows, Long personId) {
        Order order = new Order();
        Person person = new Person();

        person.setId(personId);

//        order.setOrderRows(orderRows);
        order.setCreated(new Date());
        order.setPerson(person);
        calculateOrderTotalAndSaveOrderRows(order, orderRows);
        order.setPaymentState(PaymentState.initial);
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

    public List<ParcelMachine> getParcelMachines(String country) {
        String url = "https://www.omniva.ee/locations.json";
        ParcelMachine[] response = restTemplate.exchange(url, HttpMethod.GET, null, ParcelMachine[].class).getBody();

        return Arrays.stream(response).filter(e -> e.getA0_NAME().equals(country)).toList();
    }

    public PaymentLink pay(double total, Long id) {
        String url = "https://igw-demo.every-pay.com/api/v4/payments/oneoff";

        EveryPayBody body = new EveryPayBody();
        body.setAccount_name("EUR3D1"); // konto kuhu raha l2heb
        body.setTimestamp(ZonedDateTime.now().toString());
        body.setAmount(total); // kui on suurem, kui 7k, siis viskab errori, 7k default saab muuta
        body.setOrder_reference(orderPrefix + id);
        body.setCustomer_url("https://java-veebipood-front.onrender.com");
        body.setApi_username("e36eb40f5ec87fa2");
        body.setNonce("dfwaaw" + ZonedDateTime.now() + id); // turvaelement et ei oleks topelt p2ringuid

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("e36eb40f5ec87fa2", "7b91a3b9e1b74524c2e9fc282f8ac8cd");
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity entity = new HttpEntity(body, headers);
        EveryPayResponse response = restTemplate.exchange(url, HttpMethod.POST, entity, EveryPayResponse.class).getBody();

        return new PaymentLink(response.getPayment_link());
    }

    public Order checkPayment(String orderReference, String paymentReference) {
        Long orderId = Long.parseLong(orderReference.replace(orderPrefix, ""));
        Order order = orderRepository.findById(orderId).orElseThrow();

        String url = "https://igw-demo.every-pay.com/api/v4/payments/" + paymentReference + "?api_username=e36eb40f5ec87fa2&detailed=false";

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("e36eb40f5ec87fa2", "7b91a3b9e1b74524c2e9fc282f8ac8cd");
        HttpEntity entity = new HttpEntity<>(headers);

        CheckPaymentResponse response = restTemplate.exchange(url, HttpMethod.GET, entity, CheckPaymentResponse.class).getBody();

        if (!orderReference.equals(response.getOrder_reference())) {
            throw new RuntimeException("Order reference does not match");
        }

        order.setPaymentState(PaymentState.valueOf(response.getPayment_state()));

        return orderRepository.save(order);
    }
}
