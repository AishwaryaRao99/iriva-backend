package com.aishwarya.ethical.transparency_portal.modules.product.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SupabaseImageStorageServiceTest {

	private SupabaseStorageProperties properties;
	private MockRestServiceServer server;
	private SupabaseImageStorageService service;

	@BeforeEach
	void setUp() {
		properties = new SupabaseStorageProperties();
		properties.setUrl("https://project.supabase.co/");
		properties.setServiceRoleKey("test-service-key");

		RestClient.Builder builder = RestClient.builder();
		server = MockRestServiceServer.bindTo(builder).build();
		service = new SupabaseImageStorageService(builder, properties);
	}

	@Test
	void uploadsToSupabaseAndReturnsPublicUrl() {
		byte[] content = new byte[] { 1, 2, 3 };
		String objectKey = "products/green tea.png";
		String storageUri = "https://project.supabase.co/storage/v1/object/product-images/products/green%20tea.png";

		server.expect(requestTo(storageUri))
				.andExpect(method(HttpMethod.POST))
				.andExpect(header("Authorization", "Bearer test-service-key"))
				.andExpect(header("apikey", "test-service-key"))
				.andExpect(header("x-upsert", "false"))
				.andExpect(content().contentType(MediaType.IMAGE_PNG))
				.andExpect(content().bytes(content))
				.andRespond(withSuccess());

		assertEquals(
				"https://project.supabase.co/storage/v1/object/public/product-images/products/green%20tea.png",
				service.upload("product-images", objectKey, content, "image/png"));
		server.verify();
	}

	@Test
	void deletesStoredObjectFromSupabase() {
		server.expect(requestTo(
				"https://project.supabase.co/storage/v1/object/product-images/products/green.png"))
				.andExpect(method(HttpMethod.DELETE))
				.andExpect(header("Authorization", "Bearer test-service-key"))
				.andRespond(withSuccess());

		service.delete("product-images", "products/green.png");
		server.verify();
	}

	@Test
	void rejectsRelativePathTraversalInObjectKey() {
		assertThrows(IllegalArgumentException.class,
				() -> service.getPublicUrl("product-images", "products/../private.png"));
	}
}
