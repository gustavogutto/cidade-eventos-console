# Sistema de Cadastro e Notificação de Eventos (Console - Java 17)

Projeto em Java (console) seguindo paradigma OO e arquitetura simples em camadas (MVC leve).
- Persistência dos eventos em `events.data` (texto, com participantes).
- Carregamento automático ao iniciar e salvamento ao sair.
- Ordenação por proximidade de horário; indica **OCORRENDO AGORA**, **JÁ OCORREU** ou em quanto tempo começa.
- Cadastro de usuário (nome, e-mail, cidade, telefone) e participação/cancelamento em eventos.
- Categorias delimitadas (FESTA, ESPORTES, SHOW, TEATRO, FEIRA, PALESTRA, ENCONTRO, OUTROS).
- Campo obrigatório para evento: nome, endereço, categoria, horário, descrição (+ cidade).

## Como executar (Maven)
Requisitos: Java 17+ e Maven 3.9+

```bash
cd cidade-eventos-console
mvn -q -DskipTests clean package
mvn -q exec:java
```

Ou execute a classe `com.cidadeeventos.Main` pela sua IDE (Eclipse, IntelliJ, NetBeans, Replit).

## Formato do arquivo `events.data`
```
# id|name|address|category|time|description|city|participants(separados por ;)
abcd1234|Show da Banda X|Rua A, 123|SHOW|2025-10-12 20:00|Show de rock|São Paulo|alice@email.com;bob@email.com
```
- `time` usa o formato `yyyy-MM-dd HH:mm`.
- Quebra de linha na descrição vira `\n`.

## Duração padrão de um evento
Para determinar se está **OCORRENDO AGORA**, assume-se duração padrão de 2h a partir do horário definido.

## Diagrama de Classes (Mermaid)
```mermaid
classDiagram
    direction LR
    class Main
    Main --> MenuController
    MenuController --> EventService
    MenuController --> UserService
    EventService --> EventRepository
    EventService --> Event
    MenuController --> Event
    MenuController --> User
    EventRepository --> Event
    Event --> Category
    class MenuController {
      -EventService eventService
      -UserService userService
      +start()
    }
    class EventService {
      -EventRepository repository
      -Map~String,Event~ events
      +createEvent(...)
      +listSortedByTime() List~Event~
      +listEventsForUser(email) List~Event~
      +joinEvent(id,email) boolean
      +cancelParticipation(id,email) boolean
      +listOngoing() List~Event~
      +listPast() List~Event~
      +statusFor(Event) String
      +load()
      +save()
    }
    class EventRepository {
      -Path filePath
      +loadAll() List~Event~
      +saveAll(Collection~Event~)
    }
    class Event {
      -String id
      -String name
      -String address
      -Category category
      -LocalDateTime time
      -String description
      -String city
      -Set~String~ participants
      +addParticipant(email)
      +removeParticipant(email)
    }
    class User {
      -String name
      -String email
      -String city
      -String phone
    }
    enum Category {
      FESTA
      ESPORTES
      SHOW
      TEATRO
      FEIRA
      PALESTRA
      ENCONTRO
      OUTROS
    }
```

## Extensões sugeridas
- Filtro por cidade do usuário ao listar eventos.
- Persistir usuários em `users.data`.
- Notificações por e-mail / integração com APIs.
- Campo de duração customizável por evento.
```

