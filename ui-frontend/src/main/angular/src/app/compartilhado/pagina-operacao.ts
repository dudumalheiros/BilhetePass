import { inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { firstValueFrom, map } from 'rxjs';
import { ServicoNotificacao } from '../../d5';

export const idUrl = encodeURIComponent;
export interface Pesquisa<T> {
  resultado: { projecoes: T[]; total: number };
  consulta: { indicePagina: number; tamanhoPagina: number };
}

export abstract class PaginaOperacao<T> {
  protected readonly http = inject(HttpClient);
  protected readonly rota = inject(ActivatedRoute);
  protected readonly router = inject(Router);
  private readonly avisos = inject(ServicoNotificacao);
  readonly dados = toSignal(this.rota.data.pipe(map((d) => d['recurso'] as T)), {
    requireSync: true,
  });
  readonly ocupado = signal(false);
  readonly erro = signal('');
  async enviar(url: string, corpo: unknown, sucesso: string, concluir?: () => void) {
    if (this.ocupado()) return;
    this.ocupado.set(true);
    this.erro.set('');
    try {
      await firstValueFrom(this.http.post(url, corpo));
      this.avisos.publicar('sucesso', sucesso);
      concluir?.();
      await this.router.navigateByUrl(this.router.url, {
        onSameUrlNavigation: 'reload',
        replaceUrl: true,
      });
    } catch (e) {
      this.erro.set(
        (e as { error?: { mensagem?: string } })?.error?.mensagem ??
          'Não foi possível atualizar a tela. Confira sua conexão.',
      );
    } finally {
      this.ocupado.set(false);
    }
  }
  pagina(indice: number) {
    return this.router.navigate([], {
      relativeTo: this.rota,
      queryParams: { indicePagina: indice },
      queryParamsHandling: 'merge',
    });
  }
}
