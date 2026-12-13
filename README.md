# 🔐 Segredo — Gerenciador de Segredos Digitais

Cofre pessoal para guardar credenciais, notas confidenciais e códigos de recuperação, com os segredos **criptografados no banco** e uma chave que só existe enquanto o cofre está desbloqueado.

Trabalho da disciplina de **Programação Orientada a Objetos (IFBA)**, feito em Java com Spring Boot.

![Tela do cofre](docs/imagens/cofre.png)

## Funcionalidades

- **Cadastro e login** com senha mestra guardada como hash BCrypt.
- **Cofre pessoal**: cada usuário só enxerga os próprios itens.
- **Três tipos de item**, modelados com herança e polimorfismo:
  - 🔑 **Credencial**: site, login e senha.
  - 📝 **Nota segura**: texto livre confidencial.
  - 🧾 **Códigos de recuperação**: lista de códigos de um serviço.
- **CRUD completo** de itens (criar, listar, consultar, editar, excluir).
- **Criptografia AES-256-GCM** do conteúdo sigiloso, com chave derivada da senha mestra (PBKDF2).
- **Categorias** criadas por cada usuário para organizar o cofre.
- **Gerador de senhas** com tamanho e tipos de caractere configuráveis (`SecureRandom`).
- **Aviso de senha fraca**: o sistema avalia a senha e sugere melhorias, mas nunca impede o cadastro.
- **Bloqueio e desbloqueio do cofre**: bloqueado, nenhum segredo pode ser lido. Bloqueio automático após 15 minutos sem uso.
- **Perfil**: editar nome e e-mail (trocar o e-mail exige a senha mestra), **trocar a senha mestra** recifrando todo o cofre com a nova chave e **excluir a conta** com todos os dados.
- **Cuidados na interface**: o segredo revelado se esconde sozinho após 20 s, a área de transferência é limpa 30 s depois de copiar, tema claro e escuro e layout adaptado para celular.

| Detalhe de um item | Perfil (tema claro) |
|---|---|
| ![Detalhe](docs/imagens/detalhe.png) | ![Perfil](docs/imagens/perfil.png) |

| Celular | Item no celular | Cofre no tema claro |
|---|---|---|
| ![Celular](docs/imagens/celular.png) | ![Detalhe no celular](docs/imagens/celular-detalhe.png) | ![Tema claro](docs/imagens/cofre-claro.png) |

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Back-end | Java 21, Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security) |
| Banco de dados | MySQL 8.4 (H2 em memória nos testes) |
| Criptografia | `javax.crypto` do Java (PBKDF2WithHmacSHA256 + AES/GCM) e BCrypt do Spring Security |
| Testes | JUnit 5, Mockito, MockMvc, AssertJ |
| Front-end | React 19 + Vite |

## Como executar

**Pré-requisitos:** JDK 21, Node.js 22 e Docker (para o MySQL).

1. Suba o banco de dados:
   ```bash
   cd backend
   docker compose up -d
   ```
   Sem Docker, crie no seu MySQL um usuário `segredo` com senha `segredo` (ou defina as variáveis `DB_USER` e `DB_PASSWORD`).

2. Rode a API (porta 8080):
   ```bash
   cd backend
   ./mvnw spring-boot:run        # no Windows: mvnw.cmd spring-boot:run
   ```

3. Rode a interface (porta 5173) em outro terminal:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

4. Acesse **http://localhost:5173** e crie uma conta. Use apenas dados fictícios.

### Testes

```bash
cd backend
./mvnw test
```

São 34 testes automatizados: unitários (serviços, criptografia, gerador e analisador de senha) e de integração da API (fluxos completos com sessão, CSRF, bloqueio, troca de senha, exclusão de conta e isolamento entre usuários).

## Arquitetura

```
frontend (React)  ──JSON /api──►  Controller ─► Service ─► Repository ─► MySQL
                                                   │
                                     CofreService ─┴─ CriptografiaService
```

- `entity`: classes persistidas, incluindo a hierarquia `ItemCofre` (abstrata) → `Credencial`, `NotaSegura`, `CodigosRecuperacao`.
- `repository`: acesso a dados com Spring Data JPA.
- `service`: regras de negócio, criptografia, gerador e analisador de senhas.
- `controller`: endpoints REST.
- `dto`: dados de entrada e saída da API (a entidade nunca sai direto na resposta).
- `exception`: exceções do domínio e o tratador central de erros.
- `config`: configuração do Spring Security.

Documentação detalhada:
- [Modelagem e diagrama de classes](docs/modelagem.md)
- [Arquitetura, responsabilidade das classes e conceitos de POO](docs/arquitetura.md)

## Limitações conhecidas

Este é um projeto acadêmico, feito com cuidado mas **não equivalente a um gerenciador de senhas comercial**:

- A criptografia acontece no servidor. Durante o desbloqueio, a chave fica na memória do servidor (na sessão do usuário).
- Não há limite de tentativas de login ou desbloqueio.
- **Não existe recuperação de conta, por decisão de projeto**: a chave do cofre vem da senha mestra, então nem o servidor consegue abrir os segredos sem ela. Esquecer a senha mestra significa perder os segredos.
- O e-mail é validado apenas no formato (não há envio de código de confirmação).
- Deve ser executado com HTTPS em qualquer uso fora da máquina local.
