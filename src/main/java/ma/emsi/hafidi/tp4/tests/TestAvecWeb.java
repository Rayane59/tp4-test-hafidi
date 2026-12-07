package ma.emsi.hafidi.tp4.tests;

import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.WebSearchContentRetriever;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;

import java.time.Duration;

public class TestAvecWeb {
    static final String QUESTION = "Quels sont les prochains matchs de l'équipe nationale de football du Maroc ?";

    public static void main(String[] args) {
        String cle = System.getenv("TAVILY_API_KEY");
        if (cle == null || cle.isBlank()) {
            cle = System.getenv("TAVILY_KEY");
        }
        if (cle == null || cle.isBlank()) {
            throw new IllegalStateException("Définissez TAVILY_API_KEY pour appeler le moteur Tavily.");
        }
        var moteur = TavilyWebSearchEngine.builder().apiKey(cle).timeout(Duration.ofSeconds(20)).build();
        executer(moteur, QUESTION);
    }

    static void executer(WebSearchEngine moteur, String question) {
        var pdf = ConfigurationRag.recuperateur(ConfigurationRag.COURS_RAG,
                ConfigurationRag.modeleEmbeddings(), true);
        var webSearch = WebSearchContentRetriever.builder().webSearchEngine(moteur).maxResults(3).build();
        ContentRetriever web = query -> {
            var extraits = webSearch.retrieve(query);
            System.out.println("[Recherche Web] " + query.text() + " (" + extraits.size() + " extraits)");
            return extraits;
        };

        QueryRouter routeur = new DefaultQueryRouter(pdf, web);
        var augmentation = DefaultRetrievalAugmentor.builder().queryRouter(routeur).build();
        var assistant = ConfigurationRag.assistant(ConfigurationRag.modele("Conversation", true), augmentation);
        ConfigurationRag.poser(assistant, question);
    }
}
