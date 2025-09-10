package br.com.dio.warehouse.dto;

public record StockStatusMessage(Long productId, Integer newQuantity) {
}
