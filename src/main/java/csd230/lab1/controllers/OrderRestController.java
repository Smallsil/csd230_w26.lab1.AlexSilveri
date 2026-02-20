package csd230.lab1.controllers;

import csd230.lab1.entities.OrderEntity;
import csd230.lab1.repositories.OrderEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Order REST API", description = "JSON API for managing orders")
@RestController
@RequestMapping("/api/rest/orders")
@CrossOrigin(origins = "*")
public class OrderRestController {

    private final OrderEntityRepository orderRepository;

    public OrderRestController(OrderEntityRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Operation(summary = "Get all orders as JSON")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public List<OrderEntity> all() {
        return orderRepository.findAll();
    }

    @Operation(summary = "Get a single order by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved order"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/{id}")
    public OrderEntity getOrder(@PathVariable Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Operation(summary = "Create a new order")
    @ApiResponse(responseCode = "200", description = "Successfully created order")
    @PostMapping
    public OrderEntity newOrder(@RequestBody OrderEntity newOrder) {
        return orderRepository.save(newOrder);
    }

    @Operation(summary = "Update or Replace an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated order"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PutMapping("/{id}")
    public OrderEntity replaceOrder(@RequestBody OrderEntity newOrder, @PathVariable Long id) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setTotalAmount(newOrder.getTotalAmount());
                    order.setOrderDate(newOrder.getOrderDate());
                    order.setProducts(newOrder.getProducts());
                    return orderRepository.save(order);
                })
                .orElseGet(() -> {
                    newOrder.setId(id);
                    return orderRepository.save(newOrder);
                });
    }

    @Operation(summary = "Delete an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted order"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @DeleteMapping("/{id}")
    public void deleteOrder(@PathVariable Long id) {
        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException(id);
        }
        orderRepository.deleteById(id);
    }
}