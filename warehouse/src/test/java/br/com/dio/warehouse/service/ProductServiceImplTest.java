package br.com.dio.warehouse.service;

import br.com.dio.warehouse.config.AMQPConfig;
import br.com.dio.warehouse.dto.ProductDTO;
import br.com.dio.warehouse.repository.ProductRepository;
import br.com.dio.warehouse.service.impl.ProductServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceImplTest {

    private final ProductRepository repository = mock(ProductRepository.class);
    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ProductServiceImpl service = new ProductServiceImpl(repository, rabbitTemplate, objectMapper);

    @Test
    @DisplayName("Should create product and publish event")
    void createProduct() {
        var dto = new ProductDTO(1L, "Mouse", "Gamer", BigDecimal.TEN, 5);
        var savedCaptor = ArgumentCaptor.forClass(br.com.dio.warehouse.entity.Product.class);

        var result = service.createProduct(dto);
        verify(repository).save(savedCaptor.capture());
        verify(rabbitTemplate).convertAndSend(eq(AMQPConfig.EXCHANGE_NAME), eq(AMQPConfig.ROUTING_KEY), eq(dto));

        assertEquals(dto.name(), result.name());
        assertEquals("Mouse", savedCaptor.getValue().getName());
    }

    @Test
    @DisplayName("Should decrease stock and publish event")
    void updateStock() {
        var product = new br.com.dio.warehouse.entity.Product();
        product.setId(10L);
        product.setName("Teclado");
        product.setQuantity(10);
        when(repository.findById(10L)).thenReturn(Optional.of(product));

        service.updateStock(10L, 3);

        assertEquals(7, product.getQuantity());
        verify(repository).save(product);
        verify(rabbitTemplate).convertAndSend(eq(AMQPConfig.EXCHANGE_NAME), eq(AMQPConfig.ROUTING_KEY), any());
    }

    @Test
    @DisplayName("Should throw when stock insufficient")
    void updateStockInsufficient() {
        var product = new br.com.dio.warehouse.entity.Product();
        product.setId(10L);
        product.setName("Teclado");
        product.setQuantity(2);
        when(repository.findById(10L)).thenReturn(Optional.of(product));

        assertThrows(IllegalStateException.class, () -> service.updateStock(10L, 5));
    }
}
