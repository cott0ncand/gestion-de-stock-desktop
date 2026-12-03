# Dashboard de Gestion de Stock

## Membres du groupe

- Ouissem
- Noah
- Florian

## Description

Application Desktop de gestion de stock permettant de suivre les produits, les commandes et les ventes d'une entreprise.
L'interface est conçue pour être claire, lisible et explicable (travail d'IHM).

## Stack technique

- **Langage** : Kotlin Multiplatform + Compose JVM (Desktop)
- **Données** : 100% mockées en mémoire (MockRepository)
- **Composant klibs.io** : [Koala Plot](https://klibs.io/project/KoalaPlot/koalaplot-core)
  (`io.github.koalaplot:koalaplot-core`) pour les graphiques (ventes, top produits)
- **Architecture** : MVC simplifié
    - **Model** : data classes (Product, Order, User, Supplier...)
    - **View** : Composables Compose (un fichier par écran, composants découpés)
    - **Controller** : ViewModel + StateFlow pour la logique et l'état
- **Navigation** : par état (`sealed class Screen`) dans `App.kt`, sans librairie externe

## Vues prévues

### Prioritaires

1. **Login** — champ email/mot de passe + bouton de connexion (mocké)
2. **Accueil** — compteurs (produits, catégories, commandes en cours) + graphe des ventes (mois/année) + graphe des
   produits les plus vendus (Koala Plot)
3. **Profil utilisateur** — informations du compte connecté
4. **Produits** — tableau listant les produits : Nom, Référence, Stock, Prix
5. **Ajout de produit** — formulaire de création
6. **Création d'un bon de commande** — formulaire
7. **Gestion des commandes** — liste des commandes en cours

### Secondaires (si le temps le permet)

- Gestion des utilisateurs
- Gestion des bons de réception
- Informations fournisseurs

## Rendu

- **README** : 04/12/2026
- **Projet complet** : 11/12/2026 à 10h15 — repository Git avec code qui compile et fonctionne
