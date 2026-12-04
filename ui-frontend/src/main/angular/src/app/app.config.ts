import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { ApplicationConfig, importProvidersFrom, LOCALE_ID, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { routes } from './app.routes';
import { interceptorAutenticacao, ServicoReautenticacao } from '../d5';
import { interceptorErro } from './interceptor-erro';
import { ServicoReautenticacaoBootstrap } from '../d5/bootstrap/servico-reautenticacao-bootstrap';

registerLocaleData(localePt);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    { provide: LOCALE_ID, useValue: 'pt-BR' },
    provideRouter(routes),
    provideHttpClient(withInterceptors([interceptorErro, interceptorAutenticacao])),
    importProvidersFrom(NgbModule),
    { provide: ServicoReautenticacao, useClass: ServicoReautenticacaoBootstrap }
  ]
};
