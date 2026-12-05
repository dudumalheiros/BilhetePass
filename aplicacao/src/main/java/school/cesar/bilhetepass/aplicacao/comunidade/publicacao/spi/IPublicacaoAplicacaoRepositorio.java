package school.cesar.bilhetepass.aplicacao.comunidade.publicacao.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.*;

public interface IPublicacaoAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<PublicacaoProjecao, PublicacaoConsulta> {
	record EventoDisponivel(String identificador, String nome) {}
	java.util.List<EventoDisponivel> eventosDisponiveis();
	void exigirEventoDisponivel(String evento);
	java.util.Optional<Double> media(String evento);

}
