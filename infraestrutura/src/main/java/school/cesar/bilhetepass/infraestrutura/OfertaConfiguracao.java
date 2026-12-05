package school.cesar.bilhetepass.infraestrutura;

import java.time.Clock;
import org.springframework.context.annotation.*;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.spi.*;
import school.cesar.bilhetepass.dominio.atendimento.chamado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.dominio.eventos.evento.OfertaDeIngressosServico;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.*;

@Configuration
public class OfertaConfiguracao {
	@Bean
	public AutorizacaoDeCategoriaEspecialServico autorizacaoDeCategoriaEspecialServico(ISegurancaServico seguranca,
			IAutorizacaoDeCategoriaEspecialRepositorio repositorio, IEquipeConsulta equipe, Clock relogio) {
		return AutorizacaoDeCategoriaEspecialServico.criar(seguranca, repositorio, equipe, relogio);
	}

	@Bean
	public OfertaDeIngressosServico ofertaDeIngressosServico(ISegurancaServico seguranca, IEventoRepositorio eventos,
			IMovimentacaoOferta movimento, ILocalConsulta locais) {
		return new OfertaDeIngressosServico(seguranca, eventos, movimento, locais);
	}
}
