package school.cesar.bilhetepass.dominio.espacos.locacao.spi;

import java.util.List;
import java.util.Optional;

import school.cesar.bilhetepass.dominio.Dinheiro;

public interface IEspacoConsulta {
	Optional<Espaco> buscar(String codigo);

	List<Espaco> listar();

	record Espaco(String codigo, String nome, String cidade, int capacidade, Dinheiro valorHora) {
	}
}
