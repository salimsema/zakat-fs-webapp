package com.zakat.app.mapper;

import com.zakat.app.dto.request.CategoryRequest;
import com.zakat.app.dto.response.CategoryResponse;
import com.zakat.app.entity.AssetCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    AssetCategory toEntity(CategoryRequest request);

    CategoryResponse toResponse(AssetCategory category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(CategoryRequest request, @MappingTarget AssetCategory category);
}
