package ma.emsi.hafidi.tp4.tests;

import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

final class ConfigurationRag {
    static final String COURS_RAG = "rag.pdf";

    private ConfigurationRag() {
    }

    static ChatModel modele(String usage, boolean journal) {
        String cle = System.getenv("GEMINI_KEY");
        if (cle == null || cle.isBlank()) {
            throw new IllegalStateException("Définissez GEMINI_KEY dans l’environnement.");
        }
        var builder = GoogleGenAiChatModel.builder().apiKey(cle).modelName("gemini-3.5-flash-lite")
                .temperature(0.1).timeout(Duration.ofSeconds(45)).maxRetries(2);
        if (journal) {
            builder.listeners(List.of(new ChatModelListener() {
                @Override
                public void onRequest(ChatModelRequestContext contexte) {
                    for (var message : contexte.chatRequest().messages()) {
                        if (message instanceof UserMessage utilisateur) {
                            System.out.println("[" + usage + " requête] " + utilisateur.singleText());
                        }
                    }
                }

                @Override
                public void onResponse(ChatModelResponseContext contexte) {
                    System.out.println("[" + usage + " réponse] " + contexte.chatResponse().aiMessage().text());
                }
            }));
        }
        return builder.build();
    }

    static EmbeddingModel modeleEmbeddings() {
        return new BgeSmallEnV15QuantizedEmbeddingModel();
    }

    static ContentRetriever recuperateur(String fichier, EmbeddingModel modele, boolean journal) {
        var document = ClassPathDocumentLoader.loadDocument(fichier, new ApacheTikaDocumentParser());
        var splitter = DocumentSplitters.recursive(1000, 100);
        List<TextSegment> segments = splitter.split(document);
        var embeddings = modele.embedAll(segments).content();
        var magasin = new InMemoryEmbeddingStore<TextSegment>();
        magasin.addAll(embeddings, segments);
        var retriever = EmbeddingStoreContentRetriever.builder().embeddingStore(magasin)
                .embeddingModel(modele).maxResults(2).minScore(0.5).build();
        if (!journal) {
            return retriever;
        }
        return query -> {
            var extraits = retriever.retrieve(query);
            System.out.println("[Recherche " + fichier + "] " + query.text()
                    + " (" + extraits.size() + " extraits)");
            return extraits;
        };
    }

    static Assistant assistant(ChatModel modele, RetrievalAugmentor augmentation) {
        return AiServices.builder(Assistant.class).chatModel(modele)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .retrievalAugmentor(augmentation).build();
    }

    static void poser(Assistant assistant, String question) {
        System.out.println("Question — " + question);
        System.out.println("Réponse — " + assistant.chat(question));
    }

    static void lireQuestions(Assistant assistant) throws IOException {
        var entree = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.println("Posez une question sur le document. Une ligne vide termine le test.");
        String question;
        while ((question = entree.readLine()) != null && !question.isBlank()) {
            poser(assistant, question);
        }
    }
}
