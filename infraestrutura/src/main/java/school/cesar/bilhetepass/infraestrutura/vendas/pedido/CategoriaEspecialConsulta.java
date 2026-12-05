package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.time.Instant;
import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.ICategoriaEspecialConsulta;

@Component
public class CategoriaEspecialConsulta implements ICategoriaEspecialConsulta {
	private final school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.spi.IAutorizacaoDeCategoriaEspecialRepositorio autorizacoes;

	public CategoriaEspecialConsulta(school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.spi.IAutorizacaoDeCategoriaEspecialRepositorio autorizacoes) {
		this.autorizacoes = Objects.requireNonNull(autorizacoes);
	}

	@Override
	public boolean possuiAutorizacao(String comprador, String categoria, EventoIdentificador evento, Instant instante) {
		Objects.requireNonNull(comprador);
		Objects.requireNonNull(categoria);

		return autorizacoes.possuiAutorizacaoVigente(comprador,
				new school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador(evento.toString()), categoria, instante);
	}
}
