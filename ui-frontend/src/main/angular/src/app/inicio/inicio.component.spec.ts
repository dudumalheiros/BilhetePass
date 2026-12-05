import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ServicoAutenticacao } from '../../d5';
import { routes } from '../app.routes';
import { InicioComponent } from './inicio.component';

async function mostrar(perfil: Record<string, Record<string, boolean>>) {
  await TestBed.configureTestingModule({
    imports: [InicioComponent],
    providers: [
      provideRouter(routes),
      { provide: ServicoAutenticacao, useValue: { autorizacoesDe: (nome: string) => perfil[nome] } },
    ],
  }).compileComponents();
  const fixture = TestBed.createComponent(InicioComponent);
  await fixture.whenStable();
  return fixture.nativeElement as HTMLElement;
}

describe('Atalhos da página inicial', () => {
  it('oferece categoria especial e avaliações ao comprador', async () => {
    const painel = await mostrar({
      chamado: { incluir: true },
      autorizacaoDeCategoriaEspecial: { buscar: true },
      publicacao: { buscar: true },
    });
    expect(painel.querySelector('a[href="/atendimento/autorizacao-de-categoria-especial/pesquisa"]')?.textContent).toContain('Solicitar');
    expect(painel.querySelector('a[href="/comunidade/publicacao/pesquisa"]')?.textContent).toContain('avaliações');
    expect(painel.textContent).not.toContain('Em outras funcionalidades');
    expect(painel.textContent).not.toContain('Moderar publicações');
  });

  it('encaminha o organizador para escolher o evento e a equipe para as filas', async () => {
    const painel = await mostrar({
      evento: { incluir: true, buscar: true }, chamado: { decidir: true },
      autorizacaoDeCategoriaEspecial: { buscar: true }, denuncia: { buscar: true },
    });
    expect(painel.querySelector('a[href="/eventos/evento/pesquisa"]')?.textContent).toContain('oferta');
    expect(painel.querySelector('a[href="/comunidade/denuncia/pesquisa"]')?.textContent).toContain('Moderar');
    expect(painel.querySelector('a[href="/atendimento/autorizacao-de-categoria-especial/pesquisa"]')?.textContent).toContain('Analisar');
  });

  it('omite os atalhos quando falta a autorização de consulta', async () => {
    const painel = await mostrar({ chamado: { incluir: true, decidir: true } });
    expect(painel.querySelector('a[href*="categoria-especial"], a[href*="/comunidade/"]')).toBeNull();
  });
});
