package com.aishwarya.ethical.transparency_portal.modules.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aishwarya.ethical.transparency_portal.modules.product.model.ProductImage;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

	List<ProductImage> findByProductIdOrderByDisplayOrderAscIdAsc(Long productId);
}
