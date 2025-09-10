# Microservices E-commerce Platform

## 📌 Descrição
Plataforma exemplo de e-commerce construída em arquitetura de microsserviços utilizando Spring Boot. O objetivo é demonstrar comunicação síncrona (REST) e assíncrona (RabbitMQ), persistência de dados e boas práticas de organização.

## 🏛 Arquitetura
Serviços principais:
- Warehouse Service: Gestão de produtos e estoque (dono da verdade dos dados de produto).
- Storefront Service: Exposição de catálogo e simulação de compra (espelha nome, ativo e quantidade via eventos).
- PostgreSQL: Persistência dos dados do warehouse.
- RabbitMQ: Propagação de eventos (ex: criação de produto, alteração de disponibilidade, atualização de estoque).

```
[ Client ] --REST--> [ Storefront ] --REST--> [ Warehouse ]
                                 |                |
                                 |<-Events (AMQP)->|
                              [  RabbitMQ  ]
```

## ✅ Funcionalidades (Status)
- [x] Cadastro de produtos (Warehouse)
- [x] Listagem de produtos ativos (Storefront)
- [x] Atualização/baixa de estoque (Warehouse)
- [x] Propagação de evento de atualização de estoque (StockStatusMessage)
- [x] Tratamento de erros centralizado no Warehouse
- [x] Tratamento de erros centralizado no Storefront
- [x] Persistir catálogo recebido por eventos no Storefront (incluindo quantidade)
- [x] Testes unitários (Warehouse / Storefront)
- [x] Testes de integração básicos com Testcontainers
- [x] Bean Validation aplicada
- [x] Actuator + Micrometer Prometheus
- [x] Métrica customizada de compras (storefront_purchases_total)
- [x] Tracing básico manual (OpenTelemetry API + spans customizados)
- [x] Stack Docker Prometheus + Grafana + OTel Collector
- [x] Dockerfiles individuais
- [x] Pipeline CI (GitHub Actions)

## 🛠 Tecnologias
- Java 21
- Spring Boot 3.4.2 (Web, Data JPA, AMQP, Validation, Actuator)
- Micrometer + Prometheus
- OpenTelemetry (API, SDK, OTLP Export)
- MapStruct, Lombok
- PostgreSQL / H2
- RabbitMQ
- Testcontainers (PostgreSQL, RabbitMQ)
- Docker & Docker Compose
- Grafana (visualização)
- GitHub Actions

## 📊 Observabilidade
Componentes:
- Prometheus: coleta de métricas em intervalo de 5s.
- Grafana: dashboards (login: admin / admin).
- OpenTelemetry Collector: recebe spans via OTLP e (atualmente) exporta em log.

Endpoints principais:
- Warehouse: `/actuator/health`, `/actuator/prometheus`
- Storefront: `/storefront/actuator/health`, `/storefront/actuator/prometheus`

Métrica customizada:
```
storefront_purchases_total{service="storefront",...}
```
Incrementada a cada chamada de `POST /storefront/products/{id}/purchase`.

Consulta rápida (PowerShell):
```
curl http://localhost:8080/actuator/prometheus | Select-String http_server_requests_seconds
```

Grafana: http://localhost:3000  | Prometheus: http://localhost:9090

Tracing:
- Span custom `storefront.purchase` criado no fluxo de compra.
- Exportação OTLP para collector (`otel-collector`).
- Próximo passo: adicionar backend de traços (Tempo / Jaeger / Zipkin) e instrumentação automática Spring.

## ▶️ Subindo Infraestrutura (Stack Completa)
Requisitos: Docker em execução.
```
docker compose up -d --build
```
Serviços:
- RabbitMQ: http://localhost:15672 (guest / guest)
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000 (admin / admin)
- Warehouse API: http://localhost:8080/warehouse (context-path configurado via env)
- Storefront API: http://localhost:8081/storefront

## ⚙️ Configuração dos Serviços
Warehouse (`warehouse/src/main/resources/application.properties`):
```
spring.datasource.url=jdbc:postgresql://localhost:5432/warehouse
spring.datasource.username=user
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
spring.rabbitmq.host=localhost
```
Storefront (`storefront/src/main/resources/application.yml`).

## 🚀 Executando Serviços (Dev)
```bash
cd warehouse && ./gradlew bootRun
cd storefront && ./gradlew bootRun
```

## 🔌 Endpoints Warehouse
- POST /products
- GET /products
- GET /products/{id}
- PATCH /products/{id}/stock?quantity=QTD

## 🔌 Endpoints Storefront (context-path /storefront)
- POST /storefront/products
- GET /storefront/products
- GET /storefront/products/{id}
- POST /storefront/products/{id}/purchase

## 🧪 Testes
Executa unitários + integração (Testcontainers exige Docker ativo):
```
cd warehouse
./gradlew test

cd ../storefront
./gradlew test
```
Logs de containers de teste são exibidos apenas em falhas (padrão Testcontainers).

## ⚡ Guia Rápido de Execução
### 1. Subir tudo com Docker (recomendado)
```
docker compose up -d --build
```
Depois que os containers estiverem saudáveis:
- Warehouse: http://localhost:8080/warehouse/products
- Storefront: http://localhost:8081/storefront/products

### 2. Rodar localmente (sem Docker para os serviços)
Em um terminal (Warehouse):
```
cd warehouse
./gradlew.bat bootRun   # PowerShell/Windows
```
Em outro terminal (Storefront):
```
cd storefront
./gradlew.bat bootRun
```
Infra necessária se não usar docker-compose:
- PostgreSQL local em localhost:5432 (user/password configurados)
- RabbitMQ em localhost:5672 (guest/guest)

### 3. Chamadas de exemplo (PowerShell)
Criar produto (Warehouse):
```
Invoke-RestMethod -Method Post -Uri http://localhost:8080/warehouse/products -Body '{"name":"Camiseta","description":"Algodão","price":49.9,"quantity":100}' -ContentType 'application/json'
```
Listar produtos (Storefront):
```
Invoke-RestMethod -Uri http://localhost:8081/storefront/products
```
Compra (Storefront):
```
Invoke-RestMethod -Method Post -Uri http://localhost:8081/storefront/products/<UUID_DO_PRODUTO>/purchase
```

### 4. Métricas e Saúde
```
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/prometheus | Select-String storefront_purchases_total
```


## 🐳 Build de Imagens
```bash
docker build -f Dockerfile.warehouse -t ecommerce/warehouse:latest .
docker build -f Dockerfile.storefront -t ecommerce/storefront:latest .
```

## 🔄 CI
GitHub Actions em `.github/workflows/ci.yml`.

## 📦 Próximos Passos
1. Adicionar cache (ex: Caffeine) para catálogo / detalhes no Storefront.
2. Persistir snapshot de preço no Storefront para histórico.
3. Provisionar dashboards Grafana as-code (dashboards JSON + datasources).
4. Backend de traços (Tempo / Jaeger) + instrumentação automática Spring (opentelemetry-javaagent).
5. Event versioning e tipo explícito (header ou envelope) para evolução segura.
6. Métricas de negócio adicionais (ex: purchases_failed_total, purchase_latency Histogram).
7. Idempotência na compra (chave de requisição) e validação concorrente de estoque.
8. Segurança (OAuth2 / Keycloak) e rate limiting.

## 🤝 Contribuição
Fork > branch feature > PR.

## 📄 Licença / Autor
Autor: Leandro da Silva Stampini
