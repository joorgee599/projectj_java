package com.projectj.projectj_java.app.categories.api.mapper;

import com.projectj.projectj_java.app.categories.api.dto.request.CategoryRequest;
import com.projectj.projectj_java.app.categories.api.dto.request.UpdateCategoryRequest;
import com.projectj.projectj_java.app.categories.api.dto.response.CategoryResponse;
import com.projectj.projectj_java.app.categories.domain.model.Category;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryApiMapper {
    CategoryResponse toResponse(Category domain);
    List<CategoryResponse> toResponseList(List<Category> domainList);
    Category toDomain(CategoryRequest request);
    Category toDomain(UpdateCategoryRequest request);
}
