# Diagrama Entidade-Relacionamento — KeyPasso

```mermaid
flowchart TD
    U[USUÁRIO]
    U --- U1([Identificador - PK])
    U --- U2([Nome])
    U --- U3([E-mail])
    U --- U4([Senha])
    U --- U5([Código de recuperação])
    U --- U6([Data de cadastro])

    C[CONTATO]
    C --- C1([Identificador - PK])
    C --- C2([Nome])
    C --- C3([Celular])
    C --- C4([E-mail])

    A[ANOTAÇÃO]
    A --- A1([Identificador - PK])
    A --- A2([Título])
    A --- A3([Texto])
    A --- A4([Data de criação])
    A --- A5([Categoria])
    A --- A6([Favorito])
```

O modelo representa as três entidades do sistema.
A implementação atual não estabelece relacionamentos entre elas.
