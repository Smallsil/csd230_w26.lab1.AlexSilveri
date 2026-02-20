package csd230.lab1.controllers;

import csd230.lab1.entities.CartEntity;
import csd230.lab1.entities.ProductEntity;
import csd230.lab1.repositories.CartEntityRepository;
import csd230.lab1.repositories.ProductEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Tag(name = "Cart REST API", description = "JSON API for managing shopping carts")
@RestController
@RequestMapping("/api/rest/carts")
@CrossOrigin(origins = "*")
public class CartRestController {

    private final CartEntityRepository cartRepository;
    private final ProductEntityRepository productRepository;

    public CartRestController(CartEntityRepository cartRepository, ProductEntityRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Operation(summary = "Get all carts as JSON")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public List<CartEntity> all() {
        return cartRepository.findAll();
    }

    @Operation(summary = "Get a single cart by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved cart"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    @GetMapping("/{id}")
    public CartEntity getCart(@PathVariable Long id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new CartNotFoundException(id));
    }

    @Operation(summary = "Create a new empty cart")
    @ApiResponse(responseCode = "200", description = "Successfully created cart")
    @PostMapping
    public CartEntity newCart() {
        CartEntity newCart = new CartEntity();
        return cartRepository.save(newCart);
    }

    @Operation(summary = "Add a product to cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully added product to cart"),
            @ApiResponse(responseCode = "404", description = "Cart or Product not found")
    })
    @PostMapping("/{cartId}/add-product/{productId}")
    public CartEntity addProductToCart(@PathVariable Long cartId, @PathVariable Long productId) {
        CartEntity cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException(cartId));

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        cart.addProduct(product);
        return cartRepository.save(cart);
    }

    @Operation(summary = "Remove a product from cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully removed product from cart"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    @DeleteMapping("/{cartId}/remove-product/{productId}")
    public CartEntity removeProductFromCart(@PathVariable Long cartId, @PathVariable Long productId) {
        CartEntity cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException(cartId));

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        cart.removeProduct(product);
        return cartRepository.save(cart);
    }

    @Operation(summary = "Get all products in a cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved products"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    @GetMapping("/{cartId}/products")
    public Set<ProductEntity> getCartProducts(@PathVariable Long cartId) {
        CartEntity cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException(cartId));
        return cart.getProducts();
    }

    @Operation(summary = "Clear all products from cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully cleared cart"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    @DeleteMapping("/{cartId}/clear")
    public CartEntity clearCart(@PathVariable Long cartId) {
        CartEntity cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException(cartId));

        // Create a copy of products to avoid concurrent modification
        Set<ProductEntity> products = Set.copyOf(cart.getProducts());
        for (ProductEntity product : products) {
            cart.removeProduct(product);
        }
        return cartRepository.save(cart);
    }

    @Operation(summary = "Delete a cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted cart"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    @DeleteMapping("/{id}")
    public void deleteCart(@PathVariable Long id) {
        if (!cartRepository.existsById(id)) {
            throw new CartNotFoundException(id);
        }
        cartRepository.deleteById(id);
    }
}