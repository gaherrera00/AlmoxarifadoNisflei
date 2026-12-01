# Almoxarifado TechInova

App Android (Java) para controle de almoxarifado no chão de fábrica.
Projeto 05 da atividade **TechInova: apps para o chão de fábrica** (Desenvolvimento de Aplicativos Móveis, UniSenai).

## Integrantes

| Nome | GitHub |
|---|---|
| _Nome 1_ | @usuario1 |
| _Nome 2_ | @usuario2 |
| _Nome 3_ | @usuario3 |
| _Nome 4_ | @usuario4 |

## O problema

A linha precisa de parafusos, o operador vai até o almoxarifado, o almoxarife entrega e "depois anota". O saldo do sistema nunca bate com a prateleira e a compra só acontece quando o item já acabou.

## Perfis

- **Almoxarife**: controla o estoque (cadastra itens, registra entradas, atende requisições).
- **Solicitante**: pede material para a linha.

## Stack

Java 17 · Android (minSdk 24) · Firebase Authentication · Cloud Firestore · ZXing (código de barras) · GitHub Actions

## Como rodar

1. Clone o repositório e abra no Android Studio.
2. Siga a configuração do Firebase (será detalhada na seção própria deste README).
3. Rode no emulador ou aparelho.

## Fluxo de trabalho

- Nada de commit direto na `main`.
- Cada história é uma issue, vira uma branch (`feature/c1-cadastro-itens`) e entra por pull request revisado por outro integrante.
- O PR cita a issue (`Closes #N`) e só é aprovado depois de o revisor rodar o app e conferir os critérios de aceite.
- O CI roda lint, testes e gera o APK de debug em todo PR. Ao criar uma tag `v*`, o APK vai para a aba Releases.
