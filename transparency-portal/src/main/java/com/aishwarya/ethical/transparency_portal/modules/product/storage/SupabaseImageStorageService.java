package com.aishwarya.ethical.transparency_portal.modules.product.storage;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;

@Service
public class SupabaseImageStorageService implements ImageStorageInterface {

	private static final String PROVIDER_NAME = "supabase";

	private final RestClient restClient;
	private final SupabaseStorageProperties properties;

	public SupabaseImageStorageService(RestClient.Builder restClientBuilder, SupabaseStorageProperties properties) {
		this.restClient = restClientBuilder.build();
		this.properties = properties;
	}

	@Override
	public String getProviderName() {
		return PROVIDER_NAME;
	}

	@Override
	public String upload(String bucketName, String objectKey, byte[] content, String contentType) {
		Objects.requireNonNull(content, "Image content must not be null");
		MediaType mediaType = MediaType.parseMediaType(requireValue(contentType, "contentType"));

		restClient.post()
				.uri(objectUri(bucketName, objectKey))
				.header("Authorization", "Bearer " + serviceRoleKey())
				.header("apikey", serviceRoleKey())
				.header("x-upsert", "false")
				.contentType(mediaType)
				.body(content)
				.retrieve()
				.toBodilessEntity();

		return getPublicUrl(bucketName, objectKey);
	}

	@Override
	public void delete(String bucketName, String objectKey) {
		restClient.delete()
				.uri(objectUri(bucketName, objectKey))
				.header("Authorization", "Bearer " + serviceRoleKey())
				.header("apikey", serviceRoleKey())
				.retrieve()
				.toBodilessEntity();
	}

	@Override
	public String getPublicUrl(String bucketName, String objectKey) {
		return objectUri(bucketName, objectKey, "/storage/v1/object/public/");
	}

	private URI objectUri(String bucketName, String objectKey) {
		return URI.create(objectUri(bucketName, objectKey, "/storage/v1/object/"));
	}

	private String objectUri(String bucketName, String objectKey, String storagePath) {
		String bucket = requireValue(bucketName, "bucketName");
		if (bucket.contains("/") || bucket.contains("\\")) {
			throw new IllegalArgumentException("bucketName must be a single path segment");
		}
		String key = requireValue(objectKey, "objectKey");
		if (key.startsWith("/") || key.contains("\\")) {
			throw new IllegalArgumentException("objectKey must be a relative storage path");
		}
		for (String segment : key.split("/")) {
			if (segment.equals(".") || segment.equals("..")) {
				throw new IllegalArgumentException("objectKey must not contain relative path segments");
			}
		}

		String baseUrl = requireValue(properties.getUrl(), "iriva.image-storage.supabase.url");
		while (baseUrl.endsWith("/")) {
			baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
		}
		return baseUrl + storagePath
				+ UriUtils.encodePathSegment(bucket, StandardCharsets.UTF_8) + "/"
				+ UriUtils.encodePath(key, StandardCharsets.UTF_8);
	}

	private String serviceRoleKey() {
		return requireValue(properties.getServiceRoleKey(), "iriva.image-storage.supabase.service-role-key");
	}

	private String requireValue(String value, String name) {
		if (!StringUtils.hasText(value)) {
			throw new IllegalArgumentException(name + " must not be blank");
		}
		return value;
	}
}
