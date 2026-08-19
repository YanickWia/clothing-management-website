package com.mcgill.ecse321.backend.controllers;

import com.mcgill.ecse321.backend.dto.requests.AddCartItemRequestDto;
import com.mcgill.ecse321.backend.dto.requests.UpdateCartItemQuantityRequestDto;
import com.mcgill.ecse321.backend.dto.response.CartItemDto;
import com.mcgill.ecse321.backend.dto.response.ShoppingCartDto;
import com.mcgill.ecse321.backend.model.CartItem;
import com.mcgill.ecse321.backend.model.ShoppingCart;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import com.mcgill.ecse321.backend.services.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers/{customerId}/cart")
public class ShoppingCartController {

  @Autowired
  private ShoppingCartService shoppingCartService;

  @Autowired
  private AuthorizationService authorizationService;

  @GetMapping
  public ResponseEntity<ShoppingCartDto> getCart(@PathVariable int customerId,
                                                 @RequestParam int requesterId) {
    authorizationService.requireCustomerForId(requesterId, customerId);
    ShoppingCart cart = shoppingCartService.getCartByCustomerId(customerId);
    return ResponseEntity.ok(convertToDto(cart));
  }

  @PostMapping("/items")
  public ResponseEntity<ShoppingCartDto> addItemToCart(@PathVariable int customerId,
                                                       @RequestParam int requesterId,
                                                       @RequestBody AddCartItemRequestDto request) {
    authorizationService.requireCustomerForId(requesterId, customerId);
    ShoppingCart cart = shoppingCartService.addItemToCart(
        customerId, request.getProductId(), request.getQuantity());
    return ResponseEntity.ok(convertToDto(cart));
  }

  @DeleteMapping("/items/{itemId}")
  public ResponseEntity<ShoppingCartDto> removeItemFromCart(@PathVariable int customerId,
                                                            @RequestParam int requesterId,
                                                            @PathVariable int itemId) {
    authorizationService.requireCustomerForId(requesterId, customerId);
    ShoppingCart cart = shoppingCartService.removeItemFromCart(customerId, itemId);
    return ResponseEntity.ok(convertToDto(cart));
  }

  @PatchMapping("/items/{itemId}")
  public ResponseEntity<ShoppingCartDto> updateItemQuantity(@PathVariable int customerId,
                                                            @RequestParam int requesterId,
                                                            @PathVariable int itemId,
                                                            @RequestBody UpdateCartItemQuantityRequestDto request) {
    authorizationService.requireCustomerForId(requesterId, customerId);
    ShoppingCart cart = shoppingCartService.updateItemQuantity(customerId, itemId, request.getQuantity());
    return ResponseEntity.ok(convertToDto(cart));
  }

  @DeleteMapping("/items")
  public ResponseEntity<ShoppingCartDto> clearCart(@PathVariable int customerId,
                                                   @RequestParam int requesterId) {
    authorizationService.requireCustomerForId(requesterId, customerId);
    ShoppingCart cart = shoppingCartService.clearCart(customerId);
    return ResponseEntity.ok(convertToDto(cart));
  }



  private ShoppingCartDto convertToDto(ShoppingCart cart) {
    List<CartItemDto> items = cart.getCartItems().stream()
        .map(this::convertItemToDto)
        .collect(Collectors.toList());

    return new ShoppingCartDto(cart.getId(), items);
  }

  private CartItemDto convertItemToDto(CartItem item) {
    return new CartItemDto(
            item.getId(),
            item.getQuantity(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getProduct().getPrice(),

            //Add the following item details for cart to display
            item.getProduct().getDescription(),
            item.getProduct().getColor(),
            item.getProduct().getSize(),
            item.getProduct().getAvailableQuantity()
    );
  }
}
