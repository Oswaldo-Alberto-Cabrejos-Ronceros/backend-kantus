package com.kantus.kantusbackend.category.mapper;

import com.kantus.kantusbackend.category.dto.CategoryRequest;
import com.kantus.kantusbackend.category.dto.CategoryResponse;
import com.kantus.kantusbackend.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface CategoryMapper {
    Category toEntity(CategoryRequest request);

    CategoryResponse toResponse(Category category);
}