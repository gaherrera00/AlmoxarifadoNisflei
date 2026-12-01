#!/usr/bin/env bash
# Cria as issues do backlog. Requer o GitHub CLI autenticado (gh auth login).
# Rode UMA vez, dentro da pasta do repositório clonado.
# As issues saem numeradas na ordem: #1 = PR 0, #2 = PR 1, ... #11 = PR 10.
set -e

nova() { gh issue create --title "$1" --body "$2"; }
ref="Critérios de aceite na seção \"Histórias de usuário\" do README."

nova "Setup: projeto Android, CI e README base" "Estrutura inicial, workflow de CI, .gitignore e template de PR."
nova "NC1/NC4: cadastro, login, sessão e perfil" "Cadastro e login com Firebase Auth, sessão persistente, menu Sair e leitura do perfil em usuarios/{uid}."
nova "C1: cadastro de itens" "$ref"
nova "C2: leitura de código de barras" "$ref"
nova "C3: entrada de estoque" "$ref"
nova "C4: requisição do solicitante e pendentes" "$ref"
nova "C5: atendimento com transação" "$ref"
nova "C6: abaixo do mínimo e histórico de movimentos" "$ref"
nova "NC3: regras de segurança do Firestore" "Regras por perfil para todas as coleções."
nova "NC5/NC6/NC7: estados vazios, validação e rotação" "Polimento dos requisitos do núcleo comum."
nova "Docs: checklist CORE, slides e prints" "Checklist em Word, slides em PDF, pasta docs/ e prints no README."
