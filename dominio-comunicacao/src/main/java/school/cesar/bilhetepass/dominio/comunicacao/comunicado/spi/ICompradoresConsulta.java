package school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi;

import java.util.List;

public interface ICompradoresConsulta {
	// Usuários com pedido aprovado que contenha ingresso do lote informado.
	List<String> compradoresDoLote(String evento, String lote);
}
