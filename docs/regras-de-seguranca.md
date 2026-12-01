# Regras de segurança do Firestore (NC3 e NC4)

As regras estão em `firestore.rules`. Para publicar: cole o conteúdo em **Firestore → Regras** no console, ou rode `firebase deploy --only firestore:rules` (usa o `firebase.json` da raiz).

## Quem pode o quê

| Coleção | Almoxarife | Solicitante | Sem perfil definido |
|---|---|---|---|
| `usuarios/{uid}` | lê o próprio; cria o próprio **sem** `perfil` | idem | idem |
| `itens` | lê, cria, altera só `saldo`/`atualizadoEm` (nunca negativo) | lê | nada |
| `requisicoes` | lê todas; muda `pendente` → `atendida` | lê e cria só as próprias | nada |
| `movimentos` | lê e cria (imutável depois) | nada | nada |

Ninguém apaga nada. Qualquer coleção não listada é negada.

## Testes manuais (para mostrar na apresentação)

Use duas contas: uma `almoxarife`, uma `solicitante`.

1. **Perfil não é escolhido pelo usuário (NC4).** Crie uma conta nova pelo app: o documento `usuarios/{uid}` nasce sem `perfil` e o app mostra "perfil ainda não definido". Só depois de editar o campo no console o menu aparece.
2. **Solicitante não cadastra item.** No Firestore, uma escrita em `itens` com a conta de solicitante retorna `permission-denied`. No app, o botão de novo item nem aparece, mas a regra protege mesmo se alguém burlar a tela.
3. **Solicitante não vê requisição de outra pessoa.** Crie requisições com duas contas de solicitante; cada uma enxerga só as suas.
4. **Solicitante não atende.** Tentativa de mudar `status` de uma requisição com conta de solicitante é negada.
5. **Saldo nunca fica negativo.** Tente atender uma requisição maior que o saldo: o app recusa (transação) e a regra também recusaria uma escrita com saldo negativo.
6. **Histórico não se edita.** Nenhum perfil consegue alterar ou apagar um documento de `movimentos`.

## Limitações conhecidas

- As regras conferem o tipo e os limites dos campos, mas não verificam que o `saldo` gravado bate com o movimento correspondente. Essa consistência vem da transação do app.
- O perfil é lido de `usuarios/{uid}` a cada operação (1 leitura extra cobrada por avaliação de regra).
