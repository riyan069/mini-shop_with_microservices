package com.minishop.order;

public record OrderRequest(Long productId, int quantity) {
}