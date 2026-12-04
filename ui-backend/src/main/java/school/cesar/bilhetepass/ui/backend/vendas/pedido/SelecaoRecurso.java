package school.cesar.bilhetepass.ui.backend.vendas.pedido;

import org.jspecify.annotations.Nullable;

public record SelecaoRecurso(String lote, int quantidade, @Nullable String categoria) {
}
