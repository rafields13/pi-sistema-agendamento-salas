# Documentação do Projeto: Sistema de Agendamento de Salas

## 1. Introdução

Este documento detalha a arquitetura, funcionalidades e tecnologias do **Sistema de Agendamento de Salas**, um projeto acadêmico desenvolvido como parte do Projeto Integrador. A aplicação consiste em uma plataforma web completa, com frontend e backend desacoplados, projetada para otimizar a gestão e a reserva de salas e recursos em um ambiente corporativo ou educacional.

O sistema oferece uma interface intuitiva para usuários encontrarem e agendarem salas, enquanto administradores possuem ferramentas robustas para gerenciar os espaços, recursos e usuários. Funcionalidades como autenticação de usuários, catálogos filtráveis, painéis de controle personalizados e notificações por e-mail foram implementadas para criar uma experiência de usuário rica e eficiente.

## 2. Membros do Grupo 4

- Rafael Marliere de Oliveira
- Leonardo Vergutz
- Gabriel Madureira de Jesus Silva
- Luciano Henrique Mousinho Moreira
- Enzo Henrique Ferreira Campos
- Vitor Pereira da Costa

## 3. Tecnologias Utilizadas

A aplicação segue uma arquitetura de cliente-servidor, com tecnologias modernas e consolidadas no mercado.

### 3.1. Frontend (Cliente)

- **Framework:** Angular 19.2
- **Linguagem:** TypeScript
- **Estilização:** Tailwind CSS
- **Comunicação com API:** RxJS para programação reativa e HttpClient para requisições HTTP.
- **Gerenciador de Pacotes:** NPM
- **Ferramentas de Build/Test:** Angular CLI, Karma, Jasmine

### 3.2. Backend (Servidor)

- **Framework:** Spring Boot 3.5.4
- **Linguagem:** Java 17
- **Persistência de Dados:**
    - **ORM:** Spring Data JPA (Hibernate)
    - **Banco de Dados:** PostgreSQL
- **Segurança:**
    - **Autenticação e Autorização:** Spring Security
    - **Tokens:** JSON Web Tokens (JWT) para stateless authentication.
- **Outras Dependências Chave:**
    - **Spring Web:** Para construção de APIs REST.
    - **Spring Boot Starter Mail:** Para envio de notificações por e-mail.
    - **Lombok:** Para reduzir código boilerplate em modelos e entidades.
- **Build e Gerenciamento de Dependências:** Apache Maven

### 3.3. Ambiente de Desenvolvimento

- **Controle de Versão:** Git & GitHub
- **IDEs:** Visual Studio Code (Frontend), IntelliJ IDEA (Backend)

## 4. Arquitetura do Projeto

### 4.1. Arquitetura Geral

O sistema é composto por duas aplicações independentes:

1.  **Aplicação Cliente (Frontend):** Uma Single-Page Application (SPA) desenvolvida em Angular, responsável por toda a interface do usuário e experiência de navegação.
2.  **Aplicação Servidora (Backend):** Uma API RESTful construída com Spring Boot, que centraliza todas as regras de negócio, acesso a dados e segurança.

A comunicação entre o frontend e o backend é realizada exclusivamente através de requisições HTTP/HTTPS, utilizando o formato JSON.

### 4.2. Estrutura do Frontend

O projeto Angular está estruturado de forma modular e escalável:

- **`app/core`:** Contém a lógica central da aplicação, como guards de rota (`AuthGuard`), interceptors (`AuthInterceptor`), modelos de dados (`*.model.ts`) e serviços singleton (`AuthService`).
- **`app/features`:** Organiza as funcionalidades da aplicação em módulos, como `auth`, `bookings`, `catalog`, `rooms`, etc. Cada feature contém seus próprios componentes, serviços e rotas.
- **`app/shared`:** Inclui componentes, pipes e diretivas reutilizáveis em toda a aplicação.
- **`app/environments`:** Gerencia as variáveis de ambiente, como a URL da API do backend.

### 4.3. Estrutura do Backend

O projeto Spring Boot segue uma arquitetura em camadas (Layered Architecture):

- **`Controllers`:** A camada de apresentação, responsável por expor os endpoints da API REST, receber as requisições HTTP e retornar as respostas.
- **`Services`:** Onde reside a lógica de negócio da aplicação. Os serviços orquestram as operações, validam as regras e interagem com a camada de persistência.
- **`Repositories`:** A camada de acesso a dados, que utiliza o Spring Data JPA para abstrair as interações com o banco de dados PostgreSQL.
- **`Models/Entities`:** Classes que mapeiam as tabelas do banco de dados (usando anotações JPA) e representam as entidades de negócio (Sala, Recurso, Agendamento, Usuário, etc.).
- **`Security`:** Pacote contendo as configurações do Spring Security, filtros JWT e lógica de autenticação.

## 5. Funcionalidades Implementadas (Baseado nas Sprints)

A seguir, um resumo das principais funcionalidades desenvolvidas, organizadas conforme o backlog do projeto:

- **Sprint 1 (Fundação e Login):**
    - Criação e configuração da estrutura base dos projetos frontend e backend.
    - Implementação do sistema de **cadastro e login de usuários** com autenticação baseada em JWT.

- **Sprint 2 & 3 (CRUD de Salas e Recursos):**
    - Módulos de gerenciamento completo (Criar, Ler, Atualizar, Deletar) para **Salas** e **Recursos**, acessíveis por usuários com perfil de administrador.

- **Sprint 4 (Realização de Agendamentos):**
    - Funcionalidade central de **criação de agendamentos**, com validações para impedir reservas em horários passados ou já ocupados.
    - Implementação da tela **"Meus Agendamentos"**, onde o usuário pode visualizar seu histórico e reservas futuras.

- **Sprint 5 (Mapa de Salas):**
    - Adição de um **mapa interativo** para visualização da localização das salas e seu status de ocupação em tempo real, melhorando a experiência de busca.

- **Sprint 6 (Feedback e Recorrência):**
    - Sistema de **avaliação de salas** (nota e comentário) após o uso.
    - Funcionalidade de **agendamento recorrente** (semanal, quinzenal, mensal) para otimizar a marcação de eventos repetitivos.

- **Sprint 7 (Flexibilidade e Otimização):**
    - Sistema de **check-in na sala** para confirmar a presença, com cancelamento automático da reserva em caso de não comparecimento.
    - Opção para **estender o tempo de uso** de uma reserva ativa, caso a sala continue disponível.

- **Sprint 8 (Notificações):**
    - Implementação de um serviço de envio de **notificações por e-mail** para lembrar os usuários sobre seus próximos agendamentos.

- **Sprint 9 (Painel do Usuário):**
    - Criação do **"Meu Painel"**, uma área personalizada para o usuário gerenciar ativamente suas reservas futuras, com opções para editar e cancelar.

- **Sprint 10 (Catálogo e Busca):**
    - Desenvolvimento de um **catálogo de salas** com filtros avançados por capacidade, recursos disponíveis e localização, facilitando a descoberta do espaço ideal.

## 6. Instruções de Instalação e Execução

### 6.1. Pré-requisitos

- **Node.js** e **NPM** (para o Frontend)
- **JDK 17** ou superior (para o Backend)
- **Apache Maven** (para o Backend)
- **PostgreSQL** (banco de dados)
- **Git** (para clonar o repositório)

### 6.2. Backend

1.  Clone o repositório.
2.  Navegue até a pasta do servidor: `cd server/sistema-agendamento-salas`
3.  Configure o arquivo `src/main/resources/application.properties` com as credenciais do seu banco de dados PostgreSQL.
4.  Execute o projeto com o Maven:
    ```bash
    mvn spring-boot:run
    ```
5.  A API estará disponível em `http://localhost:8080`.

### 6.3. Frontend

1.  Navegue até a pasta do cliente: `cd client/sistema-agendamento-salas`
2.  Instale as dependências:
    ```bash
    npm install
    ```
3.  Inicie o servidor de desenvolvimento do Angular:
    ```bash
    ng serve
    ```
4.  Acesse a aplicação no seu navegador em `http://localhost:4200`.

---
