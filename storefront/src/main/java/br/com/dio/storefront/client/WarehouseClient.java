package br.com.dio.storefront.client;

import br.com.dio.storefront.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "warehouse-service", url = "http://localhost:8081")
public interface WarehouseClient {

    @GetMapping("/products")
    List<ProductDTO> getAllProducts();
}
