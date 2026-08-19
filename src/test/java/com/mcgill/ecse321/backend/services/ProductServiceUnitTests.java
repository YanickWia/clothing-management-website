package com.mcgill.ecse321.backend.services;


import com.mcgill.ecse321.backend.exception.BusinessRuleViolationException;
import com.mcgill.ecse321.backend.exception.ResourceNotFoundException;
import com.mcgill.ecse321.backend.model.Product;
import com.mcgill.ecse321.backend.repository.CartItemRepository;
import com.mcgill.ecse321.backend.repository.OrderItemRepository;
import com.mcgill.ecse321.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;


import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@SpringBootTest
public class ProductServiceUnitTests {


    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private ProductService productService;




    /*
    Test the creation of a valid product
    Product is created and properly saved in the repository with its respective attributes
     */
    @Test
    public void testCreateValidProduct() {
        String name = "Running Shirt";
        String description = "Lightweight running shirt";
        double price = 89.99;
        int availableQuantity = 15;
        String size = "M";
        String color = "Pink";
        String category = "Top";


        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));


        Product created = productService.createProduct(
                name, description, price, availableQuantity, size, color, category
        );


        assertNotNull(created);
        assertEquals(name, created.getName());
        assertEquals(price, created.getPrice());
        assertEquals(description, created.getDescription());


        assertEquals(availableQuantity, created.getAvailableQuantity());
        assertEquals(color, created.getColor());
        assertEquals(size, created.getSize());


        assertEquals(category, created.getCategory());
        verify(productRepository, times(1)).save(any(Product.class));
    }




    /*
    Testing the creation of product with an empty name
    This action is to be rejected and arg "Name cannot be empty" is to be thrown
     */
    @Test
    public void testCreateProductEmptyName() {
                BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                productService.createProduct(
                        "   ",
                        "Lightweight running shirt",
                        89.99,
                        15,
                        "M",
                        "Black",
                        "Top"
                )
        );


        assertEquals("Name cannot be empty", ex.getMessage());
        verify(productRepository, never()).save(any(Product.class));
    }




         /*
         When trying to retrieve a product via an invalid ID,
         the service should throw ResourceNotFoundException because the product does not exist.
         */
         @Test
         public void testGetProductByInvalidIdThrowsResourceNotFound() {
        int id = 42;
        Optional<Product> emptyResult = Optional.empty();
        when(productRepository.findById(id)).thenReturn(emptyResult);

                        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                        productService.getProductById(id)
                );

                assertEquals("Product not found with id: 42", ex.getMessage());
    }






    /*
    For some product with a valid associated ID
    We should be able to retrieve it with all its attributes intact via ID
     */
    @Test
    public void testGetProductByValidId() {
        int id = 1;
        Product product = new Product(
                "Running Shirt",
                "Lightweight running shirt",
                89.99,
                15,
                "M",
                "Black",
                "Top"
        );


        when(productRepository.findById(id)).thenReturn(Optional.of(product));


        Product found = productService.getProductById(id);


        assertNotNull(found);
        assertEquals("Running Shirt", found.getName());
        assertEquals(89.99, found.getPrice());
        assertEquals("Lightweight running shirt", found.getDescription());


    }

    /*
    Testing the retrieval of all existing products in the repository
     */
    @Test
    public void testGetAllProducts() {
        Product product1 = new Product(
                "Running Shirt",
                "Lightweight running shirt",
                89.99,
                15,
                "M",
                "Black",
                "Top"
        );


        Product product2 = new Product(
                "Training Shorts",
                "Breathable workout shorts",
                49.99,
                20,
                "L",
                "Blue",
                "Bottom"
        );


        Product product3 = new Product(
                "Gym Hoodie",
                "Warm training hoodie",
                120.00,
                10,
                "L",
                "Grey",
                "Top"
        );


        when(productRepository.findAll()).thenReturn(List.of(product1, product2, product3));


        List<Product> products = productService.getAllProducts();


        assertNotNull(products);
        assertEquals(3, products.size());
        assertEquals("Running Shirt", products.get(0).getName());
        assertEquals("Gym Hoodie", products.get(2).getName());
        assertEquals("Training Shorts", products.get(1).getName());


    }




    /*
    Test that for a valid product we can update its attributes and its fields are saved
     */
    @Test
    public void testUpdateProductValid() {
        int id = 1;
        Product existingProduct = new Product(
                "Running Shirt",
                "Lightweight running shirt",
                89.99,
                15,
                "M",
                "Black",
                "Top"
        );


        when(productRepository.findById(id)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));


        Product updated = productService.updateProduct(
                id,
                "New Shirt",
                "New Description",
                99.65,
                20,
                "L",
                "Blue",
                "Top"
        );


        assertNotNull(updated);
        assertEquals("New Shirt", updated.getName());
        assertEquals("New Description", updated.getDescription());
        assertEquals(99.65, updated.getPrice());
        assertEquals(20, updated.getAvailableQuantity());
        assertEquals("L", updated.getSize());
        verify(productRepository, times(1)).save(any(Product.class));
    }




    @Test
    public void testDeleteProductValidId() {
        int id = 1;
        when(productRepository.existsById(id)).thenReturn(true);
        when(orderItemRepository.findByProductId(id)).thenReturn(List.of());
        when(cartItemRepository.findByProductId(id)).thenReturn(List.of());


        productService.deleteProduct(id);


        verify(productRepository, times(1)).deleteById(id);
    }


    /*
    For an invalid product ID
    Attempting to delete the product should throw exception
     */
    @Test
    public void testDeleteProductInvalidIdThrows() {
        int id = 42;
        when(productRepository.existsById(id)).thenReturn(false);


                ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                productService.deleteProduct(id)
        );


        assertEquals("Product not found with id: 42", ex.getMessage());
        verify(productRepository, never()).deleteById(id);
    }

    /*
    Test that deletion fails when product has associated order items
     */
    @Test
    public void testDeleteProductWithOrderItemsThrows() {
        int id = 1;
        when(productRepository.existsById(id)).thenReturn(true);
        when(orderItemRepository.findByProductId(id)).thenReturn(List.of(new com.mcgill.ecse321.backend.model.OrderItem()));


        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                productService.deleteProduct(id)
        );


        assertEquals("Cannot delete product with id 1. This product is part of existing orders and cannot be removed to preserve order history.", ex.getMessage());
        verify(productRepository, never()).deleteById(id);
    }

    /*
    Test that deletion fails when product is in shopping carts
     */
    @Test
    public void testDeleteProductInCartThrows() {
        int id = 1;
        when(productRepository.existsById(id)).thenReturn(true);
        when(orderItemRepository.findByProductId(id)).thenReturn(List.of());
        when(cartItemRepository.findByProductId(id)).thenReturn(List.of(new com.mcgill.ecse321.backend.model.CartItem()));


        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                productService.deleteProduct(id)
        );


        assertEquals("Cannot delete product with id 1. This product is currently in shopping carts. Please ask customers to remove it from their carts before deletion.", ex.getMessage());
        verify(productRepository, never()).deleteById(id);
    }

        /*
        Test that deletion fails with a user-friendly message when a FK constraint exists
         */
        @Test
        public void testDeleteProductFkConstraintThrows() {
                int id = 2;
                when(productRepository.existsById(id)).thenReturn(true);
                when(orderItemRepository.findByProductId(id)).thenReturn(List.of());
                when(cartItemRepository.findByProductId(id)).thenReturn(List.of());
                doThrow(new DataIntegrityViolationException("fk constraint"))
                        .when(productRepository).deleteById(id);

                BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                        productService.deleteProduct(id)
                );

                assertEquals(
                        "Cannot delete product with id 2. This product is referenced by existing orders and cannot be removed to preserve order history.",
                        ex.getMessage()
                );
                verify(productRepository, times(1)).deleteById(id);
        }
}


