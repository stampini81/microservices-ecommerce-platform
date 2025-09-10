package br.com.dio.storefront.integration;

import br.com.dio.storefront.entity.ProductEntity;
import br.com.dio.storefront.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpStatus.NO_CONTENT;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PurchaseIntegrationTest {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management");

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @Autowired
    ProductRepository repository;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry){
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", () -> rabbit.getAmqpPort());
    }

    @Test
    void purchaseEndpointReturnsNoContent(){
        var entity = new ProductEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Local Product");
        entity.setActive(true);
        entity.setQuantity(5);
        repository.save(entity);

        var response = restTemplate.postForEntity("http://localhost:"+port+"/products/"+entity.getId()+"/purchase", null, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);
    }
}
