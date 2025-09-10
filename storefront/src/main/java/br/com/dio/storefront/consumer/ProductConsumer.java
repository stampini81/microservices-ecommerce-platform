package br.com.dio.storefront.consumer;

import br.com.dio.storefront.dto.StockStatusMessage;
import br.com.dio.storefront.entity.ProductEntity;
import br.com.dio.storefront.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductConsumer {

    private final ObjectMapper objectMapper;
    private final ProductRepository repository;

    @RabbitListener(queues = "product_queue")
    public void receiveMessage(byte[] body) {
        try {
            String message = new String(body);
            var json = objectMapper.readTree(message);

            if (json.has("newQuantity")) { // Stock update event
                var stock = objectMapper.treeToValue(json, StockStatusMessage.class);
                var entity = repository.findById(UUID.fromString(stock.productId().toString()))
                        .orElse(null);
                if (entity != null) {
                    entity.setQuantity(stock.newQuantity());
                    repository.save(entity);
                }
                System.out.printf("[EVENT] Stock updated -> productId=%d newQuantity=%d%n", stock.productId(), stock.newQuantity());
                return;
            }

            // Treat as product creation event (expects at least name/id possible)
            UUID id = json.has("id") && !json.get("id").isNull() ? UUID.fromString(json.get("id").asText()) : UUID.randomUUID();
            String name = json.has("name") ? json.get("name").asText() : "UNKNOWN";
            Integer quantity = json.has("quantity") && !json.get("quantity").isNull() ? json.get("quantity").asInt() : null;

            var entity = repository.findById(id).orElseGet(() -> {
                var e = new ProductEntity();
                e.setId(id);
                return e;
            });
            entity.setName(name);
            if (entity.getActive() == null) entity.setActive(true);
            if (quantity != null) entity.setQuantity(quantity);
            repository.save(entity);
            System.out.printf("[EVENT] Product upserted -> id=%s name=%s quantity=%s%n", id, name, quantity);
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to process message: " + e.getMessage());
        }
    }
}
