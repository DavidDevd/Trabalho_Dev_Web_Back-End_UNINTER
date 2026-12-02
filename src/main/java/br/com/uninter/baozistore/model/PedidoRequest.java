package br.com.uninter.baozistore.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Corpo JSON recebido em POST/PUT /pedidos.
 * Exemplo: { "clienteId": 1, "produtoId": 1, "quantidade": 12 }
 */
public record PedidoRequest(
        @NotNull(message = "clienteId é obrigatório") Long clienteId,
        @NotNull(message = "produtoId é obrigatório") Long produtoId,
        @NotNull(message = "quantidade é obrigatória")
        @Positive(message = "quantidade deve ser maior que zero") Integer quantidade
) {
}
