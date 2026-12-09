# Crane System - Sistema de Gestão e Elaboração de Planos de Rigging

Sistema desktop profissional desenvolvido em JavaFX e PostgreSQL para engenharia e planejamento de operações de içamento de carga pesada com guindastes (Planos de Rigging).

---

## Sumário
- [Visão Geral](#-visão-geral)
- [Capturas de Tela](#-capturas-de-tela)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Entrega e Implantação (Instalador e Versão Portátil)](#-entrega-e-implantação-instalador-e-versão-portátil)
- [Pré-requisitos para Desenvolvimento](#-pré-requisitos-para-desenvolvimento)
- [Configuração do Banco de Dados](#-configuração-do-banco-de-dados)
- [Instruções para Carga de Teste e Scripts SQL](#-instruções-para-carga-de-teste-e-scripts-sql)
- [Como Executar o Projeto](#-como-executar-o-projeto)
- [Scripts de Automação de Build](#-scripts-de-automação-de-build)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Armazenamento de Arquivos e Imagens](#-armazenamento-de-arquivos-e-imagens)
- [Autoria e Licença](#-autoria-e-licença)

---

## Visão Geral

O **Crane System** auxilia engenheiros e riggers no dimensionamento, cálculo e documentação técnica de içamento de cargas, garantindo estrita conformidade com normas regulamentadoras e de segurança (limiares de segurança, pressão sobre o solo, esforço de sapatas, raios e ângulos operacionais). O sistema calcula parâmetros em tempo real e exporta o documento técnico oficial em PDF diagramado com alta fidelidade visual.

---

## Capturas de Tela

| Painel Inicial | Momento de Carga |
| :---: | :---: |
| ![Painel Inicial](docs/images/01-home.png) | ![Momento de Carga](docs/images/02-momento.png) |

| Anotador de Tabela de Carga | Relatório Técnico em PDF |
| :---: | :---: |
| ![Anotador de Tabela de Carga](docs/images/03-paint.png) | ![Relatório Técnico em PDF](docs/images/04-pdf.png) |

---

## Funcionalidades Principais

- **Elaboração Passo a Passo de Planos de Rigging (Esteira de 9 Etapas)**:
  1. **Identificação**: Dados cadastrais, solicitante, executora, engenheiro e rigger responsável.
  2. **Guindaste**: Seleção de modelo e visualização dinâmica de ficha técnica e raio operacional.
  3. **Equipamentos**: Composição dos acessórios de amarração (moitões, cabos, manilhas, balancins, cintas).
  4. **Parâmetros Operacionais**: Configuração de lança, jib, vento máximo, sapatas, giros de quadrante e pernas de cabo.
  5. **Momento de Carga**: Seleção da tabela de carga do guindaste, cruzamento com raio e cálculo do limiar de segurança.
  6. **Estudo Empírico do Solo**: Cálculo automático de pressão máxima por sapata e verificação contra capacidade de suporte do solo e dimensionamento de *mats* (pranchadas).
  7. **Amarração**: Detalhamento dos pontos de pega, eslingas, catetos e geometria de içamento.
  8. **Vistas do Plano**: Inserção de croquis e fotos das vistas aérea, frontal, lateral e perspectiva 3D.
  9. **Finalização**: Emissão, validação de regras de conclusão e exportação do relatório técnico em PDF.
- **Painel Inicial com Rascunho Automático**: Acesso rápido aos últimos planos e recuperação instantânea de planos em elaboração através do `RascunhoPlanoService`.
- **Gestão e Consulta Completa de Planos**: Busca avançada com filtros por guindaste, período, solicitante, executora, status e opção de duplicação rápida de estudos.
- **Módulos de Cadastro e Gerenciamento**:
  - Guindastes e Tabelas de Carga
  - Acessórios de Içamento (Equipamentos)
  - Empresas (Executoras e Solicitantes)
  - Responsáveis Técnicos (Riggers e Engenheiros)
  - Tipos de Solo e Parâmetros de Emissão
- **Módulo de Backup e Recuperação**: Exportação e importação atômica do banco e imagens em pacote `.crane` com proteção Zip-Slip.
- **Anotador Gráfico de Tabelas de Carga**: Mini-editor integrado para zoom, caneta, marca-texto e caixa de destaque direto na interface.
- **Modo Escuro / Modo Claro (Dark/Light Theme)**: Alternância completa de tema com persistência.

---

## Tecnologias Utilizadas

- **Linguagem**: Java 21 (LTS)
- **Interface Gráfica**: JavaFX 21 (com FXML e CSS customizado)
- **Banco de Dados**: PostgreSQL 17 (Driver JDBC `postgresql-42.7.5`)
- **Gerenciador de Dependências**: Apache Maven
- **Geração de PDF**: OpenHTMLtoPDF (PDFBox)
- **Componentes Auxiliares**: ControlsFX, Google Gson
- **Executáveis Nativos e Instalador**: Microsoft .NET C# (compilador `csc.exe`) e JRE customizada via `jlink`

---

## Entrega e Implantação (Instalador e Versão Portátil)

Como parte dos requisitos da **Etapa de Implantação**, a aplicação foi empacotada de forma 100% autônoma, dispensando que o usuário final precise instalar ou configurar o Java e o PostgreSQL manualmente:

1. **Instalador Autônomo Gráfico (`dist/Instalador_CraneSystem.exe`)**:
   - Assistente visual interativo com ícone oficial e manifesto de controle de privilégios.
   - Sugestão padrão no diretório `Program Files\CraneSystem` (com liberdade de escolha para o usuário).
   - Caixas de seleção para criação de atalho na Área de Trabalho e carga automática dos dados de teste (ambas ativadas por padrão).
   - Descompactação do ambiente integrado, atalhos do sistema e configuração do PostgreSQL portátil.

2. **Distribuição Portátil (`dist/CraneSystem/CraneSystem.exe`)**:
   - Execução direta com *zero setup* a partir de qualquer diretório.
   - Servidor PostgreSQL 17 portátil integrado executando na porta local `5433`.
   - Runtime Java 21 LTS customizado via `jlink` embutido em `runtime/`.
   - Manual do Usuário interativo e 100% offline em HTML embutido em `manual_usuario.html`.

---

## Pré-requisitos para Desenvolvimento

Caso deseje executar o projeto diretamente a partir do código-fonte:
1. Java Development Kit (JDK) 21 ou superior configurado no `PATH` / `JAVA_HOME`.
2. PostgreSQL 14 ou superior (porta `5432` ou porta embutida `5433`).
3. Apache Maven 3.6+ ou PowerShell no Windows.

---

## Configuração do Banco de Dados

As credenciais são resolvidas automaticamente por `com.cranesystem.crane.config.ConfiguracaoBanco`, na seguinte ordem de prioridade:

1. Variáveis de ambiente: `CRANE_DB_HOST`, `CRANE_DB_PORT`, `CRANE_DB_NAME`, `CRANE_DB_USER`, `CRANE_DB_PASSWORD`;
2. Servidor portátil embutido (porta `5433`, configurado pelo `GerenciadorPostgresEmbutido`);
3. Arquivo `Documents/craneSystem/configs/banco.properties`;
4. Valores padrão de desenvolvimento (`localhost:5432`, banco `banco_plano_rigging`, usuário `postgres`, senha `1234`).

---

## Instruções para Carga de Teste e Scripts SQL

Todos os scripts SQL necessários para montar a base encontram-se na pasta `scripts/`:
- `scripts/estruturaTabelas.sql` — Criação do banco, tipos ENUM, tabelas e integridade relacional.
- `scripts/funcoesETriggers.sql` — Funções de cálculo de limiar e gatilhos de validação.
- `scripts/cargaDeTeste.sql` — Carga com 23 modelos reais de guindastes (incluindo o XCMG QY 70 K-1 de 100t), fabricantes, equipamentos, empresas e tipos de solo em UTF-8.

### Ordem de Execução dos Scripts:
1. `estruturaTabelas.sql`
2. `funcoesETriggers.sql`
3. `cargaDeTeste.sql`

---

## Como Executar o Projeto

### Pela IDE (VS Code / IntelliJ / Eclipse):
1. Importe o diretório `crane_system` como um projeto Maven.
2. Localize e execute o método `main` da classe:
   ```
   com.cranesystem.crane.Launcher
   ```

### Pelo Terminal com Scripts de Automação:
```powershell
# Compilar todo o projeto
powershell -ExecutionPolicy Bypass -File compile.ps1

# Executar a suíte de 47 testes unitários e de integração
powershell -ExecutionPolicy Bypass -File run_tests.ps1

# Gerar o executável portátil e o instalador final na pasta dist/
powershell -ExecutionPolicy Bypass -File gerar_instalador.ps1
```

---

## Scripts de Automação de Build

- **`compile.ps1`**: Compilação automatizada com JDK 21 garantindo encoding UTF-8 em todas as classes.
- **`run_tests.ps1`**: Execução automatizada da suíte JUnit (cálculos de rigging, triggers, persistência, rascunhos e utilitários).
- **`gerar_instalador.ps1`**: Pipeline de implantação que cria a JRE 21 customizada com `jlink`, empacota o PostgreSQL 17 portátil, compila os executáveis nativos C# e gera o `dist/Instalador_CraneSystem.exe`.

---

## Estrutura do Projeto

```text
crane_system/
├── dist/                                # Artefatos Finais da Etapa de Implantação
│   ├── Instalador_CraneSystem.exe       # Instalador autônomo com Setup gráfico
│   └── CraneSystem/                     # Pacote portátil para execução imediata
│       ├── CraneSystem.exe              # Executável nativo da aplicação
│       ├── app/                         # JAR principal e bibliotecas de runtime
│       ├── runtime/                     # JRE 21 LTS embutida (jlink)
│       ├── pgsql/                       # PostgreSQL 17 portátil
│       ├── scripts/                     # Scripts SQL e acervo de imagens
│       └── manual_usuario.html          # Manual do usuário interativo e offline
├── config/
│   └── textos-padrao.json               # Textos e notas técnicas padrão para emissão dos planos
├── scripts/
│   ├── estruturaTabelas.sql             # DDL: Tabelas, ENUMs e integridade relacional
│   ├── funcoesETriggers.sql             # DDL: Funções PL/pgSQL e triggers de cálculo
│   ├── cargaDeTeste.sql                 # DML: Catálogo de guindastes reais e carga de teste (UTF-8)
│   └── imagens/                         # Acervo base de imagens da carga de teste
│       ├── empresas/                    # Logos das empresas executoras (empresa_1 a 27)
│       └── guindastes/                  # Fotos dos guindastes reais (guindaste_1 a 24)
├── src/
│   ├── main/
│   │   ├── java/com/cranesystem/crane/
│   │   │   ├── Launcher.java            # Ponto de entrada da aplicação
│   │   │   ├── Main.java                # Inicialização e ciclo de vida JavaFX
│   │   │   ├── config/                  # Conexões JDBC e inicializador do banco
│   │   │   ├── controller/              # Controladores JavaFX (telas, cards, diálogos)
│   │   │   ├── dao/                     # Camada de Acesso a Dados (DAO / JDBC)
│   │   │   ├── dto/                     # Data Transfer Objects para views e cards
│   │   │   ├── entity/                  # Entidades do domínio
│   │   │   ├── services/                # Serviços (Gerador de PDF, motor de cálculo, rascunhos)
│   │   │   ├── state/                   # Gerenciador de estado e contexto da sessão
│   │   │   └── utils/                   # Utilitários de UI, arquivos, tema e validações
│   │   └── resources/
│   │       ├── ajuda/                   # manual_usuario.html
│   │       ├── fonts/                   # Fontes do sistema (Montserrat, Arial Nova)
│   │       ├── images/                  # Ícones e ilustrações da interface
│   │       ├── templates/pdf/           # Template HTML/CSS base para renderização do PDF
│   │       └── view/                    # Arquivos de layout FXML e folhas CSS
│   └── test/
│       └── java/com/cranesystem/crane/        # Suíte de testes unitários e de integração
│           ├── controller/              # Testes de controladores e limites
│           ├── installer/               # ConstrutorInstalador.java (gerador do instalador C#)
│           ├── services/                # Testes do Motor de Rigging e Rascunhos
│           └── utils/                   # Testes de formatação e conversão numérica
├── compile.ps1                          # Automação de compilação
├── run_tests.ps1                        # Automação de testes unitários
├── gerar_instalador.ps1                 # Automação de geração de instalador e pacote portátil
├── pom.xml                              # Configuração Maven e dependências do projeto
└── README.md                            # Documentação técnica oficial do projeto
```

---

## Armazenamento de Arquivos e Imagens

O sistema gerencia automaticamente as imagens importadas (logos das empresas executoras, fotos dos guindastes, tabelas de carga e imagens das vistas técnicas).

Elas são armazenadas dinamicamente no diretório de documentos do usuário local:
```
%USERPROFILE%\Documents\craneSystem\imagens\
├── empresas/
├── guindastes/
├── planos/
└── tabelas_de_carga/
```

- **Cópia Automática**: Ao iniciar a aplicação pela primeira vez, o sistema detecta o acervo de imagens e copia automaticamente todos os arquivos para `%USERPROFILE%\Documents\craneSystem\imagens\`.

---

## Autoria e Licença

Desenvolvido para gestão e engenharia de içamento de cargas pesadas com guindastes telescópicos e treliçados. Projeto acadêmico e profissional.

Este projeto é licenciado sob a **MIT License** — veja o arquivo [LICENSE](LICENSE). Os componentes de terceiros (fontes e bibliotecas) e suas respectivas licenças estão listados em [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

> **Nota sobre imagens:** este é um projeto acadêmico sem fins lucrativos. Alguns ícones e imagens pertencem a terceiros e não são cobertos pela licença MIT. Caso seja titular de algum direito e queira a remoção ou o crédito, abra uma *issue*.
