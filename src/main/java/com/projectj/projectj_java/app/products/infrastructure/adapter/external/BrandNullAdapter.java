package com.projectj.projectj_java.app.products.infrastructure.adapter.external;

import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class BrandNullAdapter implements BrandPort {

    @Override
    public Map<Long, String> obtenerNombresPorIds(Set<Long> ids) {
        return Map.of();
    }
}
