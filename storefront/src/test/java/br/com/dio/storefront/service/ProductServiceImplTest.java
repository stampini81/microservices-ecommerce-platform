package br.com.dio.storefront.service;

import br.com.dio.storefront.dto.ProductInfoDTO;
import br.com.dio.storefront.entity.ProductEntity;
import br.com.dio.storefront.mapper.IProductMapper;
import br.com.dio.storefront.repository.ProductRepository;
import br.com.dio.storefront.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceImplTest {

    private final ProductRepository repository = mock(ProductRepository.class);
    private final RestClient warehouseClient = mock(RestClient.class, RETURNS_DEEP_STUBS);
    private final IProductMapper mapper = mock(IProductMapper.class);
    private final ProductServiceImpl service = new ProductServiceImpl(repository, warehouseClient, mapper);

    @Test
    @DisplayName("Should list only active products")
    void findAllActive() {
        when(repository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(new ProductEntity()));
        var result = service.findAllActive();
        assertEquals(1, result.size());
        verify(repository).findByActiveTrueOrderByNameAsc();
    }

    @Test
    @DisplayName("Should propagate warehouse error on price request")
    void warehouseError() {
        var id = UUID.randomUUID();
        var entity = new ProductEntity();
        entity.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        when(warehouseClient.get().uri("/products/" + id).retrieve().body(any())).thenThrow(
                new RestClientResponseException("Not Found",404,"NOT_FOUND", null, null, StandardCharsets.UTF_8));

        assertThrows(RestClientResponseException.class, () -> service.findInfo(id));
    }

    @Test
    @DisplayName("Should return mapped DTO with current price")
    void findInfo() {
        var id = UUID.randomUUID();
        var entity = new ProductEntity();
        entity.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        var price = BigDecimal.TEN;
        var dto = new ProductInfoDTO(id, "Name", price);
        when(mapper.toDTO(entity, price)).thenReturn(dto);
        // Mock RestClient deep stubbing chain
        when(warehouseClient.get().uri("/products/" + id).retrieve().body(ProductInfoDTO.class)).thenReturn(dto);

        var result = service.findInfo(id);
        assertEquals(price, result.price());
    }
}
