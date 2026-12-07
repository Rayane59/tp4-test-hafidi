package ma.emsi.hafidi.tp4.tests;

import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.QueryRouter;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TestPasDeRag {
    public static void main(String[] args) {
        var modele = ConfigurationRag.modele("Conversation et décision", true);
        var recuperateur = ConfigurationRag.recuperateur(ConfigurationRag.COURS_RAG,
                ConfigurationRag.modeleEmbeddings(), true);
        var questionRoutage = PromptTemplate.from("""
                La demande suivante porte-t-elle sur l'intelligence artificielle, le RAG ou le fine-tuning ?
                Demande : {{question}}
                Réponds uniquement par oui, non ou peut-être.
                """);

        QueryRouter routeur = query -> {
            String decision = modele.chat(questionRoutage.apply(Map.of("question", query.text())).text())
                    .strip().toLowerCase(Locale.ROOT).replaceAll("[.!?]+$", "");
            boolean interrogerLePdf = !decision.equals("non");
            System.out.println("[Décision] " + query.text() + " -> " + decision
                    + (interrogerLePdf ? ", PDF consulté" : ", sans recherche dans le PDF"));
            return interrogerLePdf ? List.<ContentRetriever>of(recuperateur) : List.<ContentRetriever>of();
        };

        var augmentation = DefaultRetrievalAugmentor.builder().queryRouter(routeur).build();
        var assistant = ConfigurationRag.assistant(modele, augmentation);
        ConfigurationRag.poser(assistant, "Bonjour.");
        ConfigurationRag.poser(assistant, "À quoi sert le découpage des documents dans le RAG ?");
    }
}
