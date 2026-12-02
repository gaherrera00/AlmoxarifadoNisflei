# Almoxarifado TechInova

App Android (Java) para controle de almoxarifado no chão de fábrica.
Projeto 05 da atividade **TechInova: apps para o chão de fábrica** (Desenvolvimento de Aplicativos Móveis, UniSenai).

## Integrantes

| Nome | GitHub |
|---|---|
| Gabriel | @gaherreira00 |
| Gustavo | @GustavoNascimento10 |
| Bia | @AnnaBeatrizCSA |
| Isa | @isatambra |

## O problema

A linha precisa de parafusos, o operador vai até o almoxarifado, o almoxarife entrega e "depois anota". O saldo do sistema nunca bate com a prateleira e a compra só acontece quando o item já acabou.

## Perfis

| Perfil | O que faz |
|---|---|
| **Almoxarife** | Cadastra itens, registra entradas, atende requisições, vê itens abaixo do mínimo e o histórico de movimentações |
| **Solicitante** | Consulta itens, lê códigos de barras e requisita material para a linha |

## Stack

Java 17 · Android (minSdk 24) · Firebase Authentication · Cloud Firestore · ZXing (leitura de código de barras) · GitHub Actions

## Prints das telas

> Adicionar em `docs/prints/` e referenciar aqui quando o app estiver rodando.

## Como configurar o Firebase

O arquivo `google-services.json` **não** fica no repositório.

1. No [console do Firebase](https://console.firebase.google.com), crie um projeto.
2. Adicione um app Android com o pacote `com.techinova.almoxarifado`.
3. Baixe o `google-services.json` e coloque em `app/google-services.json`.
4. Em **Authentication → Sign-in method**, ative **E-mail/senha**.
5. Em **Firestore Database**, crie o banco em modo de produção.
6. Em **Firestore → Regras**, cole o conteúdo de `firestore.rules` e publique.
7. Rode o app e crie as contas de teste pela tela de cadastro.
8. **Defina o perfil de cada conta no console** (o app nunca deixa o usuário escolher): abra **Firestore → usuarios → documento com o UID da conta** e adicione o campo `perfil` (string) com o valor `almoxarife` ou `solicitante`.

> O app não precisa de índices compostos no Firestore: ordenações e filtros combinados são feitos no aparelho.

## Contas de teste

| Perfil | E-mail | Senha |
|---|---|---|
| Almoxarife | _preencher_ | _preencher_ |
| Solicitante | _preencher_ | _preencher_ |

## CI/CD

O workflow `.github/workflows/android.yml` roda em todo pull request: lint, testes unitários e build do APK de debug (baixável em **Actions → Artifacts**).

- Secret necessário: `GOOGLE_SERVICES_JSON` com o conteúdo do arquivo em base64 (`base64 -w0 app/google-services.json`).
- Ao criar uma tag `v*` (ex.: `v1.0`), o APK de debug é anexado automaticamente à aba **Releases**.

## Fluxo de trabalho

- Nada de commit direto na `main` (proteção de branch exigindo PR e 1 aprovação).
- Cada história é uma issue, vira uma branch (`feature/c1-cadastro-itens`) e entra por pull request.
- O PR cita a issue (`Closes #N`) e só é aprovado depois que **outro integrante** baixa a branch, roda o app e confere os critérios de aceite.

## Histórias de usuário (ES1)

### C1. Cadastro de itens
**Como** almoxarife, **quero** cadastrar itens com código de barras, descrição, unidade, localização na prateleira, saldo e estoque mínimo **para** manter o catálogo do almoxarifado no app.

- **Dado** o formulário com todos os campos válidos, **quando** eu toco em Salvar, **então** o item aparece na lista de itens e fica salvo no Firestore.
- **Dado** um campo obrigatório vazio ou um número inválido, **quando** eu toco em Salvar, **então** o app mostra a mensagem em português no campo e nada é salvo.
- **Dado** um código de barras já cadastrado, **quando** eu toco em Salvar, **então** o app avisa que o item já existe e não altera o existente.

### C2. Leitura de código de barras
**Como** almoxarife ou solicitante, **quero** ler o código de barras com a câmera **para** abrir a ficha do item rapidamente.

- **Dado** um item cadastrado, **quando** eu leio o seu código de barras, **então** a ficha com descrição, unidade, localização, saldo e mínimo é aberta.
- **Dado** um código não cadastrado, **quando** eu o leio como almoxarife, **então** o app oferece cadastrar o item com o código já preenchido.
- **Dado** um código não cadastrado, **quando** eu o leio como solicitante, **então** o app informa que o item não existe e nada é aberto.

### C3. Entrada de estoque
**Como** almoxarife, **quero** registrar entradas **para** que o saldo reflita o que chegou à prateleira.

- **Dado** a ficha de um item, **quando** eu informo uma quantidade positiva e toco em Registrar entrada, **então** o saldo aumenta nessa quantidade e a entrada fica registrada no histórico.
- **Dado** uma quantidade vazia, zero ou inválida, **quando** eu toco em Registrar entrada, **então** o app mostra a mensagem de erro e o saldo não muda.

### C4a. Requisição de material
**Como** solicitante, **quero** requisitar um item informando a quantidade **para** que o almoxarife saiba o que levar à linha.

- **Dado** a ficha de um item, **quando** eu informo uma quantidade válida e toco em Requisitar, **então** a requisição fica pendente e aparece em Minhas requisições.
- **Dado** uma quantidade vazia ou zero, **quando** eu toco em Requisitar, **então** o app mostra o erro e nenhuma requisição é criada.

### C4b. Requisições pendentes
**Como** almoxarife, **quero** ver as requisições pendentes **para** decidir o que atender.

- **Dado** que um solicitante criou uma requisição em outro aparelho, **quando** estou na tela de requisições pendentes, **então** ela aparece sozinha, sem recarregar.
- **Dado** que não há requisições pendentes, **quando** abro a tela, **então** vejo a mensagem de estado vazio.

### C5. Atendimento com baixa de saldo
**Como** almoxarife, **quero** atender uma requisição **para** entregar o material e baixar o saldo sem erro.

- **Dado** uma requisição pendente com quantidade menor ou igual ao saldo, **quando** eu toco em Atender, **então** o saldo diminui, a requisição vira Atendida e a saída entra no histórico.
- **Dado** uma requisição com quantidade maior que o saldo, **quando** eu toco em Atender, **então** o app recusa informando o saldo disponível e nada muda.
- **Dado** uma requisição já atendida em outro aparelho, **quando** eu toco em Atender, **então** o app avisa e o saldo não é baixado duas vezes.

### C6. Itens abaixo do mínimo e histórico
**Como** almoxarife, **quero** ver os itens abaixo do estoque mínimo e o histórico de movimentações **para** planejar a compra.

- **Dado** um item com saldo menor que o mínimo, **quando** abro Abaixo do mínimo, **então** ele aparece na lista.
- **Dado** um item com movimentações, **quando** abro o histórico, **então** vejo entradas e saídas com quantidade, saldo após, usuário e data, das mais recentes para as mais antigas.
