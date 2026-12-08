import { Component, computed, inject, linkedSignal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ServicoNotificacao } from '../../../../d5';
import { PaginaOperacao } from '../../../compartilhado/pagina-operacao';
import { ListaProgramacaoComponent } from '../lista/lista-programacao.component';
import { Apresentacao, GradeProgramacao, Rascunho, programacaoUrl } from '../programacao';

/** Converte "2027-03-15T20:00:00" para o formato de um campo datetime-local. */
const paraCampo = (instante: string) => instante.slice(0, 16);

function novoCodigo() {
  return 'A' + Date.now().toString(36).toUpperCase() + Math.random().toString(36).slice(2, 5).toUpperCase();
}

@Component({
  selector: 'app-programacao-rascunho',
  imports: [DatePipe, FormsModule, RouterLink, ListaProgramacaoComponent],
  templateUrl: './rascunho.component.html',
  styleUrl: './rascunho.component.scss',
})
export class RascunhoComponent extends PaginaOperacao<Rascunho> {
  private readonly notificacao = inject(ServicoNotificacao);

  readonly palcos = linkedSignal(() => [...this.dados().rascunho.palcos]);
  readonly atracoes = linkedSignal<Apresentacao[]>(() =>
    this.dados().rascunho.apresentacoes.map((a) => ({ ...a, inicio: paraCampo(a.inicio), fim: paraCampo(a.fim) })),
  );
  /** Indica edições feitas na tela e ainda não gravadas no rascunho. */
  readonly alterado = linkedSignal(() => {
    this.dados();
    return false;
  });
  readonly publicadas = computed(() => new Set(this.dados().publicada.map((a) => a.codigo)));

  novoPalco = '';
  nova = { nome: '', palco: '', inicio: '', fim: '' };

  private get url() {
    return programacaoUrl(this.dados().evento.identificador);
  }

  marcarAlteracao() {
    this.alterado.set(true);
    this.erro.set('');
  }

  emUso(palco: string) {
    return this.atracoes().some((a) => a.palco === palco);
  }

  adicionarPalco() {
    const nome = this.novoPalco.trim();
    if (!nome) return;
    if (this.palcos().some((p) => p.toLowerCase() === nome.toLowerCase())) {
      this.erro.set(`O palco ou sala ${nome} já está na lista.`);
      return;
    }
    this.palcos.update((lista) => [...lista, nome]);
    this.novoPalco = '';
    this.nova.palco ||= nome;
    this.marcarAlteracao();
  }

  removerPalco(palco: string) {
    if (this.emUso(palco)) return;
    this.palcos.update((lista) => lista.filter((p) => p !== palco));
    if (this.nova.palco === palco) this.nova.palco = '';
    this.marcarAlteracao();
  }

  adicionarAtracao() {
    const { nome, palco, inicio, fim } = this.nova;
    this.atracoes.update((lista) => [
      ...lista,
      { codigo: novoCodigo(), nome: nome.trim(), palco, inicio, fim, cancelada: false },
    ]);
    this.nova = { nome: '', palco, inicio: '', fim: '' };
    this.marcarAlteracao();
  }

  /** Apenas atrações que o participante ainda não viu podem ser removidas; as publicadas são canceladas. */
  removerAtracao(atracao: Apresentacao) {
    if (this.publicadas().has(atracao.codigo)) return;
    this.atracoes.update((lista) => lista.filter((a) => a !== atracao));
    this.marcarAlteracao();
  }

  alternarCancelamento(atracao: Apresentacao) {
    atracao.cancelada = !atracao.cancelada;
    this.atracoes.update((lista) => [...lista]);
    this.marcarAlteracao();
  }

  private corpo(): GradeProgramacao {
    return {
      palcos: this.palcos(),
      apresentacoes: this.atracoes().map((a) => ({ ...a, nome: a.nome.trim() })),
    };
  }

  private gravarRascunho() {
    return firstValueFrom(this.http.post(this.url + '/salvar', this.corpo()));
  }

  salvar() {
    return this.executar(
      () => this.gravarRascunho(),
      'Rascunho salvo. O participante continua vendo a última versão publicada.',
    );
  }

  /** Publica exatamente o que está na tela: grava o rascunho e, em seguida, publica-o. */
  publicar() {
    return this.executar(async () => {
      await this.gravarRascunho();
      await firstValueFrom(this.http.post(this.url + '/publicar', {}));
    }, 'Programação publicada. O participante já vê esta versão na página do evento.');
  }

  private async executar(acao: () => Promise<unknown>, sucesso: string) {
    if (this.ocupado()) return;
    this.ocupado.set(true);
    this.erro.set('');
    try {
      await acao();
      this.notificacao.publicar('sucesso', sucesso);
      await this.router.navigateByUrl(this.router.url, { onSameUrlNavigation: 'reload', replaceUrl: true });
    } catch (e) {
      this.erro.set(
        (e as { error?: { mensagem?: string } })?.error?.mensagem ?? 'Não foi possível concluir a operação.',
      );
    } finally {
      this.ocupado.set(false);
    }
  }
}
