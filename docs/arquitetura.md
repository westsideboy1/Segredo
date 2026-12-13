# Arquitetura do Segredo

## 1. Visão geral das camadas

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Controller | `controller` | Recebe a requisição HTTP, valida a entrada (`@Valid`) e devolve a resposta. Não tem regra de negócio. |
| Service | `service` | Regras de negócio: quem pode ver o quê, cifrar e decifrar, gerar e avaliar senhas. |
| Repository | `repository` | Acesso ao banco. São interfaces; o Spring Data gera a implementação. |
| Entity | `entity` | Objetos persistidos e suas regras internas (ex.: `validar()`). |
| DTO | `dto` | O formato do JSON de entrada e saída. Protege a entidade de ser exposta. |
| Exception | `exception` | Erros do domínio e a tradução deles em respostas HTTP. |
| Config | `config` | Configuração do Spring Security. |

## 2. Responsabilidade de cada classe

### Entidades
| Classe | Responsabilidade |
|---|---|
| `Usuario` | Dono do cofre. Guarda nome, e-mail, hash da senha e o salt usado para derivar a chave. |
| `Categoria` | Agrupa itens. Pertence a um usuário. |
| `ItemCofre` (abstrata) | Tudo que todo item tem: título, categoria, dono, segredo cifrado e datas. Define o contrato das filhas. |
| `Credencial` | Item com site, login e senha. Única que diz `segredoEhSenha() = true`. |
| `NotaSegura` | Item cujo segredo é um texto livre. |
| `CodigosRecuperacao` | Item com serviço e quantidade de códigos; o segredo são os códigos. |
| `TipoItem` | Enum com os três tipos, usado nas respostas da API. |

### Serviços
| Classe | Responsabilidade |
|---|---|
| `UsuarioService` | Cadastro (hash BCrypt + salt), conferência de senha (login e desbloqueio), edição do perfil e exclusão da conta. |
| `CriptografiaService` | Só criptografia: gera salt, deriva a chave (PBKDF2) e cifra/decifra (AES-GCM). Não conhece usuário nem sessão. |
| `SessaoDoCofre` | Guarda a chave do cofre **na sessão** do usuário (`@SessionScope`). |
| `CofreService` | Bloqueia, desbloqueia, troca a senha mestra (recifrando os itens) e oferece `cifrar`/`decifrar` com a chave atual. Lança `CofreBloqueadoException` se não houver chave. |
| `ItemCofreService` | CRUD dos itens. Sempre filtra pelo dono, valida, cifra antes de salvar e anexa o aviso de força da senha. |
| `CategoriaService` | CRUD das categorias. Impede nome repetido e, ao excluir, deixa os itens sem categoria. |
| `GeradorSenhaService` | Gera senhas com `SecureRandom`, garantindo um caractere de cada tipo escolhido. |
| `AnalisadorForcaSenhaService` | Classifica uma senha como FRACA, MEDIA ou FORTE e dá sugestões. Nunca bloqueia nada. |
| `TipoCaractere` | Enum com os conjuntos de caracteres; usado pelo gerador e pelo analisador. |

### Controllers e endpoints
| Controller | Endpoints |
|---|---|
| `AuthController` | `POST /api/auth/cadastro`, `POST /api/auth/login`, `GET /api/auth/eu`, `POST /api/auth/logout` |
| `ItemCofreController` | `GET/POST /api/itens`, `GET/PUT/DELETE /api/itens/{id}` |
| `CategoriaController` | `GET/POST /api/categorias`, `PUT/DELETE /api/categorias/{id}` |
| `CofreController` | `GET /api/cofre/estado`, `POST /api/cofre/bloquear`, `POST /api/cofre/desbloquear` |
| `SenhaController` | `GET /api/senhas/gerar`, `POST /api/senhas/avaliar` |
| `ContaController` | `PUT /api/conta` (nome e e-mail), `PUT /api/conta/senha` (trocar senha mestra), `DELETE /api/conta` (excluir conta) |

## 3. Fluxos principais

**Login**
`AuthController.login` → `UsuarioService.autenticar` (busca no `UsuarioRepository` e compara com BCrypt) → cria uma sessão nova → `CofreService.desbloquear(usuario, senha)` → `CriptografiaService.derivarChave` → a chave vai para `SessaoDoCofre`.

**Criar um item**
`ItemCofreController.criar` → `ItemCofreService.criar` → `dados.criarItem()` (cada DTO cria sua entidade) → `item.validar()` → `CofreService.cifrar` → `CriptografiaService.cifrar` → `ItemCofreRepository.save`.

**Consultar um item**
`ItemCofreService.consultar` → `findByIdAndUsuarioId` (404 se não for do usuário) → `CofreService.decifrar` (423 se o cofre estiver bloqueado) → `ItemDetalheResponse` com `detalhes()` e, se for senha, a avaliação de força.

**Trocar a senha mestra**
`ContaController.trocarSenhaMestra` → `CofreService.trocarSenhaMestra` (com `@Transactional`): confere a senha atual → deriva a chave antiga (senha atual + salt atual) → sorteia um salt novo e deriva a chave nova → para cada item, `decifrar` com a antiga e `cifrar` com a nova → `UsuarioService.redefinirSenha` grava o novo hash e o novo salt → a chave nova vai para a sessão. Se algo falhar no meio, a transação desfaz tudo.

**Excluir a conta**
`ContaController.excluir` → `UsuarioService.excluirConta` (confere a senha mestra; apaga itens, categorias e usuário numa transação) → a sessão é encerrada.

**Bloquear**
`CofreController.bloquear` → `CofreService.bloquear` → `SessaoDoCofre.esquecer()`. A partir daí, toda decifragem lança `CofreBloqueadoException`.

## 4. Conceitos de orientação a objetos no código

| Conceito | Onde | Por quê |
|---|---|---|
| **Classe abstrata** | `ItemCofre` | Não existe "item genérico"; o Java impede `new ItemCofre()`. |
| **Herança** | `Credencial`, `NotaSegura`, `CodigosRecuperacao` estendem `ItemCofre` | Reaproveita título, categoria, dono, segredo e datas. |
| **Métodos abstratos** | `resumo()`, `detalhes()`, `getTipo()`, `validarCamposEspecificos()` | Obrigam cada filha a implementar; se faltar, não compila. |
| **Polimorfismo (sobrescrita)** | `item.resumo()` na listagem; `dados.criarItem()` no service | O código chama o método sem saber o tipo; o Java executa a versão do objeto real. Não há `switch` de tipo. |
| **Sobrescrita de método concreto** | `segredoEhSenha()`: `false` na mãe, `true` em `Credencial` | Só a credencial muda o comportamento padrão. |
| **Sobrecarga** | `CofreService.desbloquear(Usuario, String)` e `desbloquear(Long, String)`; os dois construtores de `CredenciaisInvalidasException` | Mesmo nome, parâmetros diferentes. |
| **Template Method** | `ItemCofre.validar()` é `final` e chama `validarCamposEspecificos()` | A regra comum (título) nunca é pulada; cada filha completa a sua parte. |
| **Encapsulamento** | Atributos `private`, sem setters; métodos com intenção (`alterarAcesso`, `moverPara`, `renomear`) | Ninguém altera o estado de qualquer jeito. `getSaltCofre()` devolve uma cópia do array. |
| **Interface selada** | `ItemRequest` permite só três records | O compilador conhece todos os tipos de entrada possíveis. |
| **Composição** | Services recebem outros services e repositories pelo construtor | Um objeto usa outros em vez de herdar deles. |
| **Enum com comportamento** | `TipoCaractere.presenteEm()` | A regra "o que é símbolo" existe num lugar só. |
| **Responsabilidade única** | `CriptografiaService` só cifra; `AnalisadorForcaSenhaService` só avalia | Cada classe tem um motivo para mudar. |
| **Herança nos testes** | `TesteDeApi` (abstrata) | Evita repetir o cadastro e login de teste. |

## 5. O que é do Java, do Spring e do projeto

| Origem | Exemplos |
|---|---|
| **Java** | `abstract`, `final`, `record`, `sealed`, `enum`, `@Override`, `SecureRandom`, `javax.crypto` (PBKDF2, AES-GCM) |
| **Spring / JPA** | `@RestController`, `@Service`, `@Transactional`, `@SessionScope`, `@RestControllerAdvice`, Spring Data (gera SQL pelo nome do método), Spring Security (filtros, sessão, CSRF, BCrypt), JPA (`@Entity`, `@Inheritance`) |
| **Feito no projeto** | Toda a hierarquia de itens, as regras de validação, a decisão de onde a chave vive, o isolamento por usuário, o gerador e o analisador de senhas, o tratamento de erros |

## 6. Segurança (defesa em profundidade)

| Camada | Como |
|---|---|
| Senha de login | Hash BCrypt com salt (não tem volta). |
| Segredos do cofre | AES-256-GCM com IV aleatório por cifragem; GCM detecta adulteração. |
| Chave | Derivada da senha mestra com PBKDF2 (600 mil iterações). Nunca é gravada; vive só na sessão. |
| Bloqueio | Apagar a chave torna os segredos ilegíveis. Expira com a sessão (15 min). |
| Troca de senha | Recifra todo o cofre com chave e salt novos, numa transação só. |
| Interface | Segredo revelado some em 20 s; área de transferência limpa em 30 s; navegador orientado a não autopreencher senhas. |
| Acesso | Toda consulta filtra pelo dono; item de outro usuário responde 404, sem revelar que existe. |
| Login | Mesma mensagem para e-mail inexistente e senha errada; sessão nova a cada login (contra *session fixation*). |
| CSRF | Token em cookie reenviado em cabeçalho + cookie de sessão `SameSite=Strict`. |
| Exposição | DTOs evitam vazar hash e segredos; a listagem nunca traz o segredo. |

**Hash x criptografia:** hash é de mão única e serve para *conferir* (senha de login). Criptografia é de mão dupla com chave e serve para *recuperar* (os segredos do cofre).

## 7. Decisões técnicas

| Decisão | Alternativa | Por quê |
|---|---|---|
| `SINGLE_TABLE` na herança | `JOINED`, `TABLE_PER_CLASS` | Filhas com poucos campos; uma tabela sem JOIN é mais simples e rápida. Colunas das filhas aceitam nulo e o Java valida em `validarCamposEspecificos()`. |
| Senha mestra = senha de login | Senha separada | Uma senha só para lembrar e explicar; o login já destrava o cofre. |
| Sessão no servidor | JWT | Sem biblioteca extra, e a sessão é o lugar natural para a chave do cofre. |
| Chave derivada da senha | Chave fixa em variável de ambiente | Uma chave fixa abriria o cofre de todos; a derivada é única por usuário e nunca é guardada. |
| 404 em vez de 403 | 403 | Não revela a existência de itens de outros usuários. |
| Senha fraca só gera aviso | Recusar | O usuário guarda senhas que já existem em outros serviços. |
| Sem recuperação de conta | Código de recuperação por e-mail | Sem a senha mestra a chave não pode ser recriada. Se o servidor pudesse recuperar o cofre, um invasor do servidor também poderia. |
| E-mail validado só no formato | Enviar código de confirmação | Exigiria um servidor de e-mail externo; o e-mail aqui serve apenas como identificador de login. |

## 8. Testes

| Classe de teste | O que prova |
|---|---|
| `ItemCofreRepositoryTest` | Consulta polimórfica devolve cada item com sua classe real; não encontra item de outro usuário. |
| `UsuarioServiceTest` (Mockito) | Guarda hash e não a senha; recusa e-mail repetido; senha errada e e-mail inexistente dão a mesma mensagem. |
| `CriptografiaServiceTest` | Cifra e decifra; mesmo texto gera cifras diferentes; senha errada não decifra. |
| `GeradorSenhaServiceTest` | Tamanho e tipos respeitados; senhas diferentes; limites validados. |
| `AnalisadorForcaSenhaServiceTest` | Senha comum é fraca; sugestões corretas; senha longa e variada é forte. |
| `AuthControllerTest` | Cadastro, login, sessão e logout; dados inválidos; pedido sem token CSRF é recusado. |
| `ItemCofreControllerTest` | CRUD completo; banco sem texto puro; isolamento entre usuários; tipo não pode mudar. |
| `CategoriaControllerTest` | Excluir categoria preserva itens; nome repetido; categoria de outro usuário. |
| `CofreControllerTest` | Bloqueado responde 423; senha errada não desbloqueia; senha certa desbloqueia. |
| `ContaControllerTest` | Troca de senha recifra os itens e só a nova senha entra; trocar e-mail exige senha; e-mail sem domínio é recusado; excluir conta apaga tudo e encerra a sessão. |
