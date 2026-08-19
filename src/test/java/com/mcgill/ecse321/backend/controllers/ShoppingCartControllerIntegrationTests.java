package com.mcgill.ecse321.backend.controllers;


import com.mcgill.ecse321.backend.dto.requests.AddCartItemRequestDto;
import com.mcgill.ecse321.backend.dto.requests.UpdateCartItemQuantityRequestDto;
import com.mcgill.ecse321.backend.dto.response.ShoppingCartDto;
import com.mcgill.ecse321.backend.model.Customer;
import com.mcgill.ecse321.backend.model.Product;
import com.mcgill.ecse321.backend.model.ShoppingCart;
import com.mcgill.ecse321.backend.repository.CartItemRepository;
import com.mcgill.ecse321.backend.repository.CustomerRepository;
import com.mcgill.ecse321.backend.repository.ProductRepository;
import com.mcgill.ecse321.backend.repository.ShoppingCartRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;


import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ShoppingCartControllerIntegrationTests {


    @Autowired
    private TestRestTemplate client;


    @Autowired
    private CustomerRepository customerRepository;


    @Autowired
    private ProductRepository productRepository;


    @Autowired
    private ShoppingCartRepository shoppingCartRepository;


    @Autowired
    private CartItemRepository cartItemRepository;


    private final String VALID_EMAIL = "customer@mail.com";
    private final String VALID_PASSWORD = "password123";
    private final String VALID_NAME = "Yanick";
    private final String VALID_PRODUCT_NAME = "Shirt";
    private final String VALID_PRODUCT_DESCRIPTION = "Cotton shirt";
    private final double VALID_PRODUCT_PRICE = 20.0;
    private final int VALID_PRODUCT_STOCK = 10;
    private final String VALID_PRODUCT_SIZE = "M";
    private final String VALID_PRODUCT_COLOR = "Blue";
    private final String VALID_PRODUCT_CATEGORY = "Top";


    private int validCustomerId;
    private int validProductId;
    private int validCartItemId;


    @Test
    @Order(1)
    public void testGetCartValid() {
        cartItemRepository.deleteAll();
        customerRepository.deleteAll();
        shoppingCartRepository.deleteAll();
        productRepository.deleteAll();


        Customer customer = new Customer(VALID_EMAIL, VALID_PASSWORD, VALID_NAME);
        customer.setCart(new ShoppingCart());
        customer = customerRepository.save(customer);


        Product product = new Product(
                VALID_PRODUCT_NAME,
                VALID_PRODUCT_DESCRIPTION,
                VALID_PRODUCT_PRICE,
                VALID_PRODUCT_STOCK,
                VALID_PRODUCT_SIZE,
                VALID_PRODUCT_COLOR,
                VALID_PRODUCT_CATEGORY
        );
        product = productRepository.save(product);


        validCustomerId = customer.getId();
        validProductId = product.getId();


        ResponseEntity<ShoppingCartDto> response =
                client.getForEntity("/api/customers/" + validCustomerId + "/cart?requesterId=" + validCustomerId, ShoppingCartDto.class);


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ShoppingCartDto cart = response.getBody();
        assertNotNull(cart);
        assertTrue(cart.getId() > 0);
        assertNotNull(cart.getCartItems());
        assertEquals(0, cart.getCartItems().size());
    }


    @Test
    @Order(2)
    public void testAddItemToCartValid() {
        AddCartItemRequestDto request = new AddCartItemRequestDto();
        request.setProductId(validProductId);
        request.setQuantity(3);


        ResponseEntity<ShoppingCartDto> response =
                client.postForEntity("/api/customers/" + validCustomerId + "/cart/items?requesterId=" + validCustomerId, request, ShoppingCartDto.class);


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ShoppingCartDto cart = response.getBody();
        assertNotNull(cart);
        assertNotNull(cart.getCartItems());
        assertEquals(1, cart.getCartItems().size());
        assertEquals(3, cart.getCartItems().get(0).getQuantity());
        assertEquals(validProductId, cart.getCartItems().get(0).getProductId());
        assertEquals(VALID_PRODUCT_NAME, cart.getCartItems().get(0).getProductName());
        assertEquals(VALID_PRODUCT_PRICE, cart.getCartItems().get(0).getPrice());
        assertEquals(VALID_PRODUCT_STOCK, cart.getCartItems().get(0).getAvailableQuantity());


        validCartItemId = cart.getCartItems().get(0).getId();
    }


    @Test
    @Order(3)
    public void testGetCartAfterAddingItem() {
        ResponseEntity<ShoppingCartDto> response =
                client.getForEntity("/api/customers/" + validCustomerId + "/cart?requesterId=" + validCustomerId, ShoppingCartDto.class);


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ShoppingCartDto cart = response.getBody();
        assertNotNull(cart);
        assertNotNull(cart.getCartItems());
        assertEquals(1, cart.getCartItems().size());
        assertEquals(validCartItemId, cart.getCartItems().get(0).getId());
        assertEquals(3, cart.getCartItems().get(0).getQuantity());
        assertEquals(VALID_PRODUCT_NAME, cart.getCartItems().get(0).getProductName());
                assertEquals(VALID_PRODUCT_STOCK, cart.getCartItems().get(0).getAvailableQuantity());
    }


    @Test
    @Order(4)
    public void testAddItemToCartExceedsStock() {
        AddCartItemRequestDto request = new AddCartItemRequestDto();
        request.setProductId(validProductId);
        request.setQuantity(50);


        ResponseEntity<String> response =
                client.postForEntity("/api/customers/" + validCustomerId + "/cart/items?requesterId=" + validCustomerId, request, String.class);


        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }


        @Test
        @Order(5)
        public void testUpdateItemQuantityValid() {
                UpdateCartItemQuantityRequestDto request = new UpdateCartItemQuantityRequestDto();
                request.setQuantity(5);

                ResponseEntity<ShoppingCartDto> response = client.exchange(
                                "/api/customers/" + validCustomerId + "/cart/items/" + validCartItemId + "?requesterId=" + validCustomerId,
                                HttpMethod.PATCH,
                                new HttpEntity<>(request),
                                ShoppingCartDto.class
                );

                assertNotNull(response);
                assertEquals(HttpStatus.OK, response.getStatusCode());

                ShoppingCartDto cart = response.getBody();
                assertNotNull(cart);
                assertNotNull(cart.getCartItems());
                assertEquals(1, cart.getCartItems().size());
                assertEquals(5, cart.getCartItems().get(0).getQuantity());
        }

        @Test
        @Order(6)
        public void testUpdateItemQuantityRemoveOnZero() {
                UpdateCartItemQuantityRequestDto request = new UpdateCartItemQuantityRequestDto();
                request.setQuantity(0);

                ResponseEntity<ShoppingCartDto> response = client.exchange(
                                "/api/customers/" + validCustomerId + "/cart/items/" + validCartItemId + "?requesterId=" + validCustomerId,
                                HttpMethod.PATCH,
                                new HttpEntity<>(request),
                                ShoppingCartDto.class
                );

                assertNotNull(response);
                assertEquals(HttpStatus.OK, response.getStatusCode());

                ShoppingCartDto cart = response.getBody();
                assertNotNull(cart);
                assertNotNull(cart.getCartItems());
                assertEquals(0, cart.getCartItems().size());
        }

        @Test
        @Order(7)
        public void testRemoveItemFromCartValid() {
        AddCartItemRequestDto request = new AddCartItemRequestDto();
        request.setProductId(validProductId);
        request.setQuantity(1);

        ResponseEntity<ShoppingCartDto> addResponse = client.postForEntity(
                "/api/customers/" + validCustomerId + "/cart/items?requesterId=" + validCustomerId,
                request,
                ShoppingCartDto.class
        );

        assertNotNull(addResponse);
        assertEquals(HttpStatus.OK, addResponse.getStatusCode());
        assertNotNull(addResponse.getBody());
        assertNotNull(addResponse.getBody().getCartItems());
        assertEquals(1, addResponse.getBody().getCartItems().size());
        validCartItemId = addResponse.getBody().getCartItems().get(0).getId();

        ResponseEntity<ShoppingCartDto> response = client.exchange(
                "/api/customers/" + validCustomerId + "/cart/items/" + validCartItemId + "?requesterId=" + validCustomerId,
                HttpMethod.DELETE,
                null,
                ShoppingCartDto.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ShoppingCartDto cart = response.getBody();
        assertNotNull(cart);
        assertNotNull(cart.getCartItems());
        assertEquals(0, cart.getCartItems().size());
    }


        @Test
        @Order(8)
        public void testRemoveItemFromCartInvalidId() {
        ResponseEntity<String> response = client.exchange(
                "/api/customers/" + validCustomerId + "/cart/items/999?requesterId=" + validCustomerId,
                HttpMethod.DELETE,
                null,
                String.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }


        @Test
        @Order(9)
        public void testClearCartValid() {
        AddCartItemRequestDto request = new AddCartItemRequestDto();
        request.setProductId(validProductId);
        request.setQuantity(2);


        ResponseEntity<ShoppingCartDto> addResponse =
                client.postForEntity("/api/customers/" + validCustomerId + "/cart/items?requesterId=" + validCustomerId, request, ShoppingCartDto.class);


        assertNotNull(addResponse);
        assertEquals(HttpStatus.OK, addResponse.getStatusCode());


        ResponseEntity<ShoppingCartDto> response = client.exchange(
                "/api/customers/" + validCustomerId + "/cart/items?requesterId=" + validCustomerId,
                HttpMethod.DELETE,
                null,
                ShoppingCartDto.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());


        ShoppingCartDto cart = response.getBody();
        assertNotNull(cart);
        assertNotNull(cart.getCartItems());
        assertEquals(0, cart.getCartItems().size());
    }


        @Test
        @Order(10)
        public void testGetCartInvalidCustomer() {
        // Use a valid requester attempting to access another/non-existent customer's cart
        Customer requester = new Customer("requester@mail.com", VALID_PASSWORD, VALID_NAME);
        requester.setCart(new ShoppingCart());
        requester = customerRepository.save(requester);

        ResponseEntity<String> response =
                client.getForEntity("/api/customers/999/cart?requesterId=" + requester.getId(), String.class);


        assertNotNull(response);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }


        @Test
        @Order(11)
        public void testClearCartInvalidCustomer() {
        Customer requester = new Customer("requester2@mail.com", VALID_PASSWORD, VALID_NAME);
        requester.setCart(new ShoppingCart());
        requester = customerRepository.save(requester);

        ResponseEntity<String> response = client.exchange(
                "/api/customers/999/cart/items?requesterId=" + requester.getId(),
                HttpMethod.DELETE,
                null,
                String.class
        );


        assertNotNull(response);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}



