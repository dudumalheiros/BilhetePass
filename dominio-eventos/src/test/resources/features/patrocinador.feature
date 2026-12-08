# language: pt
Funcionalidade: Manter patrocinadores da plataforma
  Para divulgar quem apoia os eventos da plataforma
  Como integrante da organização
  Quero manter o cadastro dos patrocinadores

  Contexto:
    Dado que não existe nenhum patrocinador cadastrado

  @RN001
  Cenário: A organização inclui um patrocinador
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO" com o site "https://cervejariarecife.com.br"
    Então o patrocinador de CNPJ "11222333000181" passa a existir ativo

  @RN001
  Cenário: Um comprador não inclui patrocinadores
    Dado que estou autenticado como comprador sem acesso aos patrocinadores
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO" com o site "https://cervejariarecife.com.br"
    Então o cadastro do patrocinador é recusado por falta de autorização

  @RN001
  Cenário: Um comprador não consulta patrocinadores
    Dado que existe o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    E que estou autenticado como comprador sem acesso aos patrocinadores
    Quando eu consulto o patrocinador de CNPJ "11222333000181"
    Então o cadastro do patrocinador é recusado por falta de autorização

  @RN002
  Cenário: Não é possível incluir um CNPJ com dígitos verificadores errados
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "11222333000182" na cota "OURO" com o site ""
    Então o patrocinador é recusado com a mensagem "O CNPJ informado não é válido"

  @RN002
  Cenário: Não é possível incluir um CNPJ com quantidade errada de dígitos
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "1122233300018" na cota "OURO" com o site ""
    Então o patrocinador é recusado com a mensagem "O CNPJ deve conter 14 dígitos"

  @RN002
  Cenário: Não é possível incluir um CNPJ de dígitos repetidos
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "11111111111111" na cota "OURO" com o site ""
    Então o patrocinador é recusado com a mensagem "O CNPJ informado não é válido"

  @RN003
  Cenário: Não é possível incluir dois patrocinadores com o mesmo CNPJ
    Dado que estou autenticado como integrante da organização
    E que existe o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    Quando eu incluo o patrocinador "Outra Empresa" de CNPJ "11222333000181" na cota "PRATA" com o site ""
    Então o patrocinador é recusado com a mensagem "Já existe um patrocinador com o CNPJ 11222333000181"

  @RN003
  Cenário: Não é possível alterar o CNPJ para o de outro patrocinador
    Dado que estou autenticado como integrante da organização
    E que existe o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    E que existe o patrocinador "Banco do Mangue" de CNPJ "45678912000155" na cota "PRATA"
    Quando eu altero o CNPJ do patrocinador "Banco do Mangue" para "11222333000181"
    Então o patrocinador é recusado com a mensagem "Já existe um patrocinador com o CNPJ 11222333000181"

  @RN003
  Cenário: Alterar a cota mantendo o próprio CNPJ
    Dado que estou autenticado como integrante da organização
    E que existe o patrocinador "Banco do Mangue" de CNPJ "45678912000155" na cota "PRATA"
    Quando eu altero a cota do patrocinador "Banco do Mangue" para "OURO"
    Então o patrocinador "Banco do Mangue" passa a ter a cota "OURO"

  @RN004
  Cenário: Incluir um patrocinador sem site
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "BRONZE" com o site ""
    Então o patrocinador de CNPJ "11222333000181" passa a existir ativo

  @RN004
  Cenário: Não é possível incluir um site sem http ou https
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO" com o site "cervejariarecife.com.br"
    Então o patrocinador é recusado com a mensagem "O site deve ser um endereço http:// ou https:// com domínio"

  @RN004
  Cenário: Não é possível incluir um site sem domínio
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO" com o site "https://localhost"
    Então o patrocinador é recusado com a mensagem "O site deve ser um endereço http:// ou https:// com domínio"

  @RN005
  Cenário: Não é possível incluir um patrocinador inativo
    Dado que estou autenticado como integrante da organização
    Quando eu incluo o patrocinador inativo "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    Então o patrocinador é recusado com a mensagem "Um patrocinador é sempre incluído ativo"

  @RN005
  Cenário: Desativar um patrocinador
    Dado que estou autenticado como integrante da organização
    E que existe o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    Quando eu desativo o patrocinador "Cervejaria Recife"
    Então o patrocinador "Cervejaria Recife" fica inativo

  @RN005
  Cenário: Não é possível alterar a cota de um patrocinador inativo
    Dado que estou autenticado como integrante da organização
    E que existe o patrocinador inativo "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    Quando eu altero a cota do patrocinador "Cervejaria Recife" para "PRATA"
    Então o patrocinador é recusado com a mensagem "Um patrocinador inativo só pode ser reativado"

  @RN005
  Cenário: Reativar um patrocinador inativo
    Dado que estou autenticado como integrante da organização
    E que existe o patrocinador inativo "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    Quando eu reativo o patrocinador "Cervejaria Recife"
    Então o patrocinador de CNPJ "11222333000181" passa a existir ativo

  Cenário: A organização exclui um patrocinador
    Dado que estou autenticado como integrante da organização
    E que existe o patrocinador "Cervejaria Recife" de CNPJ "11222333000181" na cota "OURO"
    Quando eu excluo o patrocinador "Cervejaria Recife"
    Então o patrocinador "Cervejaria Recife" deixa de existir
