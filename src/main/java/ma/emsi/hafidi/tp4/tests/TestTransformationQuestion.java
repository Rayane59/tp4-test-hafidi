package ma.emsi.hafidi.tp4.tests;

import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;

public class TestTransformationQuestion {
    public static void main(String[] args) {
        var modele = ConfigurationRag.modele("Conversation", true);
        var recuperateur = ConfigurationRag.recuperateur(ConfigurationRag.COURS_RAG,
                ConfigurationRag.modeleEmbeddings(), true);

        System.out.println("ESSAI SANS REFORMULATION");
        var sans = DefaultRetrievalAugmentor.builder()
                .queryRouter(new DefaultQueryRouter(recuperateur)).build();
        poserQuestions(ConfigurationRag.assistant(modele, sans));

        System.out.println("ESSAI AVEC REFORMULATION");
        var avec = DefaultRetrievalAugmentor.builder()
                .queryTransformer(new CompressingQueryTransformer(ConfigurationRag.modele("Reformulation", true)))
                .queryRouter(new DefaultQueryRouter(recuperateur)).build();
        poserQuestions(ConfigurationRag.assistant(modele, avec));
    }

    private static void poserQuestions(Assistant assistant) {
        ConfigurationRag.poser(assistant, "Qu'est-ce que le fine-tuning ?");
        ConfigurationRag.poser(assistant, "Dans le support de cours fourni, à quoi c'est comparé ?");
    }
}
