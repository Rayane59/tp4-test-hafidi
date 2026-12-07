# Utilisation de l’IA — TP 4 Tests

## 1. Reformulation d’une question de suivi — Test 2

- **Problème rencontré** — La question « Dans le support de cours fourni, à quoi c’est comparé ? » ne précisait pas qu’elle portait sur le fine-tuning. Le RAG a donc récupéré des passages peu pertinents.
- **Raison de l’utilisation de l’IA** — J’avais confié à l’IA la comparaison du comportement du RAG avec et sans reformulation.
- **Prompt utilisé (extrait)** — « compare moi les deux et donne moi les resultats ».
- **Réponse de l’IA** — L’IA a lancé les deux essais. Avec `CompressingQueryTransformer`, la recherche a utilisé la question reformulée « Dans le support de cours de R. Grin sur le Fine-tuning et le RAG, à quoi le fine-tuning est-il comparé ? ».
- **Ce que j’ai appris** — Une question de suivi peut être claire dans la conversation et rester ambiguë pour la recherche. La reformulation reprend le sujet de l’échange précédent et le rend explicite.

## 2. Recherche dans le PDF pour des questions hors sujet — Tests 3 à 5

- **Problème rencontré** — Au test 3, une salutation déclenchait une recherche dans les deux documents. Au test 5, le mode qui consultait les deux sources récupérait aussi deux extraits du PDF pour une question sur les prochains matchs de l’équipe du Maroc.
- **Raison de l’utilisation de l’IA** — J’avais demandé à l’IA de réaliser les essais de routage et de vérifier quelles sources étaient réellement consultées.
- **Prompt utilisé** — realise les essais et la verification.
- **Réponse de l’IA** — L’IA a vérifié qu’au test 4, le modèle pouvait répondre à « Bonjour » sans rechercher dans le PDF. Pour le bonus du test 5, les traces de la simulation ont confirmé que la question sur les matchs déclenchait uniquement la recherche Web.
- **Ce que j’ai appris** — Le routeur intervient avant la recherche. Il peut sélectionner la source adaptée à la question ou laisser le modèle répondre directement quand aucune source n’est nécessaire.

## 3. Clé Tavily absente — Test 5

- **Problème rencontré** — La variable `TAVILY_API_KEY` était absente, ce qui empêchait de vérifier l’appel au service Tavily.
- **Raison de l’utilisation de l’IA** — Pendant les vérifications du TP4 que je lui avais confiées, l’IA a cherché à valider le fonctionnement du code malgré l’absence de clé.
- **Prompt utilisé** — analyse moi le code et dis moi ou ce trouve l erreur
- **Réponse de l’IA** — L’IA a utilisé un serveur local qui renvoyait une réponse simulée au format attendu par le client Tavily. Elle a comparé les traces du mode qui interroge les deux sources et celles du mode qui passe par le routeur.
- **Ce que j’ai appris** — Une simulation locale permet de vérifier le traitement d’une réponse et le choix de la source. L’appel à Tavily reste à vérifier avec une vraie clé.
