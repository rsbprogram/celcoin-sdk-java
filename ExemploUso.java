package celcoin;

import java.util.Random;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Exemplo prático de como utilizar o CelcoinSDK para 
 * Onboarding (PF e PJ), Pix e Gerenciamento de Webhooks.
 */
public class ExemploUso {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("==================================================");
        System.out.println("🚀 BEM-VINDO AO SDK CELCOIN (EXEMPLO DE USO) 🚀");
        System.out.println("==================================================\n");

        // 1. Inicialização do SDK (Insira suas credenciais reais aqui)
        String CLIENT_ID = "12152cba35.rodolfobaas.celcoinapi.v5"; 
        String CLIENT_SECRET = "38a1d7a01b2d49158064719e6c2802fddb605b8f17cd4b89a424769b729225f3"; 
        
        // URL que receberá os eventos da Celcoin
        String MINHA_URL_WEBHOOK = "https://webhook.site/733a9b10-1c5c-4bc5-8855-6373ef12e8a6"; 
        String EVENTO_WEBHOOK = "onboarding-documentscopy";

        CelcoinSDK sdk = new CelcoinSDK(CLIENT_ID, CLIENT_SECRET, "sandbox");
        System.out.println("✅ SDK Inicializado com sucesso!\n");

        // ---------------------------------------------------------
        // PASSO 1: CADASTRAR O WEBHOOK
        // ---------------------------------------------------------
        System.out.println("⚙️ [PASSO 1] Cadastrando URL de Webhook...");
        sdk.registerWebhook(EVENTO_WEBHOOK, MINHA_URL_WEBHOOK);
        System.out.println("✅ Webhook cadastrado na Celcoin para o evento: " + EVENTO_WEBHOOK + "\n");

        Random random = new Random();
        String telefoneDinamico = "+55119" + (random.nextInt(9000000) + 1000000) + "1";
        
        // ---------------------------------------------------------
        // PASSO 2: CRIAR PROPOSTA PESSOA FÍSICA (PF)
        // ---------------------------------------------------------
        System.out.println("👤 [PASSO 2] Criando Proposta Pessoa Física (PF)...");
        JsonObject propostaPf = sdk.createNaturalPerson(
                "67979262034", 
                "Java da Silva",
                "Maria da Silva",
                "15-05-1990",  
                "java" + random.nextInt(9999) + "@email.com",
                telefoneDinamico
        );

        String idPf = extrairId(propostaPf);

        // ---------------------------------------------------------
        // PASSO 3: AGUARDAR O PROCESSAMENTO (POLLING)
        // ---------------------------------------------------------
        if (idPf != null) {
            System.out.println("✅ Proposta PF criada! ID: " + idPf);
            System.out.println("⏳ [PASSO 3] Aguardando a geração do link de documentoscopia (Máx 30s)...");
            
            String linkExtraido = null;
            for (int i = 1; i <= 6; i++) {
                System.out.println("   🔄 Verificando status na Celcoin (Tentativa " + i + "/6)...");
                JsonObject consulta = sdk.checkProposal(idPf);
                
                linkExtraido = extrairLink(consulta);
                if (linkExtraido != null) {
                    System.out.println("   🎉 Link gerado com sucesso!");
                    break;
                }
                Thread.sleep(10000); 
            }

            if (linkExtraido != null) {
                System.out.println("🔗 URL Extraída: " + linkExtraido);
                System.out.println("📸 QR Code (Base64): " + sdk.generateQrCodeBase64(linkExtraido).substring(0, 40) + "...\n");
            } else {
                System.out.println("⏰ Tempo esgotado no console. O link chegará no seu webhook em breve!\n");
            }
        } else {
            System.out.println("❌ Erro ao criar PF: " + propostaPf.toString() + "\n");
        }

        // ---------------------------------------------------------
        // PASSO 4: CRIAR PROPOSTA PESSOA JURÍDICA (PJ)
        // ---------------------------------------------------------
        System.out.println("🏢 [PASSO 4] Criando Proposta Pessoa Jurídica (PJ)...");
        JsonObject propostaPj = sdk.createLegalPerson(
                "53695873000122", 
                "Empresa Java SDK LTDA",
                "Java Solutions",
                "contato" + random.nextInt(9999) + "@empresa.com",
                "+5511988818881",
                "75471843088",    
                "Java da Silva",
                "15-05-1990"      
        );
        
        String idPj = extrairId(propostaPj);
        if (idPj != null) {
            System.out.println("✅ Proposta PJ criada com sucesso! ID: " + idPj + "\n");
        } else {
            System.out.println("❌ Erro ao criar PJ: " + propostaPj.toString() + "\n");
        }

        // ---------------------------------------------------------
        // PASSO 5: TESTAR MÓDULO PIX (DICTA, ESTÁTICO E DINÂMICO)
        // ---------------------------------------------------------
        System.out.println("💎 [PASSO 5] Testando Integração Pix...");
        
        System.out.println(" 🔍 Consultando chave Pix (testepix@celcoin.com.br)...");
        JsonObject chaveEncontrada = sdk.pix.dictSearchKey("testepix@celcoin.com.br"); // <-- Adicionado .pix
        System.out.println("    Resultado: " + chaveEncontrada.toString());

        System.out.println(" 💰 Gerando cobrança Pix (QR Code Estático) de R$ 10,00...");
        JsonObject cobrancaEstatica = sdk.pix.createStaticPix("testepix@celcoin.com.br", 10.00, "STAT" + random.nextInt(9999)); // <-- Adicionado .pix
        System.out.println("    Resultado: " + cobrancaEstatica.toString());

        System.out.println(" 🚀 Gerando cobrança Pix (QR Code Dinâmico) de R$ 25,50...");
        JsonObject cobrancaDinamica = sdk.pix.createDynamicPix("testepix@celcoin.com.br", 25.50, "DYN" + random.nextInt(9999)); // <-- Adicionado .pix
        System.out.println("    Resultado: " + cobrancaDinamica.toString() + "\n");

        // ---------------------------------------------------------
        // PASSO 6: TESTAR MÓDULO DE PAGAMENTO DE CONTAS (BILLS)
        // ---------------------------------------------------------
        System.out.println("🧾 [PASSO 6] Testando Módulo de Pagamento de Contas...");
        
        // Linha digitável de teste (padrão Febraban)
        String linhaDigitavel = "23793381286008301352856000063307789840000150000";
        
        System.out.println(" 🔍 Consultando boleto...");
        JsonObject consultaBoleto = sdk.bills.consult(linhaDigitavel);
        System.out.println("    Resultado da Consulta: " + consultaBoleto.toString());

        // Extrai o ID da consulta para poder efetuar o pagamento
        if (consultaBoleto.has("transactionId")) {
            long transactionIdAuth = consultaBoleto.get("transactionId").getAsLong();
            System.out.println(" 💸 Confirmando pagamento...");
            JsonObject pagamento = sdk.bills.pay(linhaDigitavel, 20.00, transactionIdAuth, "53695873000122");
            System.out.println("    Resultado do Pagamento: " + pagamento.toString() + "\n");
        } else {
            System.out.println(" ⚠️ Não foi possível extrair o ID para prosseguir com o pagamento.\n");
        }

        // ---------------------------------------------------------
        // PASSO 7: LIMPEZA (EXCLUIR O WEBHOOK DE TESTE)
        // ---------------------------------------------------------
        System.out.println("🧹 [PASSO 6] Limpando ambiente (Excluindo Webhook de Teste)...");
        JsonObject webhooks = sdk.listWebhooks();
        String idParaDeletar = null;

        if (webhooks.has("body") && webhooks.get("body").isJsonObject()) {
            JsonObject bodyWh = webhooks.getAsJsonObject("body");
            if (bodyWh.has("subscriptions") && bodyWh.get("subscriptions").isJsonArray()) {
                JsonArray lista = bodyWh.getAsJsonArray("subscriptions");
                for (int i = 0; i < lista.size(); i++) {
                    JsonObject wh = lista.get(i).getAsJsonObject();
                    if (wh.has("webhookUrl") && wh.get("webhookUrl").getAsString().equals(MINHA_URL_WEBHOOK)) {
                        idParaDeletar = wh.get("subscriptionId").getAsString();
                        break;
                    }
                }
            }
        }

        if (idParaDeletar != null) {
            sdk.deleteWebhook(EVENTO_WEBHOOK, idParaDeletar);
            System.out.println("🗑️✅ Webhook deletado com sucesso! Ambiente limpo.");
        } else {
            System.out.println("⚠️ Webhook não encontrado na lista para exclusão.");
        }

        System.out.println("\n✨ FIM DA DEMONSTRAÇÃO ✨");
    }

    // --- MÉTODOS AUXILIARES PARA O EXEMPLO ---

    private static String extrairId(JsonObject proposta) {
        if (proposta.has("id") && !proposta.get("id").isJsonNull()) return proposta.get("id").getAsString();
        if (proposta.has("proposalId") && !proposta.get("proposalId").isJsonNull()) return proposta.get("proposalId").getAsString();
        if (proposta.has("body") && proposta.get("body").isJsonObject()) {
            JsonObject body = proposta.getAsJsonObject("body");
            if (body.has("id") && !body.get("id").isJsonNull()) return body.get("id").getAsString();
            if (body.has("proposalId") && !body.get("proposalId").isJsonNull()) return body.get("proposalId").getAsString();
        }
        return null;
    }

    private static String extrairLink(JsonObject consulta) {
        if (consulta.has("proposalLink") && !consulta.get("proposalLink").isJsonNull()) return consulta.get("proposalLink").getAsString();
        if (consulta.has("urlDocumentscopy") && !consulta.get("urlDocumentscopy").isJsonNull()) return consulta.get("urlDocumentscopy").getAsString();
        if (consulta.has("body") && consulta.get("body").isJsonObject()) {
            JsonObject bodyObj = consulta.getAsJsonObject("body");
            if (bodyObj.has("proposalLink") && !bodyObj.get("proposalLink").isJsonNull()) return bodyObj.get("proposalLink").getAsString();
            if (bodyObj.has("urlDocumentscopy") && !bodyObj.get("urlDocumentscopy").isJsonNull()) return bodyObj.get("urlDocumentscopy").getAsString();
        }
        return null;
    }
}