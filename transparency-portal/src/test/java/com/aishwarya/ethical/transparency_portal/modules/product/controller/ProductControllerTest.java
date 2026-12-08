package com.aishwarya.ethical.transparency_portal.modules.product.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.aishwarya.ethical.transparency_portal.modules.product.dto.ProductCategoryDTO;
import com.aishwarya.ethical.transparency_portal.modules.product.dto.ProductDTO;
import com.aishwarya.ethical.transparency_portal.modules.product.model.IngredientItem;
import com.aishwarya.ethical.transparency_portal.modules.product.model.ProductCategory;
import com.aishwarya.ethical.transparency_portal.modules.product.model.ProductInsights;
import com.aishwarya.ethical.transparency_portal.modules.product.service.ProductService;
import com.aishwarya.ethical.transparency_portal.modules.profile.dto.ReviewDTO;
import com.aishwarya.ethical.transparency_portal.modules.profile.service.ProfileService;
import com.aishwarya.ethical.transparency_portal.security.JwtAuthenticationFilter;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private ProductService productService;

    @MockBean
    private ProfileService profileService;
    
    @Test
    void getProductReviews_allowsAnonymousRequests() throws Exception {
        Mockito.when(profileService.getProductReviews(null, 17L))
                .thenReturn(List.of(new ReviewDTO(1L, "Sample Product", "Sample Brand", 5, "1 day ago",
                        "Great product", List.of(), null, "Reviewer", false)));

        mockMvc.perform(get("/api/v1/productsapi/17/reviews").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].editable").value(false));

        Mockito.verify(profileService).getProductReviews(null, 17L);
    }

    @Test
    void getAllCategories_returnsCategoriesWithIcons() throws Exception {
        List<ProductCategoryDTO> categories = Arrays.asList(
                new ProductCategoryDTO("FOOD", "\uD83C\uDF72"),
                new ProductCategoryDTO("SKINCARE", "\uD83D\uDC8E")
        );
        Mockito.when(productService.getAllCategoriesWithIcons()).thenReturn(categories);

        mockMvc.perform(get("/api/v1/productsapi/categories")
            .accept(MediaType.APPLICATION_JSON))
        		.andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                .andExpect(status().isOk());
        Mockito.verify(productService).getAllCategoriesWithIcons();
                
    }

    @Test
    void getProductReviewTags_delegatesToProductService() throws Exception {
        Mockito.when(productService.getProductReviewTags(17L))
                .thenReturn(List.of("Effective", "Gentle", "Eco-Friendly"));

        mockMvc.perform(get("/api/v1/productsapi/17/review-tags")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Effective"));

        Mockito.verify(productService).getProductReviewTags(17L);
    }

    @Test
    void getProductReviews_allowsAnonymousRequests() throws Exception {
        Mockito.when(profileService.getProductReviews(null, 17L))
                .thenReturn(List.of(new ReviewDTO(1L, "Sample Product", "Sample Brand", 5, "1 day ago",
                        "Great product", List.of(), null, "Reviewer", false)));

        mockMvc.perform(get("/api/v1/productsapi/17/reviews").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].editable").value(false));

        Mockito.verify(profileService).getProductReviews(null, 17L);
    }

    @Test
    void getProductById_returnsQualitiesInsightsAndInciWithoutScores() throws Exception {
        ProductDTO product = new ProductDTO();
        product.setId(1L);
        product.setProductName("Sample Product");
        product.setDescription("A sample product description for testing.");
        product.setImageUrl("https://example.com/product.jpg");
        product.setBrand("Sample Brand");
        product.setIngredientSafety("High");
        product.setInformationQuality("Moderate");
        product.setEvidenceQuality("Low");
        product.setCategory(ProductCategory.SKINCARE);

        IngredientItem ingredient = new IngredientItem();
        ingredient.setName("Aloe");
        ingredient.setInciName("Aloe Barbadensis Leaf Juice");
        product.setIngredients(List.of(ingredient));

        ProductInsights insights = new ProductInsights();
        insights.setInformationQualitySummary("Ingredient and manufacturer details are available.");
        insights.setEvidenceQualitySummary("Some claims have independent references.");
        insights.setFindings(List.of("Ingredient list available"));
        insights.setSources(List.of("Manufacturer website"));
        product.setProductInsights(insights);

        Mockito.when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/api/v1/productsapi/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredientSafety").value("High"))
                .andExpect(jsonPath("$.informationQuality").value("Moderate"))
                .andExpect(jsonPath("$.evidenceQuality").value("Low"))
                .andExpect(jsonPath("$.productInsights.findings[0]").value("Ingredient list available"))
                .andExpect(jsonPath("$.productInsights.sources[0]").value("Manufacturer website"))
                .andExpect(jsonPath("$.ingredients[0].inciName").value("Aloe Barbadensis Leaf Juice"))
                .andExpect(jsonPath("$.ethicalScore").doesNotExist())
                .andExpect(jsonPath("$.transparencyScore").doesNotExist())
                .andExpect(jsonPath("$.transparencyAnalysis").doesNotExist());
    }
}
