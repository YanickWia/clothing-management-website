package com.mcgill.ecse321.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcgill.ecse321.backend.dto.requests.AddCartItemRequestDto;
import com.mcgill.ecse321.backend.dto.requests.UpdateCartItemQuantityRequestDto;
import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.GlobalExceptionHandler;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.CartItem;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Product;
import com.mcgill.ecse321.backend.model.ShoppingCart;
import com.mcgill.ecse321.backend.services.Helpers.AuthorizationService;
import com.mcgill.ecse321.backend.services.ShoppingCartService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ShoppingCartController.class)
@Import(GlobalExceptionHandler.class)
public class ShoppingCartControllerTests {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockBean
  private ShoppingCartService shoppingCartService;

  @MockBean
  private AuthorizationService authorizationService;

  @Test
  public void testGetCart_Success() throws Exception {
    ShoppingCart cart = createCartWithItem(2);

    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.getCartByCustomerId(1)).thenReturn(cart);

    mockMvc.perform(get("/api/customers/1/cart?requesterId=1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.cartItems.length()").value(1))
        .andExpect(jsonPath("$.cartItems[0].quantity").value(2))
        .andExpect(jsonPath("$.cartItems[0].productName").value("Shirt"))
        .andExpect(jsonPath("$.cartItems[0].price").value(20.0))
        .andExpect(jsonPath("$.cartItems[0].availableQuantity").value(10));
  }

  @Test
  public void testGetCart_BadRequest() throws Exception {
    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.getCartByCustomerId(1))
      .thenThrow(new ResourceNotFoundException("Shopping cart not found for customer with id: 1"));

    mockMvc.perform(get("/api/customers/1/cart?requesterId=1"))
      .andExpect(status().isNotFound())
      .andExpect(jsonPath("$.status").value(404))
      .andExpect(jsonPath("$.error").value("Not Found"))
      .andExpect(jsonPath("$.message").value("Shopping cart not found for customer with id: 1"));
  }

  @Test
  public void testAddItemToCart_Success() throws Exception {
    AddCartItemRequestDto request = new AddCartItemRequestDto();
    request.setProductId(2);
    request.setQuantity(3);

    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.addItemToCart(1, 2, 3)).thenReturn(createCartWithItem(3));

    mockMvc.perform(post("/api/customers/1/cart/items?requesterId=1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.cartItems.length()").value(1))
        .andExpect(jsonPath("$.cartItems[0].quantity").value(3))
        .andExpect(jsonPath("$.cartItems[0].productName").value("Shirt"))
        .andExpect(jsonPath("$.cartItems[0].availableQuantity").value(10));
  }

  @Test
  public void testUpdateItemQuantity_Success() throws Exception {
    UpdateCartItemQuantityRequestDto request = new UpdateCartItemQuantityRequestDto();
    request.setQuantity(4);

    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.updateItemQuantity(1, 3, 4)).thenReturn(createCartWithItem(4));

    mockMvc.perform(patch("/api/customers/1/cart/items/3?requesterId=1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.cartItems.length()").value(1))
        .andExpect(jsonPath("$.cartItems[0].quantity").value(4));
  }

  @Test
  public void testUpdateItemQuantity_ExceedsStock() throws Exception {
    UpdateCartItemQuantityRequestDto request = new UpdateCartItemQuantityRequestDto();
    request.setQuantity(50);

    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.updateItemQuantity(1, 3, 50))
        .thenThrow(new BusinessRuleViolationException("Requested quantity exceeds available stock"));

    mockMvc.perform(patch("/api/customers/1/cart/items/3?requesterId=1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Requested quantity exceeds available stock"));
  }

  @Test
  public void testAddItemToCart_BadRequest() throws Exception {
    AddCartItemRequestDto request = new AddCartItemRequestDto();
    request.setProductId(2);
    request.setQuantity(50);

    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.addItemToCart(1, 2, 50))
      .thenThrow(new BusinessRuleViolationException("Requested quantity exceeds available stock"));

    mockMvc.perform(post("/api/customers/1/cart/items?requesterId=1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Requested quantity exceeds available stock"));
  }

  @Test
  public void testRemoveItemFromCart_Success() throws Exception {
    ShoppingCart emptyCart = new ShoppingCart();

    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.removeItemFromCart(1, 3)).thenReturn(emptyCart);

    mockMvc.perform(delete("/api/customers/1/cart/items/3?requesterId=1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.cartItems.length()").value(0));
  }

  @Test
  public void testRemoveItemFromCart_BadRequest() throws Exception {
    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.removeItemFromCart(1, 99))
      .thenThrow(new ResourceNotFoundException("Cart item not found with id: 99"));

    mockMvc.perform(delete("/api/customers/1/cart/items/99?requesterId=1"))
      .andExpect(status().isNotFound())
      .andExpect(jsonPath("$.status").value(404))
      .andExpect(jsonPath("$.error").value("Not Found"))
      .andExpect(jsonPath("$.message").value("Cart item not found with id: 99"));
  }

  @Test
  public void testClearCart_Success() throws Exception {
    ShoppingCart emptyCart = new ShoppingCart();

    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.clearCart(1)).thenReturn(emptyCart);

    mockMvc.perform(delete("/api/customers/1/cart/items?requesterId=1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.cartItems.length()").value(0));
  }

  @Test
  public void testClearCart_BadRequest() throws Exception {
    when(authorizationService.requireCustomerForId(1, 1)).thenReturn(new Customer());
    when(shoppingCartService.clearCart(1))
      .thenThrow(new ResourceNotFoundException("Shopping cart not found for customer with id: 1"));

    mockMvc.perform(delete("/api/customers/1/cart/items?requesterId=1"))
      .andExpect(status().isNotFound())
      .andExpect(jsonPath("$.status").value(404))
      .andExpect(jsonPath("$.error").value("Not Found"))
      .andExpect(jsonPath("$.message").value("Shopping cart not found for customer with id: 1"));
  }

  private ShoppingCart createCartWithItem(int quantity) {
    ShoppingCart cart = new ShoppingCart();
    Product product = new Product("Shirt", "Cotton shirt", 20.0, 10, "M", "Blue", "Top");
    cart.getCartItems().add(new CartItem(quantity, cart, product));
    return cart;
  }
}
