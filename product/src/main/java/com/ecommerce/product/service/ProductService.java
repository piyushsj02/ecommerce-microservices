package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;


    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        updateProductFromRequest(product, productRequest);
        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }


    public List<ProductResponse> getAllProducts() {
        List<ProductResponse> products = productRepository.findByActiveTrue().stream()
                .map(this::mapToProductResponse).toList();
        return products;

    }

    public Optional<ProductResponse> updateProduct(String id, ProductRequest productRequest) {
        return productRepository.findById(Long.parseLong(id))
                .map(existingUser -> {
                    updateProductFromRequest(existingUser, productRequest);
                    productRepository.save(existingUser);
                    return mapToProductResponse(existingUser);
                });
    }

    public Optional<ProductResponse> fetchProduct(String id) {
        return productRepository.findByIdAndActiveTrue(Long.parseLong(id))
                .map(this::mapToProductResponse);
    }


    private ProductResponse mapToProductResponse(Product savedProduct) {
        ProductResponse productResponse = new ProductResponse();
        productResponse.setId(savedProduct.getId());
        productResponse.setName(savedProduct.getName());
        productResponse.setDescription(savedProduct.getDescription());
        productResponse.setPrice(savedProduct.getPrice());
        productResponse.setStockQuantity(savedProduct.getStockQuantity());
        productResponse.setCategory(savedProduct.getCategory());
        productResponse.setImageUrl(savedProduct.getImageUrl());
        productResponse.setActive(savedProduct.getActive());
        return productResponse;

    }

    private void updateProductFromRequest(Product product, ProductRequest productRequest) {
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setCategory(productRequest.getCategory());
        product.setImageUrl(productRequest.getImageUrl());
    }


    public boolean deleteProduct(String id) {
        Optional<Product> existingProduct = productRepository.findById(Long.parseLong(id));
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            product.setActive(false);
            productRepository.save(product);
            return true;
        }
        return false;
    }

    public List<ProductResponse> searchProduct(String keyword) {
//        return productRepository.findByActiveTrueAndStockQuantityGreaterThanAndNameContainingIgnoreCase(0, keyword)
        return productRepository.searchProducts(keyword)
                .stream().map(this::mapToProductResponse).toList();
    }
}
