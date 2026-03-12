# Celcoin Java SDK 🚀

SDK Profissional para integração com serviços BaaS Celcoin (Onboarding, Pix e Pagamentos).

## 🛠️ Instalação
Importe o arquivo `celcoin-sdk-1.0-SNAPSHOT.jar` para o seu projeto e adicione as dependências do `OkHttp3` e `Gson` no seu `pom.xml` ou `build.gradle`.

## 🚀 Como usar

### 1. Inicialização
```java
CelcoinSDK sdk = new CelcoinSDK("SEU_CLIENT_ID", "SEU_CLIENT_SECRET", "sandbox");

// Criar Pix Estático
JsonObject pixEstatico = sdk.pix.createStaticPix("chave@email.com", 10.50, "ID_TRANSACAO");

// Criar Pix Dinâmico (CobV)
JsonObject pixDinamico = sdk.pix.createDynamicPix("chave@email.com", 50.00, "PEDIDO_123");

// Passo 1: Consultar Boleto
JsonObject consulta = sdk.bills.consult("34191090080224169038217612350001281310000005000");

// Passo 2: Confirmar Pagamento
long authId = consulta.get("transactionId").getAsLong();
JsonObject recibo = sdk.bills.pay("LINHA_DIGITAVEL", 50.00, authId, "SEU_CPF_CNPJ");

JsonObject proposta = sdk.createNaturalPerson("CPF", "Nome Completo", "Nome Mãe", "DataNascimento", "Email", "Telefone");


📦 Módulos e Funcionalidades
O SDK está dividido em módulos lógicos para facilitar a manutenção e o uso. Abaixo estão as capacidades de cada um:

1. 📂 Core & Autenticação
O coração do SDK. Ele gerencia a segurança para você.

Gestão de Token OAuth2: Autenticação automática com a Celcoin. O SDK renova o token sempre que necessário sem intervenção manual.

Ambiente Híbrido: Suporte nativo para alternar entre sandbox (testes) e produção apenas mudando um parâmetro no construtor.

Geração de QR Code: Conversão de strings de pagamento (EMV) em imagens Base64 para exibição direta em interfaces web ou mobile.

2. 💎 Módulo Pix (sdk.pix)
Integração completa com o arranjo de pagamentos instantâneos.

Consulta DICT (Chaves): Verifique se uma chave Pix (CPF, E-mail, Telefone ou Aleatória) existe e retorne os dados do recebedor (Nome e Banco) antes de pagar.

Pix Estático (Comum): Gere códigos QR para valores fixos ou abertos, ideal para checkouts rápidos ou doações.

Pix Dinâmico (CobV): Gere cobranças exclusivas por transação com suporte a IDs de pedidos, garantindo maior controle e segurança na conciliação bancária.

Roteamento Inteligente: O módulo identifica se você está em Sandbox ou Produção e ajusta automaticamente os endpoints entre v5 e OpenFinance v1.

🧾 3. Módulo de Pagamento de Contas (sdk.bills)
Permite que o seu sistema pague boletos e contas de consumo (Água, Luz, Telefone).

Validação de Linha Digitável: Verifica matematicamente se o código de barras é válido antes de enviar para a rede bancária.

Consulta de Boletos (Authorize): Retorna o valor exato, data de vencimento e o beneficiário do boleto para confirmação do usuário.

Confirmação de Pagamento: Executa a liquidação financeira do título com geração de comprovante NSU.

👤 4. Módulo de Onboarding (BaaS)
Ferramentas para abertura de contas digitais e KYC (Know Your Customer).

Pessoa Física (PF): Submissão de propostas para abertura de conta com validação de documentos.

Pessoa Jurídica (PJ): Cadastro de empresas com estrutura de sócios e dados empresariais.

Documentoscopia: Geração automática de links para captura de fotos de documentos e biometria facial.

Polling de Status: Consulta do progresso da análise da conta em tempo real.

🪝 5. Módulo de Webhooks
Mantenha o seu sistema sincronizado com a Celcoin via eventos.

Registro Dinâmico: Cadastre URLs para receber notificações de contas pagas, propostas aprovadas ou transferências recebidas.

Gestão de Assinaturas: Liste ou remova webhooks ativos diretamente via código.

🛒 Exemplo Prático: Fluxo de Venda (Checkout)
Imagine que o seu cliente tem um e-commerce. Veja como o seu SDK resolve o pagamento de um pedido de R$ 150,00 em segundos:

Java
// 1. O cliente final clica em "Pagar com Pix" no site
String idPedido = "PED-998877";
double valorTotal = 150.00;
String chaveRecebedor = "financeiro@suaempresa.com.br";

// 2. O SDK gera a cobrança dinâmica exclusiva para este pedido
JsonObject cobranca = sdk.pix.createDynamicPix(chaveRecebedor, valorTotal, idPedido);

if (cobranca.has("emvqrcps")) {
    String copiaECola = cobranca.get("emvqrcps").getAsString();
    
    // 3. O SDK converte o código em um QR Code (Base64) para exibir na tela
    String qrCodeBase64 = sdk.generateQrCodeBase64(copiaECola);
    
    System.out.println("✅ Cobrança Gerada! Mostre este QR Code ao cliente: " + qrCodeBase64);
}

// 4. (Opcional) O seu servidor fica aguardando a confirmação via Webhook
// O Webhook avisará quando o status do 'PED-998877' mudar para 'PAID'
🛠️ Requisitos de Dependência

XML
<dependencies>
    <dependency>
        <groupId>com.squareup.okhttp3</groupId>
        <artifactId>okhttp</artifactId>
        <version>4.12.0</version>
    </dependency>

    <dependency>
        <groupId>com.google.code.gson</groupId>
        <artifactId>gson</artifactId>
        <version>2.10.1</version>
    </dependency>
</dependencies>