# Estrutura do Projeto

Este projeto está organizado em módulos/pacotes com responsabilidades bem definidas, separando regras de negócio, configuração, integração e execução do servidor.

## Pastas principais

### `server`
Responsável pelo **servidor do jogo** e pelo controle de execução principal, incluindo o **tick do jogo**.  
É a camada que coordena o funcionamento da aplicação em tempo de execução.

### `platform`
Contém a **API da plataforma do jogo**.  
Aqui ficam as informações dos usuários e cadastros usados para integração entre o server e o manager.

### `domain`
Abriga a **lógica de domínio do jogo**.  
É onde ficam as regras de negócio centrais, comportamentos e entidades relacionadas ao funcionamento do jogo.

### `config`
Contém as **configurações compartilhadas** entre `server` e `platform`.  
Serve para centralizar definições comuns, evitando duplicação e facilitando manutenção.

### `common`
Reúne códigos **comuns e reutilizáveis** entre `server` e `platform`.  
Inclui utilitários, estruturas compartilhadas e componentes genéricos usados em mais de uma parte do projeto.
