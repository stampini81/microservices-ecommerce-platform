package br.com.dio.storefront.controller;

import br.com.dio.storefront.controller.request.ProductSaveRequest;
import br.com.dio.storefront.controller.response.ProductAvailableResponse;
import br.com.dio.storefront.controller.response.ProductDetailResponse;
import br.com.dio.storefront.controller.response.ProductSavedResponse;
import br.com.dio.storefront.entity.ProductEntity;
import br.com.dio.storefront.mapper.IProductMapper;
import br.com.dio.storefront.service.IProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {

    private final IProductService service = mock(IProductService.class);
    private final IProductMapper mapper = mock(IProductMapper.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ProductController(service, mapper)).build();

    @Test
    @DisplayName("Should create product")
    void create() throws Exception {
        var id = UUID.randomUUID();
        when(mapper.toEntity(any())).thenReturn(new ProductEntity());
        var saved = new ProductEntity();
        saved.setId(id);
        when(service.save(any())).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(new ProductSavedResponse(id, "Name", false));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\""+id+"\",\"name\":\"Name\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    @DisplayName("Should list available")
    void listAvailable() throws Exception {
        when(service.findAllActive()).thenReturn(List.of(new ProductEntity()));
        when(mapper.toResponse(any(List.class))).thenReturn(List.of(new ProductAvailableResponse(UUID.randomUUID(), "N")));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());
    }

    @Test
    @DisplayName("Should get details")
    void findById() throws Exception {
        var id = UUID.randomUUID();
        when(service.findInfo(id)).thenReturn(new br.com.dio.storefront.dto.ProductInfoDTO(id, "Name", BigDecimal.ONE));
        when(mapper.toResponse(any(br.com.dio.storefront.dto.ProductInfoDTO.class))).thenReturn(new ProductDetailResponse(id, "Name", BigDecimal.ONE));

        mockMvc.perform(get("/products/"+id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }
}
