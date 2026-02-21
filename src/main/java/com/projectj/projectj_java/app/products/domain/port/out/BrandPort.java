package com.projectj.projectj_java.app.products.domain.port.out;

import java.util.Map;
import java.util.Set;

public interface BrandPort {
    Map<Long, String> obtenerNombresPorIds(Set<Long> ids);
}
