package com.projectj.projectj_java.app.providers.api.mapper;

import com.projectj.projectj_java.app.providers.api.dto.request.ProviderRequest;
import com.projectj.projectj_java.app.providers.api.dto.request.UpdateProviderRequest;
import com.projectj.projectj_java.app.providers.api.dto.response.ProviderResponse;
import com.projectj.projectj_java.app.providers.domain.model.Provider;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProviderApiMapper {
    
    Provider toDomain(ProviderRequest request);
    
    Provider toDomain(UpdateProviderRequest request);
    
    ProviderResponse toResponse(Provider provider);
    
    List<ProviderResponse> toResponseList(List<Provider> providers);
}
