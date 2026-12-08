import { TestBed } from '@angular/core/testing';
import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ListaProgramacaoComponent } from './lista-programacao.component';
import { Apresentacao } from '../programacao';

registerLocaleData(localePt);

async function exibir(apresentacoes: Apresentacao[]) {
  await TestBed.configureTestingModule({
    imports: [ListaProgramacaoComponent],
    providers: [{ provide: LOCALE_ID, useValue: 'pt-BR' }],
  }).compileComponents();
  const fixture = TestBed.createComponent(ListaProgramacaoComponent);
  fixture.componentRef.setInput('apresentacoes', apresentacoes);
  fixture.detectChanges();
  await fixture.whenStable();
  return fixture.nativeElement as HTMLElement;
}

describe('ListaProgramacaoComponent', () => {
  it('mostra horário, nome e palco na ordem recebida e indica o cancelamento', async () => {
    const tela = await exibir([
      { codigo: 'LUA', nome: 'Lua', palco: 'Verde', inicio: '2027-03-15T20:00:00', fim: '2027-03-15T21:00:00', cancelada: false },
      { codigo: 'SOL', nome: 'Sol Maior', palco: 'Verde', inicio: '2027-03-15T21:00:00', fim: '2027-03-15T22:00:00', cancelada: true },
    ]);

    const itens = Array.from(tela.querySelectorAll('li'));
    expect(itens.map((li) => li.querySelector('.nome')?.textContent?.trim())).toEqual(['Lua', 'Sol Maior']);
    expect(itens[0].textContent).toContain('20:00–21:00');
    expect(itens[0].textContent).toContain('Verde');
    expect(itens[0].textContent).not.toContain('Cancelada');
    expect(itens[1].textContent).toContain('Cancelada');
  });

  it('não oferece filtros, consulta nem edição', async () => {
    const tela = await exibir([
      { codigo: 'SOL', nome: 'Sol', palco: 'Azul', inicio: '2027-03-15T18:00:00', fim: '2027-03-15T19:00:00', cancelada: false },
    ]);

    expect(tela.querySelectorAll('button, input, select, textarea, form, a').length).toBe(0);
  });

  it('avisa quando não há programação publicada', async () => {
    const tela = await exibir([]);

    expect(tela.textContent).toContain('ainda não foi divulgada');
  });
});
