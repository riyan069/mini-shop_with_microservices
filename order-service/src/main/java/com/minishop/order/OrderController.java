package com.minishop.order;

import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository repo;
    private final RestClient productClient;
    private final RabbitTemplate rabbit;

    @PostMapping
    public Order create(@RequestBody OrderRequest req) {
        if (req.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1");
        }

        ProductDto product;
        try {
            product = productClient.get()
                    .uri("/products/{id}", req.productId())
                    .retrieve()
                    .body(ProductDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable");
        }

        Order order = new Order(null, product.id(), product.name(),
                req.quantity(), product.price() * req.quantity(), "PENDING");
        Order saved = repo.save(order);

        rabbit.convertAndSend(RabbitConfig.EXCHANGE, "order.created",
                saved.getId() + "," + saved.getTotal());
        return saved;
    }

    @GetMapping
    public List<Order> all() {
        return repo.findAll();
    }
}
