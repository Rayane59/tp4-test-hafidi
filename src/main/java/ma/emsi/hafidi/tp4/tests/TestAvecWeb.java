package ma.emsi.hafidi.tp4.tests;

import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.WebSearchContentRetriever;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;

import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;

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
        boolean toutesSources = Arrays.asList(args).contains("--toutes-sources");
        executer(moteur, QUESTION, toutesSources);
    }

    static void executer(WebSearchEngine moteur, String question, boolean toutesSources) {
        var pdf = ConfigurationRag.recuperateur(ConfigurationRag.COURS_RAG,
                ConfigurationRag.modeleEmbeddings(), true);
        var webSearch = WebSearchContentRetriever.builder().webSearchEngine(moteur).maxResults(3).build();
        ContentRetriever web = query -> {
            var extraits = webSearch.retrieve(query);
            System.out.println("[Recherche Web] " + query.text() + " (" + extraits.size() + " extraits)");
            return extraits;
        };

        QueryRouter routeur;
        if (toutesSources) {
            // Version initiale du test : toute question interroge le PDF et le Web.
            routeur = new DefaultQueryRouter(pdf, web);
        } else {
            var descriptions = new LinkedHashMap<ContentRetriever, String>();
            descriptions.put(pdf, "Support de cours sur le RAG, le fine-tuning et les modèles de langage.");
            descriptions.put(web, "Informations publiques récentes sur le Web hors du support de cours, notamment le sport.");
            routeur = new LanguageModelQueryRouter(ConfigurationRag.modele("Routage Web", true), descriptions);
        }
        var augmentation = DefaultRetrievalAugmentor.builder().queryRouter(routeur).build();
        var assistant = ConfigurationRag.assistant(ConfigurationRag.modele("Conversation", true), augmentation);
        ConfigurationRag.poser(assistant, question);
    }
}
