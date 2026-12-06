class MockRepository {
    fun products() = listOf(
        Product("A-1024", "Article modèle A", "Catégorie 1", 4, 10, 24.90, 14.0, "Fournisseur 1", 0),
        Product("A-1031", "Article modèle B", "Catégorie 1", 2, 8, 39.00, 22.0, "Fournisseur 1", 1),
        Product("A-1045", "Article modèle E", "Catégorie 1", 36, 10, 12.50, 6.0, "Fournisseur 1", 2),
        Product("B-2007", "Article modèle C", "Catégorie 2", 0, 5, 59.00, 33.0, "Fournisseur 2", 3),
        Product("B-2015", "Article modèle D", "Catégorie 2", 0, 6, 18.00, 9.0, "Fournisseur 2", 4),
        Product("B-2022", "Article modèle F", "Catégorie 2", 18, 6, 27.50, 15.0, "Fournisseur 2", 5),
        Product("C-3002", "Article modèle G", "Catégorie 3", 52, 15, 8.90, 4.0, "Fournisseur 3", 0),
        Product("C-3010", "Article modèle H", "Catégorie 3", 21, 10, 14.00, 7.0, "Fournisseur 3", 1),
    )

    fun movements() = listOf(
        Movement(MovementType.ENTRY, "A-1024", 20, "Aujourd'hui"),
        Movement(MovementType.EXIT, "B-2007", -3, "Aujourd'hui"),
        Movement(MovementType.EXIT, "A-1031", -1, "Hier"),
        Movement(MovementType.ADJUSTMENT, "C-3002", -2, "Hier"),
    )
}
