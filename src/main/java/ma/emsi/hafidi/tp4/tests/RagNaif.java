package ma.emsi.hafidi.tp4.tests;

import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;

import java.util.Arrays;

public class RagNaif {
    public static void main(String[] args) throws Exception {
        boolean journal = Arrays.asList(args).contains("--logs");
        var recuperateur = ConfigurationRag.recuperateur(ConfigurationRag.COURS_RAG,
                ConfigurationRag.modeleEmbeddings(), journal);
        var augmentation = DefaultRetrievalAugmentor.builder()
                .queryRouter(new DefaultQueryRouter(recuperateur)).build();
        var assistant = ConfigurationRag.assistant(ConfigurationRag.modele("Conversation", journal), augmentation);

        ConfigurationRag.poser(assistant, "Quelle est la signification de RAG et à quoi cela sert-il ?");
        ConfigurationRag.lireQuestions(assistant);
    }
}
