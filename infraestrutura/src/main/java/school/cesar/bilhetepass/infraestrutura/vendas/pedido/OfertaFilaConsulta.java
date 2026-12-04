package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IOfertaFilaConsulta;
import school.cesar.bilhetepass.infraestrutura.vendas.filaespera.IFilaEsperaRepositorioJpa;

@Component
public class OfertaFilaConsulta implements IOfertaFilaConsulta {
	private final IFilaEsperaRepositorioJpa repositorioJpa;

	public OfertaFilaConsulta(IFilaEsperaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public int contarUnidadesOfertadas(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		return repositorioJpa.contarOfertasAtivasPorLote(lote.toString());
	}
}
