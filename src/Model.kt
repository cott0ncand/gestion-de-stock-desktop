enum class StockStatus(val label: String) { IN_STOCK("En stock"), LOW("Stock bas"), OUT("Rupture") }

enum class StockFilter(val label: String) { ALL("Tous"), LOW("Stock bas"), OUT("Rupture") }

enum class MovementType(val label: String) {
    ENTRY("Entrée"), EXIT("Sortie"), ADJUSTMENT("Ajustement");

    /** Variation de stock : l'ajustement accepte une quantité négative. */
    fun delta(quantity: Int) = when (this) {
        ENTRY -> quantity
        EXIT -> -quantity
        ADJUSTMENT -> quantity
    }
}

data class Product(
    val ref: String,
    val name: String,
    val category: String,
    val qty: Int,
    val threshold: Int,
    val price: Double,        // prix de vente
    val buyPrice: Double,     // prix d'achat
    val supplier: String,
    val colorIndex: Int,
) {
    val status: StockStatus
        get() = when {
            qty <= 0 -> StockStatus.OUT
            qty < threshold -> StockStatus.LOW
            else -> StockStatus.IN_STOCK
        }
}

data class Movement(val type: MovementType, val ref: String, val delta: Int, val whenLabel: String)
