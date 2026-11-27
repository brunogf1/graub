# EvidenceFlow — Gestão de Evidências de Chamados

## Resumo

O EvidenceFlow ajuda equipes de suporte a organizar as evidências produzidas durante o atendimento de chamados. Ele reúne etapa, tipo, descrição e anexos em um histórico por chamado e indica o que falta antes da conclusão.

## Tecnologias utilizadas

- **Java 17** — linguagem do projeto.
- **Java Swing** — telas desktop.
- **H2 2.3.232** — banco de dados local em arquivo.
- **JDBC** — comunicação com o H2.
- **Maven** — dependências e configuração do projeto.
- **Apache NetBeans** — IDE usada para editar e executar as telas, que também têm arquivos `.form` do editor visual.

## Organização do projeto

A interface, os dados do domínio e o acesso ao banco ficam em partes separadas. A organização é simples e adequada ao tamanho do trabalho: as telas chamam os serviços da aplicação, que aplicam as regras e consultam o banco.

```text
graub/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .mvn/wrapper/
├── lib/unknown/binary/AbsoluteLayout/SNAPSHOT/
├── src/main/java/
│   ├── app/
│   │   ├── dao/
│   │   │   ├── ChamadoDAO.java
│   │   │   ├── EvidenciaDAO.java
│   │   │   └── UsuarioDAO.java
│   │   ├── AppService.java
│   │   ├── Chamado.java
│   │   ├── Database.java
│   │   ├── Evidencia.java
│   │   ├── Sessao.java
│   │   └── Usuario.java
│   ├── com/uniftec/graub/
│   │   └── Main.java
│   └── view/
│       ├── TelaCadastro.java / TelaCadastro.form
│       ├── TelaDetalhes.java / TelaDetalhes.form
│       ├── TelaEvidencia.java / TelaEvidencia.form
│       ├── TelaLista.java / TelaLista.form
│       ├── TelaLogin.java / TelaLogin.form
│       └── TelaPainel.java / TelaPainel.form
├── data/       # criado ao executar; banco e anexos locais
└── target/     # arquivos gerados pelo Maven
```

### Responsabilidade dos arquivos

#### `view` — telas Swing

- **`TelaLogin.java`**: recebe usuário e senha e solicita a autenticação.
- **`TelaLista.java`**: lista chamados, pesquisa pelo número e abre cadastro, edição, exclusão ou detalhes. Edição e exclusão ficam no menu de contexto da tabela.
- **`TelaCadastro.java`**: coleta número, título e responsável. A descrição é solicitada em uma janela complementar para preservar o layout atual.
- **`TelaDetalhes.java`**: apresenta histórico, checklist, pendências e completude; também permite adicionar evidências e concluir o chamado.
- **`TelaEvidencia.java`**: coleta etapa, tipo, descrição e, quando aplicável, arquivo.
- **`TelaPainel.java`**: mostra indicadores, pendências, completude e filtros por responsável.
- **Arquivos `.form`**: guardam a definição visual usada pelo editor de formulários do NetBeans. Ao alterar o layout pelo editor, mantenha `.java` e `.form` em sincronia.

#### `app` — domínio, aplicação e banco

- **`Chamado.java`**, **`Evidencia.java`** e **`Usuario.java`**: representam os dados principais do sistema.
- **`AppService.java`**: coordena os DAOs e aplica as regras de autenticação, cadastro, completude, status e conclusão. Ele não monta comandos SQL.
- **`Sessao.java`**: mantém o usuário autenticado enquanto o programa está aberto.
- **`Database.java`**: cria as tabelas, prepara a pasta local do banco e fornece conexões H2.
- **`app/dao/ChamadoDAO.java`**: busca, insere, atualiza e exclui chamados no banco.
- **`app/dao/EvidenciaDAO.java`**: registra evidências, copia anexos e consulta o histórico.
- **`app/dao/UsuarioDAO.java`**: cria e autentica usuários usando a tabela `usuario`.

As telas chamam `AppService`; o serviço valida as regras e delega as operações de banco aos DAOs. O DAO não decide se um chamado pode ser concluído: essa regra continua no serviço.

#### `com.uniftec.graub`

- **`Main.java`**: inicializa o banco e abre a tela de login.

#### Arquivos da raiz

- **`pom.xml`**: define Java 17 e as dependências H2 e AbsoluteLayout.
- **`mvnw` e `mvnw.cmd`**: scripts do Maven Wrapper para Linux/macOS e Windows.
- **`lib/`**: contém o JAR do AbsoluteLayout usado pelo projeto.
- **`data/`**: criada na primeira execução. Guarda o banco `evidenceflow.mv.db` e os anexos em `data/anexos/`.
- **`target/`**: arquivos compilados e pacote gerados pelo Maven; pode ser recriada.

## Dados e regras do sistema

O banco local possui três tabelas:

| Tabela | O que guarda |
|---|---|
| `usuario` | Nome, e-mail/login e senha protegida por hash. |
| `chamado` | Número, título, descrição, responsável, status, data de abertura e usuário que cadastrou. |
| `evidencia` | Chamado, etapa, tipo, descrição, caminho do anexo, data e usuário que registrou. |

Um usuário pode cadastrar vários chamados; cada chamado pode ter várias evidências. Excluir um chamado também remove suas evidências do banco.

### Etapas e evidências obrigatórias

As etapas são **Identificação**, **Análise**, **Correção**, **Teste** e **Validação do usuário**. As regras obrigatórias configuradas são:

| Etapa | Evidência obrigatória |
|---|---|
| Identificação | Descrição |
| Análise | Nenhuma regra obrigatória |
| Correção | Nenhuma regra obrigatória |
| Teste | Resultado de teste |
| Validação do usuário | Aprovação |

A completude considera as três regras obrigatórias: uma atendida representa 33%, duas representam 66% e as três representam 100%. O chamado só pode ser concluído com 100%.

O status acompanha o avanço registrado: **Aberto → Em análise → Em correção → Em teste → Em validação → Concluído**. O histórico é ordenado por data. O tipo **Print** exige um anexo; o seletor aceita imagens PNG/JPG/JPEG e PDF de até 5 MB. Os anexos são copiados para `data/anexos/` e podem ser abertos com duplo clique na linha do histórico.

## Como abrir e executar no NetBeans

1. Instale um JDK compatível com **Java 17** e o Apache NetBeans.
2. No NetBeans, use **File > Open Project** e selecione a pasta `graub` (a pasta que contém `pom.xml`).
3. Aguarde o Maven carregar as dependências. O H2 está configurado no `pom.xml`; não é preciso instalar nem iniciar um servidor de banco.
4. Se necessário, abra as propriedades do projeto e selecione o JDK 17.
5. Execute **Run Project**. O ponto de entrada configurado é `com.uniftec.graub.Main`.
6. Na primeira execução, o programa cria `data/`, as tabelas e o usuário inicial. Os dados ficam no arquivo H2 e permanecem após fechar o programa.

Se o Maven Wrapper ainda não tiver o Maven em cache, ele pode precisar baixar a distribuição Maven antes de continuar.

## Primeiro acesso

Use a conta de demonstração criada automaticamente:

```text
Usuário: usu
Senha:   123
```

Ainda não há cadastro de usuários pela interface. A conta inicial só é criada se não existir no banco.

## Fluxo de uso

1. Entre com a conta inicial.
2. Na lista, escolha **Novo Chamado**, informe número, título, responsável e depois a descrição.
3. Abra o chamado para consultar o checklist e o histórico.
4. Adicione evidências escolhendo etapa e tipo. Para **Print**, selecione também o arquivo.
5. Acompanhe as pendências e a completude na tela de detalhes ou no painel.
6. Com as três evidências obrigatórias registradas e 100% de completude, use **Encerrar Chamado**.
7. Na tabela de chamados, clique com o botão direito em um item para editar ou excluir.

## Escopo atual

- Aplicação desktop local; não há servidor web nem acesso multiusuário em rede.
- A conta de demonstração é criada automaticamente; não existe tela de cadastro de usuários.
- O layout visual atual foi preservado; a descrição do chamado é solicitada em uma janela complementar.
- Para transferir ou preservar os registros, copie a pasta `data/`, que contém o banco e os anexos.


