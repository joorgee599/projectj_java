package com.projectj.projectj_java.shared.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagedApiReturn<T> {
    private boolean success;
    private String message;
    private List<T> data;
    private long totalElements;
    private int totalPages;
    private int page;
    private int size;

    public static <T> PagedApiReturn<T> ok(String message, Page<T> pageResult) {
        return new PagedApiReturn<>(
                true,
                message,
                pageResult.getContent(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.getNumber(),
                pageResult.getSize()
        );
    }
}
