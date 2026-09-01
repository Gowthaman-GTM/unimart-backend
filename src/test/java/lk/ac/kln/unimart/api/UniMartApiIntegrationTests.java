package lk.ac.kln.unimart.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import lk.ac.kln.unimart.security.JwtTokenProvider;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UniMartApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void testPublicPingEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/public/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("unimart-backend"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void testUserRegistrationAndLogin() throws Exception {
        String registerJson = """
                {
                    "universityEmail": "newstudent@stu.kln.ac.lk",
                    "password": "Password123!",
                    "fullName": "New Student"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists());

        String loginJson = """
                {
                    "email": "newstudent@stu.kln.ac.lk",
                    "password": "Password123!"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
    }

    @Test
    void testCreateListingWithoutToken_Returns401() throws Exception {
        String listingJson = """
                {
                    "title": "Textbook",
                    "description": "Good condition",
                    "price": 1500.00,
                    "categoryId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(listingJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreateListingWithBlankTitle_Returns400() throws Exception {
        String token = jwtTokenProvider.generateToken("seller@stu.kln.ac.lk");

        String invalidListingJson = """
                {
                    "title": "   ",
                    "description": "Good condition",
                    "price": 1500.00,
                    "categoryId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidListingJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
    }

    @Test
    void testUpdateAnotherSellersListing_Returns403() throws Exception {
        String buyerToken = jwtTokenProvider.generateToken("buyer@stu.kln.ac.lk");

        String updateJson = """
                {
                    "title": "Hacked Title",
                    "description": "Hacked Description",
                    "price": 1.00,
                    "categoryId": 1
                }
                """;

        mockMvc.perform(put("/api/v1/listings/1")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetNonExistentListing_Returns404() throws Exception {
        mockMvc.perform(get("/api/v1/listings/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testReviewAnotherBuyersOrder_Returns403() throws Exception {
        String sellerToken = jwtTokenProvider.generateToken("seller@stu.kln.ac.lk");

        String reviewJson = """
                {
                    "orderId": 1,
                    "rating": 5,
                    "comment": "Nice seller"
                }
                """;

        mockMvc.perform(post("/api/v1/reviews")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void testRatingOutsideRange_Returns400() throws Exception {
        String buyerToken = jwtTokenProvider.generateToken("buyer@stu.kln.ac.lk");

        String invalidReviewJson = """
                {
                    "orderId": 1,
                    "rating": 10,
                    "comment": "Super bad rating"
                }
                """;

        mockMvc.perform(post("/api/v1/reviews")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidReviewJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.rating").exists());
    }
}
