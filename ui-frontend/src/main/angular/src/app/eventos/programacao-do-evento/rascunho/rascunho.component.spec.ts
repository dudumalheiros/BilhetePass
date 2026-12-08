import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { of } from 'rxjs';
import { RascunhoComponent } from './rascunho.component';
import { Rascunho } from '../programacao';

registerLocaleData(localePt);

const SOL = {
  codigo: 'SOL',
  nome: 'Sol',
  palco: 'Azul',
  inicio: '2027-03-15T18:00:00',
  fim: '2027-03-15T19:00:00',
  cancelada: false,
};
const LUA = { ...SOL, codigo: 'LUA', nome: 'Lua', palco: 'Verde', inicio: '2027-03-15T20:00:00', fim: '2027-03-15T21:00:00' };

async function abrir() {
  const recurso: Rascunho = {
    evento: { identificador: 'E1', nome: 'Festival', inicio: '2027-03-15T16:00:00', termino: '2027-03-16T02:00:00' },
    rascunho: { palcos: ['Azul', 'Verde'], apresentacoes: [SOL, LUA] },
    publicada: [SOL],
  };
  await TestBed.configureTestingModule({
    imports: [RascunhoComponent],
    providers: [
      provideRouter([]),
      provideHttpClient(),
      provideHttpClientTesting(),
      { provide: LOCALE_ID, useValue: 'pt-BR' },
      { provide: ActivatedRoute, useValue: { data: of({ recurso }) } },
    ],
  }).compileComponents();
  const fixture = TestBed.createComponent(RascunhoComponent);
  fixture.detectChanges();
  await fixture.whenStable();
  return fixture;
}

const botoes = (tela: HTMLElement) =>
  Array.from(tela.querySelectorAll('button')).map((b) => b.textContent?.trim());

describe('RascunhoComponent', () => {
  it('distingue salvar o rascunho de publicar', async () => {
    const tela = (await abrir()).nativeElement as HTMLElement;

    expect(botoes(tela)).toContain('Salvar rascunho');
    expect(botoes(tela)).toContain('Publicar');
  });

  it('só permite remover atrações não publicadas; as publicadas são canceladas', async () => {
    const tela = (await abrir()).nativeElement as HTMLElement;
    const linhas = Array.from(tela.querySelectorAll('tbody tr'));

    const sol = linhas.find((l) => l.textContent?.includes('Código SOL'))!;
    const lua = linhas.find((l) => l.textContent?.includes('Código LUA'))!;
    expect(sol.textContent).toContain('Cancelar apresentação');
    expect(sol.textContent).not.toContain('Remover');
    expect(lua.textContent).toContain('Remover');
  });

  it('mostra a mensagem do servidor quando o salvamento é recusado', async () => {
    const fixture = await abrir();
    const http = TestBed.inject(HttpTestingController);

    const salvando = fixture.componentInstance.salvar();
    http
      .expectOne('backend/eventos/programacao-do-evento/E1/salvar')
      .flush({ mensagem: 'Conflito de horários no palco Azul' }, { status: 422, statusText: 'Unprocessable' });
    await salvando;
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('[role=alert]')?.textContent).toContain(
      'Conflito de horários no palco Azul',
    );
  });
});
