📱 Aplicativo Mobile de Suporte para Abertura de Chamados

Introdução

Este projeto é um protótipo funcional de um aplicativo mobile focado na otimização e agilidade do processo de Suporte Técnico (Service Desk). Ele permite que usuários corporativos ou clientes finais abram, monitorem e gerenciem seus chamados de suporte diretamente de seus dispositivos móveis.

O foco principal do desenvolvimento foi a experiência do usuário (UX/UI), a clareza na visualização do status dos tickets e a demonstração de um gerenciamento de estado eficiente para lidar com dados em tempo real.

✨ Funcionalidades

Ícone

Funcionalidade

Descrição

➕

Abertura Rápida de Chamados

Formulário intuitivo para registrar novos problemas, permitindo categorização e inclusão de detalhes e anexos (simulados).

🔄

Rastreamento em Tempo Real

Dashboard principal que exibe o status atual de cada ticket (ex: Aberto, Em Atendimento, Resolvido).

📜

Histórico de Tickets

Acesso completo a todos os chamados anteriores, facilitando a consulta e reabertura de problemas recorrentes.

🔔

Notificações

Simulação de alertas sobre atualizações no status do chamado ou novas interações.

🛠️ Tecnologias Utilizadas

Este projeto foi construído com foco em desenvolvimento cross-platform e modernas práticas de frontend mobile.

Categoria

Tecnologia

Justificativa

Frontend Mobile

React Native ou Flutter (Ajuste conforme a tecnologia real)

Permite a construção de interfaces nativas para iOS e Android a partir de uma única base de código.

Gerenciamento de Estado

[Redux] / [Context API] / [Zustand] (Ajuste conforme a tecnologia real)

Utilizado para gerenciar o estado global dos tickets (criação, leitura, atualização) de forma previsível e escalável.

Estilização

Styled Components / Tailwind CSS for React Native (Ajuste conforme a tecnologia real)

Garante um design moderno, responsivo e coeso com foco em padrões de design mobile.

Backend (Simulado)

JSON Mockup ou Firebase/Supabase (Para persistência de dados)

Simulação de uma API RESTful para manipulação de dados de tickets.

🚀 Como Executar o Projeto Localmente

Siga os passos abaixo para clonar e rodar a aplicação em seu ambiente de desenvolvimento.

Pré-requisitos

Node.js (versão LTS recomendada)

Yarn ou npm

Git

Um emulador de Android/iOS ou um dispositivo físico.

Conhecimento básico da CLI do React Native/Flutter (Ajuste conforme a tecnologia real).

Instalação

Clone o repositório:

git clone [https://github.com/aavilaa/Aplicativo-Mobile-de-suporte-para-abertura-de-chamados.git](https://github.com/aavilaa/Aplicativo-Mobile-de-suporte-para-abertura-de-chamados.git)
cd Aplicativo-Mobile-de-suporte-para-abertura-de-chamados


Instale as dependências:

npm install
# ou
yarn install


Inicie o servidor de desenvolvimento:

npm start
# ou
yarn start


Execute a aplicação no emulador/dispositivo (Exemplo para React Native):

# Para Android
npm run android 
# ou para iOS
npm run ios


🤝 Contribuições

Sinta-se à vontade para sugerir melhorias, reportar bugs ou submeter pull requests. Toda contribuição é bem-vinda!

🧑‍💻 Autor

Gustavo Avila

Linkedin: www.linkedin.com/in/gustavoavila0802

GitHub: https://github.com/aavilaa

Feito com 💙 por Gustavo Avila.
