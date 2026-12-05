package school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.spi;

import java.time.Instant;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecial;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.AutorizacaoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;

public interface IAutorizacaoDeCategoriaEspecialRepositorio extends IAgregadoRepositorio<AutorizacaoIdentificador, AutorizacaoDeCategoriaEspecial> {
	Instant terminoDoEventoPublicado(EventoIdentificador evento);

	boolean possuiAutorizacaoVigente(String comprador, EventoIdentificador evento, String categoria, Instant instante);
}
