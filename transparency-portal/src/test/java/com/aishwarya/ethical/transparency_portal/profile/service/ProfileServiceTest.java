package com.aishwarya.ethical.transparency_portal.profile.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.aishwarya.ethical.transparency_portal.modules.product.model.ProductModel;
import com.aishwarya.ethical.transparency_portal.modules.product.repository.ProductRepository;
import com.aishwarya.ethical.transparency_portal.modules.profile.model.Review;
import com.aishwarya.ethical.transparency_portal.modules.profile.repository.ReviewRepository;
import com.aishwarya.ethical.transparency_portal.modules.profile.repository.SavedProductRepository;
import com.aishwarya.ethical.transparency_portal.modules.profile.service.ProfileService;
import com.aishwarya.ethical.transparency_portal.modules.user.model.UserModel;
import com.aishwarya.ethical.transparency_portal.modules.user.service.UserService;

class ProfileServiceTest {
    private final UserService userService = mock(UserService.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final SavedProductRepository savedProductRepository = mock(SavedProductRepository.class);
    private final ReviewRepository reviewRepository = mock(ReviewRepository.class);
    private final ProfileService profileService = new ProfileService(
            userService, productRepository, savedProductRepository, reviewRepository);
    private final UserModel currentUser = user(1L, "current");
    private final Review currentUserReview = review(1L, currentUser);
    private final Review otherUserReview = review(2L, user(2L, "other"));

    @BeforeEach
    void setUp() {
        when(productRepository.existsById(17L)).thenReturn(true);
        when(reviewRepository.findByProductIdOrderByCreatedAtDesc(17L))
                .thenReturn(List.of(currentUserReview, otherUserReview));
    }

    @Test
    void getProductReviews_anonymousUserCanReadButCannotEditReviews() {
        var reviews = profileService.getProductReviews(null, 17L);

        assertFalse(reviews.get(0).editable());
        assertFalse(reviews.get(1).editable());
        verifyNoInteractions(userService);
    }

    @Test
    void getProductReviews_authenticatedUserCanEditOnlyTheirOwnReview() {
        when(userService.getUserDetailsByUsernameOrEmail("current")).thenReturn(currentUser);

        var reviews = profileService.getProductReviews("current", 17L);

        assertTrue(reviews.get(0).editable());
        assertFalse(reviews.get(1).editable());
    }

    private static UserModel user(Long id, String username) {
        UserModel user = new UserModel();
        user.setId(id);
        user.setUsername(username);
        user.setDisplayName(username);
        return user;
    }

    private static Review review(Long id, UserModel user) {
        ProductModel product = new ProductModel();
        product.setProductName("Sample Product");
        product.setBrand("Sample Brand");
        Review review = new Review();
        review.setId(id);
        review.setUser(user);
        review.setProduct(product);
        review.setRating(5);
        review.setComment("Great product");
        review.setCreatedAt(LocalDateTime.now().minusDays(1));
        return review;
    }
}
