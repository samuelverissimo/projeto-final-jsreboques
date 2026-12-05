# Registro do Uso de Inteligência Artificial — JS Reboques

Este documento registra como ferramentas de Inteligência Artificial (Android Studio Bot / Gemini / Claude) foram utilizadas no desenvolvimento do projeto **JS Reboques**.

---

## 1. Responsável
- **Desenvolvedor Principal:** Samuel
- **Membros da Equipe:** Samuel, Pedro Henrique, João Pedro, João Pietro

---

## 2. Prompts e Interações com a IA

### 2.1. Arquitetura e Configuração do Gradle
- **Prompt:**
  > "Configurar o Gradle (build.gradle.kts e libs.versions.toml) com Room, Retrofit, Navigation Compose e KSP para um aplicativo offline-first."
- **Resultado:**
  > Configuração do version catalog (`libs.versions.toml`), plugins do Android/Kotlin/KSP e suporte a AndroidX/Jetpack Compose.

### 2.2. Modelo de Dados e Banco de Dados Room
- **Prompt:**
  > "Gerar as entidades do Room para Reboque, Estoque, Cliente, Venda, Compra, AjusteEstoque e Usuario com relacionamentos de Chave Estrangeira (ForeignKey) e transações atômicas no OperacaoDao."
- **Resultado:**
  > Criação dos modelos e DAOs com suporte a `@Transaction` para garantir que vendas acimas do estoque disponivel lancem exceções e sofram rollback automático.

### 2.3. Interface do Usuário com Jetpack Compose
- **Prompt:**
  > "Desenvolver as telas do app em Jetpack Compose mantendo a identidade visual (#213D5E) com fluxo de navegacao entre Painel, Reboques, Estoque, Clientes, Nova Venda, Nova Compra e Historico."
- **Resultado:**
  > Implementação de componentes reutilizáveis, formatação monetária em Reais (centavos em Long) e fluxo responsivo de telas.

### 2.4. Resolução de Erros de Build e Sincronização
- **Prompt:**
  > "Corrigir erro de compilação no alias de plugins do Gradle e erro de carregamento de artefatos de build do APK."
- **Resultado:**
  > Declaração correta de aliases no `libs.versions.toml`, execução de limpa/recompilação (`clean assembleDebug`) e correção das propriedades do Gradle.

### 2.5. Entidade Cliente (Pedro Henrique)
- **Prompt:** 
  > "Estou trabalhando em um projeto Android em Kotlin com Room e preciso criar/organizar a entidade Cliente..."
- **Resultado:**
  > A classe ClienteEntity foi movida para um arquivo próprio e atualizada com o campo telefone.

### 2.6. Camada de Integração com API (Cliente)
- **Autor:** Pedro Henrique
- **Data:** 21/10/2026
- **Ferramenta:** Gemini no Android Studio
- **Prompt utilizado:**
  > "Atue como um Engenheiro Android Sênior e Prompt Engineer. Com base na estrutura do projeto JS Reboques, gere a camada de integração com API para a entidade Cliente.
  >
  > ### CONTEXTO TÉCNICO
  > - Pacote Base: br.edu.ifpe.jsreboques
  > - Entidade Local Existente: ClienteEntity (id: Long, nome: String, email: String, telefone: String, documento: String) no pacote .data.local.entity.
  > - Tecnologias: Retrofit 2.11.0, Gson, OkHttp, Coroutines (suspend functions).
  >
  > ### TAREFAS SOLICITADAS
  > 1. Criação de DTO e Mappers:
  >    - Crie `br.edu.ifpe.jsreboques.data.remote.dto.ClienteDto` para representação dos dados da API.
  >    - Implemente funções de extensão em um arquivo `ClienteMapper.kt` para converter `ClienteDto` <-> `ClienteEntity`.
  > 2. Interface Retrofit:
  >    - Crie `br.edu.ifpe.jsreboques.data.remote.api.ClienteApi` com as funções:
  >      - @GET("clientes") -> List<ClienteDto>
  >      - @GET("clientes/{id}") -> ClienteDto
  >      - @POST("clientes") -> ClienteDto (enviando @Body ClienteDto)
  >      - @PUT("clientes/{id}") -> ClienteDto (enviando @Path e @Body)
  >      - @DELETE("clientes/{id}") -> Response<Unit>
  >    - Use `suspend functions` em todas as chamadas.
  > 3. Configuração do Cliente:
  >    - Crie um singleton `br.edu.ifpe.jsreboques.data.remote.RetrofitClient`.
  >    - Configure o OkHttpClient com um `HttpLoggingInterceptor` (adicione a dependência 'com.squareup.okhttp3:logging-interceptor' caso necessário no build.gradle).
  >    - Base URL sugerida: "https://api.jsreboques.com.br/".
  > 4. Registro de Transparência (Documentação):
  >    - Atualize o arquivo AGENTS.md (ou USO_DE_IA.md) na raiz do projeto.
  >    - Adicione uma nova entrada na seção de "Android Studio Bot / Gemini" descrevendo que este prompt foi utilizado para gerar a camada de rede da entidade Cliente, visando padronização DTO/Entity e integração com Retrofit."
- **O que foi gerado/alterado:** Implementação completa da camada de rede para Clientes (DTO, Mapper, Interface API e RetrofitClient) com suporte a logging e Coroutines.

### 2.7. Correção e Refatoração da Entidade Compra (João Pietro)
- **Data:** 22/05/2024
- **Ferramenta:** Assistente de IA no Android Studio
- **Prompt:** 
  > "Remover a classe duplicada CompraEntity do arquivo Entities.kt e garantir que a entidade em CompraEntity.kt possua uma ForeignKey vinculada ao ReboqueEntity."
- **O que foi feito:** 
  - Limpeza do arquivo `Entities.kt` para remover referências ou classes duplicadas.
  - Validação e ajuste da `ForeignKey` em `CompraEntity.kt` para assegurar a integridade referencial com a tabela de reboques.

---

## 3. Implementação da Entidade Tarefa e Manutenção (João Pedro)
- **Data:** 22/05/2024
- **Ferramenta:** Assistente de IA no Android Studio

### Prompt 1: Resolução de Erro de Sincronização
> "I'm getting the following error while syncing my project. The error is: com.intellij.openapi.externalSystem.model.ExternalSystemException: Could not resolve all dependencies for configuration ':app:debugAndroidTestCompileClasspath'. Fix this issue"

**O que foi feito:**
- Identificação de erro de falta de espaço em disco e travamento de cache do Gradle.
- Sugestão de limpeza manual e interrupção de processos do Gradle Daemon.

### Prompt 2: Camada de Dados para Tarefas
> "Estou fazendo um app Android em Kotlin (matéria de Dispositivos Móveis) e sou responsável pela camada de dados com Room. Entidade: Tarefa. Campos: id (Int, autogerado), titulo (String), descricao (String), concluida (Boolean). Gere: 1. Dependências do Room (com KSP) para o build.gradle 2. A entidade (@Entity, data class) 3. O DAO (@Dao) com: inserir, atualizar, deletar, buscar por id, listar todos (Flow) e deletar todos, usando suspend 4. A classe AppDatabase (singleton)"

**O que foi feito:**
1. **TarefaEntity.kt:** Criada com campos auto-gerados e estrutura Room.
2. **TarefaDao.kt:** Implementado CRUD completo com Flow e Suspend functions.
3. **AppDatabase.kt:** Atualizado para a versão 3, inclusão da nova entidade e implementação do padrão **Singleton** seguro (`@Volatile` e `synchronized`).
4. **TarefaRepository:** Criado em `Repositorios.kt` integrando com a lógica de tratamento de erros (`executarSeguro`) do projeto.
5. **AppContainer.kt:** Registrado o novo repositório para injeção de dependência.

### Prompt 3: Registro de prompts
> "salve todos os prompts na pasta USO DE IA"

---

## 5. Atividade 07 — Os Quatro Estados da Tela (Histórico) (João Pedro)
- **Prompt:**
  > "Preciso implementar a Atividade 07 ('Os Quatro Estados da Tela') na tela e ViewModel de Histórico. O projeto já possui a sealed interface UiState (Carregando, Vazio, Erro, Sucesso) e o componente MensagemCentral. O ViewModel deve gerenciar o estado, calcular métricas mensais, tratar IOException para erros de conexão e garantir que a View trate todos os estados de forma exaustiva sem cláusula else."
- **Resultado:**
  > Refatoração completa da `HistoricoScreen.kt` e `HistoricoViewModel` seguindo o padrão de estados de UI, garantindo robustez no tratamento de erros e uma interface reativa que informa o status do carregamento ao usuário.

---

## 6. Diretrizes de Uso da IA
1. Todo o código gerado foi revisado, testado e validado via compilação e testes unitários no Android Studio.
2. Cada membro da equipe é responsável por registrar seus próprios prompts e contribuições específicas.

---

## 7. Integração Firebase
- **Autor:** Pedro Henrique
- **Prompt:**
  > "Preciso finalizar a integração deste projeto Android com o Firebase. O arquivo google-services.json já está na pasta app/.
  >
  > REGRAS GERAIS:
  > - NÃO altere a estrutura que já existe no projeto (arquivos, pastas, módulos, configurações, dependências e plugins atuais).
  > - Siga apenas as ordens abaixo e altere somente o que for estritamente necessário para cumpri-las.
  > - Respeite a sintaxe que o projeto já usa (Groovy ou Kotlin DSL) e o padrão já adotado (bloco plugins ou buildscript).
  > - Não faça o sync automaticamente; quero revisar antes.
  >
  > TAREFAS:
  > 1. No build.gradle (ou .kts) da raiz do projeto, declare o plugin com.google.gms.google-services na versão 4.6.0 com "apply false".
  >
  > 2. No app/build.gradle (ou .kts), aplique o plugin com.google.gms.google-services no bloco plugins e adicione nas dependencies:
  >    - implementation platform("com.google.firebase:firebase-bom:35.2.0")
  >    - implementation "com.google.firebase:firebase-analytics" (sem versão, pois a BoM controla)
  >
  > 3. Verifique se o minSdk do módulo app é 24 ou maior, pois a BoM 35 exige isso. Se for menor, me avise ANTES de alterar qualquer coisa.
  >
  > 4. Confira se o package_name do google-services.json é igual ao applicationId do app/build.gradle e me avise se forem diferentes, sem corrigir por conta própria.
  >
  > 5. Confira se google() e mavenCentral() estão nos repositórios. Só adicione se estiverem faltando.
  >
  > REGISTRO OBRIGATÓRIO:
  > Registre este prompt, exatamente como foi enviado, no arquivo USO_DE_IA que já existe no projeto, com a autoria "Pedro Henrique". Apenas adicione o registro ao final do arquivo, sem apagar nem alterar o conteúdo existente.
  >
  > AO FINAL:
  > Liste exatamente quais arquivos você alterou e o que mudou em cada um."

