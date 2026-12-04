package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IChamadoRepositorio;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.ICategoriaEspecialConsulta;

@Component
public class CategoriaEspecialConsulta implements ICategoriaEspecialConsulta {
	private final IChamadoRepositorio chamadoRepositorio;

	public CategoriaEspecialConsulta(IChamadoRepositorio chamadoRepositorio) {
		this.chamadoRepositorio = Objects.requireNonNull(chamadoRepositorio);
	}

	@Override
	public boolean possuiAutorizacao(String comprador, String categoria) {
		Objects.requireNonNull(comprador);
		Objects.requireNonNull(categoria);

		return chamadoRepositorio.existeAutorizacaoDeCategoriaEspecial(comprador, categoria);
	}
}
