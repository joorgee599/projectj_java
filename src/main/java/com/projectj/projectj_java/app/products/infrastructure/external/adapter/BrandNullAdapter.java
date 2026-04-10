package com.projectj.projectj_java.app.products.infrastructure.external.adapter;

import com.projectj.projectj_java.app.products.domain.port.out.BrandPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Profile("!microservice & !monolith")
@Component
public class BrandNullAdapter implements BrandPort {

    @Override
    public Map<Long, String> getNamesById(Set<Long> ids) {
        return Map.of();
    }
}