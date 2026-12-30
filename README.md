# TP JDBC

## Démarrer la base

```
docker compose up
```

## Consignes

Complétez les méthodes de `ClientJdbc` (les détails sont en commentaire dans la classe) :

1. `ouvrirConnexion()` : initier la connexion à la base de données
2. `creerTable()` : créer une table `client` contenant l'`id` (PK), le `nom` (VARCHAR 50) et l'`age` du client
3. `inserer()` : insérer un nouveau client
4. `lister()` : récupérer le contenu de la table

`App` enchaîne ensuite les quatre étapes.