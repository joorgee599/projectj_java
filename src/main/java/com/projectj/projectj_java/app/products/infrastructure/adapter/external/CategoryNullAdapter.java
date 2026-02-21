package com.projectj.projectj_java.app.products.infrastructure.adapter.external;

import com.projectj.projectj_java.app.products.domain.port.out.CategoryPort;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class CategoryNullAdapter implements CategoryPort {

    @Override
    public Map<Long, String> obtenerNombresPorIds(Set<Long> ids) {
        return Map.of();
    }
}
