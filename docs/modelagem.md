# Segredo — Modelagem

## Requisitos funcionais
1. O usuário se cadastra (nome, e-mail, senha mestra) e faz login.
2. Cada usuário tem o seu cofre; ninguém vê os itens de outro usuário.
3. O cofre guarda três tipos de item: credencial, nota segura e códigos de recuperação.
4. Itens podem ser criados, listados, consultados, editados e excluídos.
5. O conteúdo sigiloso de cada item fica criptografado no banco.
6. O usuário organiza os itens em categorias que ele mesmo cria.
7. O sistema gera senhas aleatórias com tamanho e tipos de caractere escolhidos.
8. O usuário bloqueia e desbloqueia o cofre. Bloqueado, nenhum segredo pode ser lido.

## Requisitos não funcionais
- Senha mestra guardada só como hash (BCrypt).
- Segredos cifrados com AES-GCM; a chave é derivada da senha mestra (PBKDF2) e nunca é gravada no banco nem no código.
- Segredos nunca aparecem em logs nem em mensagens de erro.
- Entradas validadas; erros devolvidos com mensagens claras.

## Entidades e relacionamentos
| Entidade | Atributos principais | Relacionamentos |
|---|---|---|
| `Usuario` | id, nome, email (único), senhaHash, saltCofre | 1 usuário → N categorias, N itens |
| `Categoria` | id, nome | N categorias → 1 usuário; 1 categoria → N itens |
| `ItemCofre` (abstrata) | id, titulo, segredoCifrado, criadoEm, atualizadoEm | N itens → 1 usuário; N itens → 0..1 categoria |
| `Credencial` | url, login | herda de ItemCofre; segredo = senha |
| `NotaSegura` | — | herda de ItemCofre; segredo = texto da nota |
| `CodigosRecuperacao` | servico, quantidadeCodigos | herda de ItemCofre; segredo = os códigos |

Por que um único campo `segredoCifrado` na classe mãe: todo item tem exatamente uma parte sigilosa. Assim a criptografia é feita num só lugar, sem repetir código em cada filha.

## Onde entra o polimorfismo
`ItemCofre` declara métodos abstratos que cada filha implementa do seu jeito:
- `validar()`: Credencial exige URL e login; CodigosRecuperacao exige o serviço; NotaSegura só o título.
- `resumo()`: texto da listagem, sem revelar o segredo. Ex.: "eduardo@github.com", "Nota segura", "8 códigos".

O service chama `item.validar()` e `item.resumo()` sem saber qual é o tipo concreto. Quem decide o comportamento é o objeto.

## Diagrama de classes
```mermaid
classDiagram
    class Usuario {
        -Long id
        -String nome
        -String email
        -String senhaHash
        -byte[] saltCofre
    }
    class Categoria {
        -Long id
        -String nome
    }
    class ItemCofre {
        <<abstract>>
        -Long id
        -String titulo
        -String segredoCifrado
        -LocalDateTime criadoEm
        -LocalDateTime atualizadoEm
        +validar()* void
        +resumo()* String
    }
    class Credencial {
        -String url
        -String login
    }
    class NotaSegura
    class CodigosRecuperacao {
        -String servico
        -int quantidadeCodigos
    }
    Usuario "1" --> "*" Categoria
    Usuario "1" --> "*" ItemCofre
    Categoria "0..1" <-- "*" ItemCofre
    ItemCofre <|-- Credencial
    ItemCofre <|-- NotaSegura
    ItemCofre <|-- CodigosRecuperacao
```

## Classes de serviço (composição)
- `UsuarioService`: cadastro e login.
- `CriptografiaService`: deriva a chave (PBKDF2) e cifra/decifra (AES-GCM).
- `CofreService`: desbloqueio e bloqueio (guarda ou apaga a chave da sessão).
- `ItemCofreService`: CRUD dos itens; usa `CriptografiaService` e `CofreService`.
- `CategoriaService`: CRUD das categorias.
- `GeradorSenhaService`: geração com `SecureRandom`.

Cada service recebe os outros pelo construtor (injeção de dependência). Isso é composição: um objeto usa outros em vez de herdar deles.
