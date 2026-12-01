# Roteiro de testes manuais

Use duas contas já com perfil definido (almoxarife e solicitante), cada uma num aparelho ou emulador.

## NC5. Listas e estado vazio
- [ ] Com o banco limpo, **Itens do estoque** mostra "Nenhum item cadastrado".
- [ ] Almoxarife: **Requisições pendentes** vazia mostra "Nenhuma requisição pendente".
- [ ] Solicitante: **Minhas requisições** vazia mostra "Você ainda não fez requisições".
- [ ] **Itens abaixo do mínimo** sem itens críticos mostra a mensagem de estoque ok.
- [ ] Histórico de um item novo mostra "Nenhuma movimentação".
- [ ] Buscar um texto que não existe mostra "Nenhum item encontrado".

## NC6. Validação de formulários
- [ ] Cadastro de conta: nome curto, e-mail inválido, senha com menos de 6 caracteres e senhas diferentes mostram mensagem em português.
- [ ] Login com campos vazios mostra mensagem e não derruba o app.
- [ ] Cadastro de item: todos os campos vazios, `abc` no saldo, `-5` no mínimo, `1,5` no saldo, código com `/`: mensagem em cada campo, nada é salvo.
- [ ] Entrada e requisição: vazio, `0`, `-1`, `abc`, `99999999999999`: mensagem de erro, saldo não muda.

## NC7. Rotação de tela
Digite sem enviar, gire o aparelho e confira que o texto continua:
- [ ] Login (e-mail e senha).
- [ ] Criar conta (4 campos).
- [ ] Novo item (6 campos, incluindo o código vindo da leitura).
- [ ] Ficha do item: quantidade da entrada (almoxarife) e da requisição (solicitante).
- [ ] Busca na lista de itens.

## Fluxo da demonstração (roteiro do professor)
1. [ ] Ler o código de barras de um produto real e abrir a ficha.
2. [ ] Solicitante pede quantidade maior que o saldo; almoxarife tenta atender e o app recusa.
3. [ ] Almoxarife registra uma entrada e atende a requisição.
4. [ ] O item cai abaixo do mínimo e aparece na lista de alerta.
5. [ ] O histórico do item mostra a entrada e a saída com saldo após cada uma.
