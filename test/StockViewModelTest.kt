import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StockViewModelTest {

    @Test
    fun `la recherche filtre par nom ou reference`() {
        val vm = StockViewModel()
        vm.setQuery("article modèle a")
        assertEquals(listOf("A-1024"), vm.state.value.visibleProducts.map { it.ref })
        vm.setQuery("b-20")
        assertEquals(listOf("B-2007", "B-2015", "B-2022"), vm.state.value.visibleProducts.map { it.ref })
    }

    @Test
    fun `le filtre rupture ne garde que les produits en rupture`() {
        val vm = StockViewModel()
        vm.setFilter(StockFilter.OUT)
        val visibles = vm.state.value.visibleProducts
        assertTrue(visibles.isNotEmpty())
        assertTrue(visibles.all { it.status == StockStatus.OUT })
    }

    @Test
    fun `un mouvement de sortie met a jour le stock et l historique`() {
        val vm = StockViewModel()
        val avant = vm.state.value.products.first { it.ref == "A-1024" }.qty
        vm.registerMovement(MovementType.EXIT, "A-1024", 3)
        val s = vm.state.value
        assertEquals(avant - 3, s.products.first { it.ref == "A-1024" }.qty)
        assertEquals(MovementType.EXIT, s.movements.first().type)
        assertEquals(-3, s.movements.first().delta)
    }

    @Test
    fun `le stock ne peut pas devenir negatif`() {
        val vm = StockViewModel()
        vm.registerMovement(MovementType.EXIT, "B-2007", 99) // stock actuel : 0
        assertEquals(0, vm.state.value.products.first { it.ref == "B-2007" }.qty)
    }

    @Test
    fun `ajout de produit avec rejet des references en double`() {
        val vm = StockViewModel()
        val n = vm.state.value.products.size
        vm.addProduct(Product("a-1024", "Doublon", "Catégorie 1", 1, 1, 1.0, 1.0, "Fournisseur 1", 0))
        assertEquals(n, vm.state.value.products.size)
        vm.addProduct(Product("Z-9999", "Article modèle Z", "Catégorie 9", 5, 2, 9.0, 4.0, "Fournisseur 9", 0))
        val s = vm.state.value
        assertEquals(n + 1, s.products.size)
        assertEquals(5, s.products.last().qty)
    }
}
