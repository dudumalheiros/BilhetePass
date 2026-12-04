import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ServicoNotificacao } from '../d5';

const MENSAGENS_PADRAO: Record<number, string> = {
  403: 'Você não tem permissão para esta operação.',
  404: 'O registro informado não existe.',
};

const MENSAGEM_GENERICA = 'Não foi possível concluir a operação.';

function mensagemDe(erro: HttpErrorResponse): string {
  const informada: unknown = erro.error?.mensagem;
  if (typeof informada === 'string' && informada !== '') {
    return informada;
  }

  return MENSAGENS_PADRAO[erro.status] ?? MENSAGEM_GENERICA;
}

function deveNotificar(erro: unknown): erro is HttpErrorResponse {
  return erro instanceof HttpErrorResponse && erro.status !== 0 && erro.status !== 401;
}

export const interceptorErro: HttpInterceptorFn = (requisicao, proximo) => {
  const servicoNotificacao = inject(ServicoNotificacao);

  if (!requisicao.url.startsWith('backend/')) {
    return proximo(requisicao);
  }

  return proximo(requisicao).pipe(
    catchError(erro => {
      if (deveNotificar(erro)) {
        servicoNotificacao.publicar('erro', mensagemDe(erro));
      }

      return throwError(() => erro);
    })
  );
};
