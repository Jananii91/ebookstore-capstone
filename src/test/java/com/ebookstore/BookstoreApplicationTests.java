package com.ebookstore;

import com.ebookstore.model.*;
import com.ebookstore.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never" // Programmatic setup in tests for absolute reliability
})
@AutoConfigureMockMvc
public class BookstoreApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;
    private Category fiction;
    private Category technology;
    private Book gatsby;
    private Book cleanCode;

    @BeforeEach
    public void setup() {
        // Clear all tables
        paymentRepository.deleteAll();
        orderRepository.deleteAll();
        cartItemRepository.deleteAll();
        bookRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        // Seed basic fixtures
        testUser = new User("john_doe", "john@example.com", "password123");
        testUser.setGiftPoints(150); // $1.50 in points
        testUser = userRepository.save(testUser);

        fiction = categoryRepository.save(new Category("Fiction", "Fiction books"));
        technology = categoryRepository.save(new Category("Technology", "Programming books"));

        gatsby = bookRepository.save(new Book(
                "The Great Gatsby", "F. Scott Fitzgerald", "Scribner",
                10.00, 10, "gatsby-url", fiction, 2
        ));

        cleanCode = bookRepository.save(new Book(
                "Clean Code", "Robert C. Martin", "Prentice Hall",
                40.00, 5, "clean-url", technology, 4
        ));
    }

    @Test
    public void testAuthenticationSuccess() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "username", "john_doe",
                        "password", "password123"
                ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(testUser.getId().intValue())))
                .andExpect(jsonPath("$.username", is("john_doe")))
                .andExpect(jsonPath("$.giftPoints", is(150)));
    }

    @Test
    public void testAuthenticationFailure() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "username", "john_doe",
                        "password", "wrongpassword"
                ))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testListCategories() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Fiction")))
                .andExpect(jsonPath("$[1].name", is("Technology")));
    }

    @Test
    public void testListBooksAndSearch() throws Exception {
        // List all books
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Filter by category
        mockMvc.perform(get("/api/books").param("categoryId", fiction.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("The Great Gatsby")));

        // Search text
        mockMvc.perform(get("/api/books").param("search", "Martin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Clean Code")));
    }

    @Test
    public void testGetBookDetailAndRelated() throws Exception {
        mockMvc.perform(get("/api/books/" + gatsby.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.book.title", is("The Great Gatsby")))
                .andExpect(jsonPath("$.tentativeDeliveryDate", notNullValue()))
                .andExpect(jsonPath("$.relatedBooks", hasSize(0))); // No other fiction books
    }

    @Test
    public void testCartOperations() throws Exception {
        // Add Gatsby to cart
        mockMvc.perform(post("/api/cart/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "userId", testUser.getId(),
                        "bookId", gatsby.getId(),
                        "quantity", 2
                ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.totalPrice", is(20.00)))
                .andExpect(jsonPath("$.items[0].book.title", is("The Great Gatsby")))
                .andExpect(jsonPath("$.items[0].quantity", is(2)));

        // Update Cart quantity to 3
        Long cartItemId = cartItemRepository.findByUserId(testUser.getId()).get(0).getId();
        mockMvc.perform(put("/api/cart/items/" + cartItemId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "quantity", 3
                ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice", is(30.00)))
                .andExpect(jsonPath("$.items[0].quantity", is(3)));

        // Remove from cart
        mockMvc.perform(delete("/api/cart/items/" + cartItemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)))
                .andExpect(jsonPath("$.totalPrice", is(0.0)));
    }

    @Test
    public void testFullCheckoutAndCancelAndBuyAgain() throws Exception {
        // 1. Add books to cart: 1 Gatsby ($10) + 1 Clean Code ($40) = $50 subtotal
        cartItemRepository.save(new CartItem(testUser, gatsby, 1));
        cartItemRepository.save(new CartItem(testUser, cleanCode, 1));

        // 2. Perform checkout with gift points redemption.
        // User has 150 points ($1.50). Total should be $50.00 - $1.50 = $48.50.
        // New points earned: $48.50 -> 40 points earned.
        // Stock: Gatsby remaining stock should be 10 - 1 = 9. Clean Code 5 - 1 = 4.
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "userId", testUser.getId(),
                        "shippingAddress", "123 Bookstore Ln",
                        "paymentMethod", "CREDIT_CARD",
                        "redeemGiftPoints", true
                ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount", is(48.50)))
                .andExpect(jsonPath("$.discountAmount", is(1.50)))
                .andExpect(jsonPath("$.giftPointsRedeemed", is(150)))
                .andExpect(jsonPath("$.status", is("PLACED")))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.tentativeDeliveryDate", notNullValue()));

        // Verify Database State after checkout
        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertEquals(40, updatedUser.getGiftPoints()); // (150 starting - 150 redeemed) + 40 earned

        Book updatedGatsby = bookRepository.findById(gatsby.getId()).orElseThrow();
        assertEquals(9, updatedGatsby.getStockQuantity()); // 10 -> 9

        Book updatedCleanCode = bookRepository.findById(cleanCode.getId()).orElseThrow();
        assertEquals(4, updatedCleanCode.getStockQuantity()); // 5 -> 4

        // Cart should be empty now
        assertTrue(cartItemRepository.findByUserId(testUser.getId()).isEmpty());

        // 3. Cancel Order.
        // This should refund 150 points, deduct the 40 earned points, and restore stock.
        // Final points should be: 40 (current) + 150 (refunded) - 40 (earned) = 150.
        // Stock should return to 10 and 5.
        Long orderId = orderRepository.findByUserIdOrderByOrderDateDesc(testUser.getId()).get(0).getId();
        mockMvc.perform(post("/api/orders/" + orderId + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));

        updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertEquals(150, updatedUser.getGiftPoints()); // Back to original point balance

        updatedGatsby = bookRepository.findById(gatsby.getId()).orElseThrow();
        assertEquals(10, updatedGatsby.getStockQuantity()); // Back to 10

        updatedCleanCode = bookRepository.findById(cleanCode.getId()).orElseThrow();
        assertEquals(5, updatedCleanCode.getStockQuantity()); // Back to 5

        // Payment status should be REFUNDED
        Payment payment = paymentRepository.findAll().get(0);
        assertEquals("REFUNDED", payment.getStatus());

        // 4. Buy It Again.
        // Adds Gatsby (qty 1) and Clean Code (qty 1) back into the cart.
        mockMvc.perform(post("/api/orders/" + orderId + "/buy-again"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.totalPrice", is(50.00)));

        List<CartItem> cartItems = cartItemRepository.findByUserId(testUser.getId());
        assertEquals(2, cartItems.size());
    }

    @Test
    public void testRecommendations() throws Exception {
        // Place an order for Gatsby (Fiction) first
        cartItemRepository.save(new CartItem(testUser, gatsby, 1));
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                        "userId", testUser.getId(),
                        "shippingAddress", "123 Bookstore Ln",
                        "paymentMethod", "CREDIT_CARD",
                        "redeemGiftPoints", false
                ))))
                .andExpect(status().isCreated());

        // Create a new unpurchased fiction book
        Book hobbit = bookRepository.save(new Book(
                "The Hobbit", "J.R.R. Tolkien", "George Allen & Unwin",
                15.00, 10, "hobbit-url", fiction, 2
        ));

        // Get recommendations for john_doe
        // It should recommend "The Hobbit" since john_doe purchased a book in the "Fiction" category
        // and has not purchased "The Hobbit" yet.
        mockMvc.perform(get("/api/recommendations").param("userId", testUser.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].title", is("The Hobbit")));
    }
}
