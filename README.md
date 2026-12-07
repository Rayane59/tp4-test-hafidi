# TP 4 RAG — Tests de Hafidi

Projet Maven Java 25. Définir `GEMINI_KEY` pour les appels à Gemini. Le test Web exige aussi `TAVILY_API_KEY`. Les clés sont lues depuis l’environnement.

| Classe | Essai |
|---|---|
| `RagNaif` | Ingestion explicite du PDF et questions en console. L’option `--logs` affiche les échanges et la recherche. |
| `TestTransformationQuestion` | Les deux mêmes questions avec et sans reformulation du suivi. |
| `TestRoutage` | Sélection du support RAG ou de la fiche fictive de navette. |
| `TestPasDeRag` | Réponse directe à une salutation et recherche pour une question liée au cours. |
| `TestAvecWeb` | Routage entre le PDF et Tavily. Ajouter `--toutes-sources` pour observer le comportement initial qui consulte les deux. |

Lancer les méthodes `main` depuis IntelliJ après le chargement des dépendances Maven. Les traces distinguent la recherche, le routage et la génération de la réponse.

[Énoncé du TP 4](http://richard.grin.free.fr/emsi/rabat-ia/tp/tp4-rag/index.html)
