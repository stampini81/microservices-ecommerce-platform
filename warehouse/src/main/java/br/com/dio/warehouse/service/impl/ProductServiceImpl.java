package br.com.dio.warehouse.service.impl;

import br.com.dio.warehouse.config.AMQPConfig;
import br.com.dio.warehouse.dto.ProductDTO;
import br.com.dio.warehouse.dto.StockStatusMessage;
import br.com.dio.warehouse.entity.Product;
import br.com.dio.warehouse.repository.ProductRepository;
import br.com.dio.warehouse.service.IProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public ProductServiceImpl(ProductRepository productRepository, RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = objectMapper.convertValue(productDTO, Product.class);
        productRepository.save(product);
        rabbitTemplate.convertAndSend(AMQPConfig.EXCHANGE_NAME, AMQPConfig.ROUTING_KEY, productDTO);
        return productDTO;
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(product -> objectMapper.convertValue(product, ProductDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public void updateStock(Long productId, Integer quantity) {
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));
        if (quantity == null || quantity <= 0) {
            throw new IllegalStateException("Quantity must be positive");
        }
        if (product.getQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock for product: " + product.getName());
        }
        product.setQuantity(product.getQuantity() - quantity);
        productRepository.save(product);
        var event = new StockStatusMessage(product.getId(), product.getQuantity());
        rabbitTemplate.convertAndSend(AMQPConfig.EXCHANGE_NAME, AMQPConfig.ROUTING_KEY, event);
    }

    @Override
    public ProductDTO getById(Long id) {
        var product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
        return objectMapper.convertValue(product, ProductDTO.class);
    }
}
