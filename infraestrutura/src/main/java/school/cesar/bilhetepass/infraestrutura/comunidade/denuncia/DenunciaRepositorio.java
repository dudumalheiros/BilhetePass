package school.cesar.bilhetepass.infraestrutura.comunidade.denuncia;

import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPublicacaoRepositorio;
import school.cesar.bilhetepass.infraestrutura.comunidade.publicacao.*;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.spi.IDenunciaRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.*;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class DenunciaRepositorio extends AgregadoRepositorioAbstrato<DenunciaIdentificador, Denuncia, Long, DenunciaJpa> implements IDenunciaRepositorio {
	private final IDenunciaRepositorioJpa dados;
	private final IPublicacaoRepositorioJpa posts;
	private final IPublicacaoRepositorio publicacoes;
	public DenunciaRepositorio(IDenunciaRepositorioJpa dados, IPublicacaoRepositorioJpa posts, IPublicacaoRepositorio publicacoes) {
		super(dados,"Denúncia inexistente: %s");
		this.dados = dados;
		this.posts = posts;
		this.publicacoes = publicacoes;
	}
	@Override
	protected Long paraIdentificadorJpa(DenunciaIdentificador id) {
		try { return Long.valueOf(id.toString()); }
		catch (NumberFormatException e) { throw new AgregadoInexistenteExcecao("Identificador inválido: " + id); }
	}
	@Override
	public boolean existePorIdentificador(DenunciaIdentificador id) {
		try { return super.existePorIdentificador(id); }
		catch (AgregadoInexistenteExcecao e) { return false; }
	}
	@Override
	protected DenunciaJpa paraJpa(Denuncia a) {
		var j = new DenunciaJpa();
		j.id = a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		j.autor = a.denunciante();
		j.motivo = a.motivo();
		j.recebida = a.recebidaEm();
		j.decisao = a.decisao().map(Enum::name).orElse(null);
		j.publicacao = posts.getReferenceById(Long.valueOf(a.publicacao().toString()));
		return j;
	}
	@Override
	protected Denuncia paraAgregado(DenunciaJpa j) {
		return new Denuncia(Optional.of(new DenunciaIdentificador(Objects.requireNonNull(j.id).toString())),
				new PublicacaoIdentificador(j.publicacao.identificador().toString()), j.autor, j.motivo, j.recebida,
				Optional.ofNullable(j.decisao).map(DecisaoModeracao.Acao::valueOf));
	}
	@Override
	public void registrarDecisao(Denuncia anterior, Denuncia decidida, Publicacao publicacao) {
		var salva = dados.bloquear(paraIdentificadorJpa(anterior.identificador().orElseThrow())).orElseThrow();
		if (!paraAgregado(salva).equals(anterior)) throw new IllegalStateException("A denúncia já foi alterada");
		posts.bloquear(Long.valueOf(decidida.publicacao().toString())).orElseThrow();
		var atual = publicacoes.buscarPorIdentificador(decidida.publicacao());
		publicacoes.alterar(atual.moderar(publicacao.historico().getLast()));
		super.alterar(decidida);
	}
}
