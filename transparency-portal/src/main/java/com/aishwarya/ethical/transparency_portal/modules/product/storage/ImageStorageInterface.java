package com.aishwarya.ethical.transparency_portal.modules.product.storage;

public interface ImageStorageInterface {

	String getProviderName();

	String upload(String bucketName, String objectKey, byte[] content, String contentType);

	void delete(String bucketName, String objectKey);

	String getPublicUrl(String bucketName, String objectKey);
}
