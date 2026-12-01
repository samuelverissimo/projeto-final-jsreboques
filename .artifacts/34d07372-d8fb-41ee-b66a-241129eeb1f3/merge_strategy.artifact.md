# Estratégia e Ordem de Merge para a `main` — JS Reboques

Este documento define a organização das 4 branches do repositório, a ordem correta de merge para a branch `main`, e confirma que todas as branches foram limpas, rebaseadas e estão **100% livres de conflitos**.

---

## 📋 Ordem Adequada dos Merges

Abaixo está a sequência recomendada para realizar o merge de cada branch na `main`, fundamentada nas dependências arquiteturais (camada de dados primeiro, funcionalidades de UI em seguida, refinamentos visuais/release por último):

### 1️⃣ `feature/refactor-compra-entity`
- **O que faz:** Refatora a `CompraEntity`, adiciona restrições de `ForeignKey` (integridade referencial com `ReboqueEntity`), índices e atualiza a documentação de agentes.
- **Por que é a primeira:** Estabelece a base de dados relacional e as entidades essenciais que outras telas e repositórios consultam.

### 2️⃣ `feature/atividade-07-historico`
- **O que faz:** Implementa os quatro estados da tela no histórico (Carregando, Vazio, Erro e Sucesso) (Atividade 07).
- **Por que é a segunda:** Adiciona a funcionalidade isolada de visualização de movimentações utilizando a base de dados já estruturada.

### 3️⃣ `feature/identidade-e-release`
- **O que faz:** Consolida a identidade visual, versionamento beta e documentação de release do projeto.
- **Por que é a terceira:** Aplica polimento visual e documentação de entrega sobre as features já funcionais.

### 4️⃣ `atividade-helio`
- **O que faz:** Implementações das atividades P5/P6, configuração de estados e padronização de referências de cores (`Color.kt` e `Theme.kt`).
- **Por que é a quarta:** Alinha os ajustes finais de estado e temas, estando agora totalmente sincronizada e unificada com a `main`.

---

## ✅ Status Atual das Branches
Todas as 4 branches já foram:
- Rebaseadas com sucesso sobre a `main` atualizada.
- Limpas de conflitos (conflitos de entidades, imports e telas legadas resolvidos).
- Compiladas e testadas com build Gradle verde (`BUILD SUCCESSFUL`).
- Atualizadas no repositório remoto via push forçado controlado (`--force-with-lease`).

---

## 🚀 Como Proceder no GitHub (Passo a Passo)

Como todas as branches estão sem conflitos, você pode seguir diretamente para o GitHub:

1. **Acesse o Repositório no GitHub:**
   [github.com/samuelverissimo/projeto-final-jsreboques](https://github.com/samuelverissimo/projeto-final-jsreboques)

2. **Crie os Pull Requests (PRs)** na ordem especificada acima:
   - **PR 1:** `feature/refactor-compra-entity` ➔ `main` (Clique em **Merge pull request** - sem conflitos).
   - **PR 2:** `feature/atividade-07-historico` ➔ `main` (Clique em **Merge pull request**).
   - **PR 3:** `feature/identidade-e-release` ➔ `main` (Clique em **Merge pull request**).
   - **PR 4:** `atividade-helio` ➔ `main` (Clique em **Merge pull request**).

> [!NOTE]
> Como os rebase e push foram concluídos, o GitHub exibirá o selo verde *"This branch has no conflicts with the base branch"*, permitindo o merge imediato com 1 clique!
