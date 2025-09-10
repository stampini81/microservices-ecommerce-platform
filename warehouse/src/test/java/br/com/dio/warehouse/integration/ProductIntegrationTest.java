package br.com.dio.warehouse.integration;

import br.com.dio.warehouse.dto.ProductDTO;
import br.com.dio.warehouse.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpStatus.OK;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management");

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @Autowired
    ProductRepository repository;

    @Autowired
    ObjectMapper mapper;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry){
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", () -> rabbit.getAmqpPort());
    }

    @Test
    void createAndRetrieveProduct(){
        var body = new ProductDTO(null, "Prod Int", "Test", BigDecimal.valueOf(10.5), 20);
        var created = restTemplate.postForEntity("http://localhost:"+port+"/products", body, ProductDTO.class);
        assertThat(created.getStatusCode().is2xxSuccessful()).isTrue();
        var list = restTemplate.getForEntity("http://localhost:"+port+"/products", ProductDTO[].class);
        assertThat(list.getStatusCode()).isEqualTo(OK);
        assertThat(list.getBody()).isNotEmpty();
    }
}
