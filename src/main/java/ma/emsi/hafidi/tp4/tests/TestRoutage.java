package ma.emsi.hafidi.tp4.tests;

import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;

import java.util.LinkedHashMap;

public class TestRoutage {
    public static void main(String[] args) {
        var embeddings = ConfigurationRag.modeleEmbeddings();
        var cours = ConfigurationRag.recuperateur(ConfigurationRag.COURS_RAG, embeddings, true);
        var navette = ConfigurationRag.recuperateur("navette-rabat.txt", embeddings, true);
        var descriptions = new LinkedHashMap<ContentRetriever, String>();
        descriptions.put(cours, "Support sur le RAG, le fine-tuning et les modèles de langage.");
        descriptions.put(navette, "Fiche de démonstration sur une navette de Rabat : horaires, arrêts et tarifs.");
        var routeur = new LanguageModelQueryRouter(ConfigurationRag.modele("Routage", true), descriptions);
        var augmentation = DefaultRetrievalAugmentor.builder().queryRouter(routeur).build();

        var assistant = ConfigurationRag.assistant(ConfigurationRag.modele("Conversation", true), augmentation);
        ConfigurationRag.poser(assistant, "Bonjour.");
        ConfigurationRag.poser(assistant, "À quelle heure part la première navette du scénario de Rabat ?");
        ConfigurationRag.poser(assistant, "Quelles sont les deux phases du RAG dans le cours ?");
    }
}
