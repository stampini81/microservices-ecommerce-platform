package br.com.dio.warehouse.service;

import br.com.dio.warehouse.dto.ProductDTO;

import java.util.List;

public interface IProductService {
    ProductDTO createProduct(ProductDTO productDTO);
    List<ProductDTO> getAllProducts();
    void updateStock(Long productId, Integer quantity);
    ProductDTO getById(Long id);
}
