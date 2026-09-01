package lk.ac.kln.unimart.api;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lk.ac.kln.unimart.category.model.Category;
import lk.ac.kln.unimart.category.repository.CategoryRepository;
import lk.ac.kln.unimart.listing.model.Listing;
import lk.ac.kln.unimart.listing.model.ListingStatus;
import lk.ac.kln.unimart.listing.repository.ListingRepository;
import lk.ac.kln.unimart.order.model.Order;
import lk.ac.kln.unimart.order.model.OrderStatus;
import lk.ac.kln.unimart.order.repository.OrderRepository;
import lk.ac.kln.unimart.user.model.Role;
import lk.ac.kln.unimart.user.model.User;
import lk.ac.kln.unimart.user.repository.UserRepository;

@Component
@Profile("test")
public class TestDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public TestDataInitializer(
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            ListingRepository listingRepository,
            OrderRepository orderRepository,
            PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Category category = new Category();
        category.setName("Textbooks");
        category.setActive(true);
        category = categoryRepository.save(category);

        User seller = new User();
        seller.setUniversityEmail("seller@stu.kln.ac.lk");
        seller.setPasswordHash(passwordEncoder.encode("ChangeMe123!"));
        seller.setFullName("Seller Student");
        seller.setRole(Role.STUDENT);
        seller.setEmailVerified(true);
        seller = userRepository.save(seller);

        User buyer = new User();
        buyer.setUniversityEmail("buyer@stu.kln.ac.lk");
        buyer.setPasswordHash(passwordEncoder.encode("ChangeMe123!"));
        buyer.setFullName("Buyer Student");
        buyer.setRole(Role.STUDENT);
        buyer.setEmailVerified(true);
        buyer = userRepository.save(buyer);

        Listing listing = new Listing();
        listing.setSeller(seller);
        listing.setCategory(category);
        listing.setTitle("Data Structures Textbook");
        listing.setDescription("Second edition, clean condition.");
        listing.setPrice(new BigDecimal("2500.00"));
        listing.setStatus(ListingStatus.AVAILABLE);
        listing.setCreatedAt(Instant.now());
        listing.setUpdatedAt(Instant.now());
        listing = listingRepository.save(listing);

        Order order = new Order();
        order.setBuyer(buyer);
        order.setSeller(seller);
        order.setListing(listing);
        order.setStatus(OrderStatus.COMPLETED);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);
    }
}
