package school.cesar.bilhetepass.dominio.eventos.programacaodoevento;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;
import java.util.*;
import io.cucumber.java.pt.*;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.*;
import school.cesar.bilhetepass.dominio.eventos.evento.*;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.*;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.spi.IProgramacaoDoEventoRepositorio;

public class ProgramacaoDoEventoStepDefinitions {
    private final EventoIdentificador id = new EventoIdentificador("Festival");
    private final Evento evento = mock(Evento.class);
    private final IEventoRepositorio eventos = mock(IEventoRepositorio.class);
    private final IProgramacaoDoEventoRepositorio repo = mock(IProgramacaoDoEventoRepositorio.class);
    private final ISegurancaServico sessao = mock(ISegurancaServico.class);
    private final IMovimentacaoOferta acesso = mock(IMovimentacaoOferta.class);
    private final ProgramacaoDoEventoServico servico = new ProgramacaoDoEventoServico(eventos,repo,sessao,acesso);
    private ProgramacaoDoEvento persistida;
    private List<String> palcos;
    private List<Apresentacao> exibida;
    private IllegalArgumentException erro;

    private LocalDateTime hora(String texto) {
        var partes = texto.split("h");
        return LocalDate.of(2026,7,10).atTime(Integer.parseInt(partes[0]), partes.length == 2 ? Integer.parseInt(partes[1]) : 0);
    }
    private Apresentacao sol() { return new Apresentacao("S","Sol","Azul",hora("18h"),hora("19h"),false); }
    private Apresentacao lua() { return new Apresentacao("L","Lua","Verde",hora("20h"),hora("21h"),false); }
    private Apresentacao alterada() { return new Apresentacao("S","Sol Maior","Verde",hora("21h"),hora("22h"),false); }
    private void salvar(Apresentacao... itens) { servico.salvarRascunho(id,new GradeProgramacao(palcos,List.of(itens))); }
    private List<Apresentacao> publica() { return servico.listarPublicadas(id); }

    @Dado("que Lia organiza o evento cadastrado Festival, das 18h às 23h de 10 de julho")
    public void preparar() {
        when(sessao.getUsuario()).thenReturn("Lia");
        when(acesso.organiza("Lia",id)).thenReturn(true);
        when(eventos.buscarPorIdentificador(id)).thenReturn(evento);
        when(evento.getIdentificador()).thenReturn(Optional.of(id));
        when(evento.getInicio()).thenReturn(hora("18h"));
        when(evento.getTermino()).thenReturn(hora("23h"));
        when(repo.existePorIdentificador(id)).thenAnswer(i -> persistida != null);
        when(repo.buscarPorIdentificador(id)).thenAnswer(i -> persistida);
        when(repo.incluir(any())).thenAnswer(i -> persistida = i.getArgument(0));
        doAnswer(i -> {persistida = i.getArgument(0); return null;}).when(repo).alterar(any());
    }
    @E("que Lia definiu os palcos Azul e Verde para o Festival")
    public void definirPalcos() { palcos = List.of("Azul","Verde"); }
    @Dado("que Lia salvou uma atração no rascunho do Festival")
    public void salvarSol() { salvar(sol()); }
    @Quando("{} tenta {} a programação do Festival")
    public void tentarGerir(String pessoa,String acao) {
        when(sessao.getUsuario()).thenReturn(pessoa.split(",")[0]);
        assertThrows(NaoAutorizadoExcecao.class, () -> {
            if (acao.equals("editar")) salvar(lua()); else servico.publicar(id);
        });
    }
    @Então("a operação é recusada e o rascunho permanece inalterado e sem publicação")
    public void inalterado() { assertEquals(List.of(sol()),persistida.rascunho().apresentacoes()); assertTrue(publica().isEmpty()); }
    @Quando("Lia tenta criar uma grade para um código de evento inexistente")
    public void inexistente() {
        var outro = new EventoIdentificador("ausente");
        when(eventos.buscarPorIdentificador(outro)).thenThrow(new AgregadoInexistenteExcecao("Evento inexistente"));
        assertThrows(AgregadoInexistenteExcecao.class, () -> servico.salvarRascunho(outro,new GradeProgramacao(palcos,List.of(sol()))));
    }
    @Então("nenhuma grade é criada para esse código")
    public void naoCriada() { verify(repo,never()).incluir(any()); }
    @Dado("que a atração Sol ocupa o palco Azul das 18h às 19h")
    public void ocupar() { salvarSol(); }
    @Quando("Lia tenta salvar Lua no palco {} das {} às {}")
    public void tentarHorario(String palco,String inicio,String fim) {
        try { salvar(sol(),new Apresentacao("L","Lua",palco,hora(inicio),hora(fim),false)); }
        catch (IllegalArgumentException e) { erro = e; }
    }
    @Então("o resultado é {}")
    public void resultado(String esperado) {
        if (esperado.equals("atração salva")) {
            assertNull(erro); assertEquals(2,persistida.rascunho().apresentacoes().size()); return;
        }
        var mensagem = switch (esperado) {
            case "conflito com Sol" -> "Conflito de horários";
            case "fora do intervalo do evento" -> "fora do intervalo";
            case "duração inválida" -> "Duração inválida";
            default -> throw new AssertionError(esperado);
        };
        assertNotNull(erro); assertTrue(erro.getMessage().contains(mensagem));
        assertEquals(List.of(sol()),persistida.rascunho().apresentacoes());
    }
    @Dado("que há uma grade publicada com atrações até as 20h")
    public void gradeAnterior() { salvar(new Apresentacao("S","Sol","Azul",hora("18h"),hora("20h"),false)); servico.publicar(id); exibida = publica(); }
    @E("que Lia salvou no rascunho uma apresentação das 21h às 22h")
    public void salvarTardia() { salvar(exibida.getFirst(),new Apresentacao("M","Mar","Verde",hora("21h"),hora("22h"),false)); }
    @E("que o término do evento foi antecipado para as 21h")
    public void antecipar() { when(evento.getTermino()).thenReturn(hora("21h")); }
    @Quando("Lia tenta publicar o rascunho")
    public void tentarPublicar() { assertThrows(IllegalArgumentException.class, () -> servico.publicar(id)); }
    @Então("a publicação é recusada e a página continua mostrando a versão anterior")
    public void versaoAnterior() { assertEquals(exibida,publica()); }

    @Dado("que Lia salvou Lua às 20h no palco Verde e Sol às 18h no palco Azul")
    public void salvarDuas() { salvar(lua(),sol()); }
    @E("que nenhuma atração do rascunho aparece na página pública")
    public void invisivel() { assertTrue(publica().isEmpty()); }
    @Quando("Lia publica a programação e Bia abre a página do Festival")
    public void abrir() { servico.publicar(id); when(sessao.getUsuario()).thenReturn("Bia"); exibida = publica(); }
    @Então("Bia vê Sol antes de Lua, com o dia, o horário, o nome e o palco de cada atração")
    public void ordemInicial() { assertEquals(List.of(sol(),lua()),exibida); }
    @E("a lista aparece sem filtros, botão de consulta ou controles de edição")
    public void leituraPublica() {
        assertEquals(exibida,servico.listarPublicadas(id));
        assertThrows(UnsupportedOperationException.class, () -> exibida.clear());
        assertThrows(NaoAutorizadoExcecao.class, () -> servico.abrirRascunho(id));
    }
    @Dado("que a versão publicada mostra Sol às 18h no palco Azul e Lua às 20h no palco Verde")
    public void publicarDuas() { salvarDuas(); servico.publicar(id); }
    @Quando("Lia renomeia Sol para Sol Maior, muda sua apresentação para o palco Verde das 21h às 22h e salva o rascunho")
    public void editar() { salvar(alterada(),lua()); }
    @Então("quem abre a página ainda vê Sol às 18h no palco Azul antes de Lua")
    public void preservar() { assertEquals(List.of(sol(),lua()),publica()); }
    @Quando("Lia publica a alteração")
    public void republicar() { servico.publicar(id); }
    @Então("quem abre a página vê Lua às 20h antes de Sol Maior às 21h no palco Verde")
    public void novaOrdem() { assertEquals(List.of(lua(),alterada()),publica()); }
    @E("a entrada antiga de Sol já não aparece")
    public void semAntiga() { assertFalse(publica().contains(sol())); }
    @Dado("que Sol está publicada no palco Azul das 18h às 19h")
    public void publicarSol() { salvarSol(); servico.publicar(id); }
    private Apresentacao cancelada() { return new Apresentacao("S","Sol","Azul",hora("18h"),hora("19h"),true); }
    private Apresentacao mar() { return new Apresentacao("M","Mar","Azul",hora("18h"),hora("19h"),false); }
    @Quando("Lia cancela Sol no rascunho e adiciona Mar ao mesmo palco e horário")
    public void cancelar() { salvar(cancelada(),mar()); }
    @Então("Mar pode ser salva sem conflito")
    public void marSalva() { assertTrue(servico.abrirRascunho(id).apresentacoes().contains(mar())); }
    @Quando("Lia publica essa grade")
    public void publicarCancelamento() { servico.publicar(id); }
    @Então("a página mostra Sol como cancelada e Mar como ativa no palco Azul das 18h às 19h")
    public void liberado() { assertEquals(Set.of(cancelada(),mar()),Set.copyOf(publica())); }
}
