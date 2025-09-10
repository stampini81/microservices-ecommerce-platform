package br.com.dio.storefront.mapper;

import br.com.dio.storefront.controller.request.ProductSaveRequest;
import br.com.dio.storefront.controller.response.ProductAvailableResponse;
import br.com.dio.storefront.controller.response.ProductDetailResponse;
import br.com.dio.storefront.controller.response.ProductSavedResponse;
import br.com.dio.storefront.dto.ProductInfoDTO;
import br.com.dio.storefront.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface IProductMapper {

    @Mapping(target = "price", source = "price")
    ProductInfoDTO toDTO(final ProductEntity entity, final BigDecimal price);

    @Mapping(target = "active", constant = "false")
    @Mapping(target = "quantity", constant = "0")
    ProductEntity toEntity(final ProductSaveRequest request);

    @Mapping(target = "quantity", source = "quantity")
    ProductSavedResponse toResponse(final ProductEntity entity);

    @Mapping(target = "quantity", source = "quantity")
    List<ProductAvailableResponse> toResponse(final List<ProductEntity> entities);

    @Mapping(target = "quantity", source = "quantity")
    ProductDetailResponse toResponse(final ProductInfoDTO dto);
}
