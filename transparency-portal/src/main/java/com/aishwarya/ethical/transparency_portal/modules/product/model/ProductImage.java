package com.aishwarya.ethical.transparency_portal.modules.product.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_images")
@Getter
@Setter
@NoArgsConstructor
public class ProductImage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_product_images_product"))
	private ProductModel product;

	@Column(name = "storage_provider", nullable = false, length = 50)
	private String storageProvider;

	@Column(name = "bucket_name", nullable = false, length = 255)
	private String bucketName;

	@Column(name = "object_key", nullable = false, columnDefinition = "text")
	private String objectKey;

	@Column(name = "original_filename", length = 255)
	private String originalFilename;

	@Column(name = "content_type", length = 100)
	private String contentType;

	@Column(name = "file_size", nullable = false)
	private long fileSize;

	@Column(name = "alt_text", length = 500)
	private String altText;

	@Column(name = "source_url", columnDefinition = "text")
	private String sourceUrl;

	@Column(name = "source_attribution", columnDefinition = "text")
	private String sourceAttribution;

	@Column(name = "license", length = 255)
	private String license;

	@Column(name = "license_url", columnDefinition = "text")
	private String licenseUrl;

	@Enumerated(EnumType.STRING)
	@Column(name = "reuse_permission", nullable = false, length = 20)
	private ImageReusePermission reusePermission = ImageReusePermission.UNKNOWN;

	@Column(name = "is_primary", nullable = false)
	private boolean primary;

	@Column(name = "display_order", nullable = false)
	private int displayOrder;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	void setCreatedAtIfMissing() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
}
