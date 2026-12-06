import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StockState(
    val products: List<Product>,
    val movements: List<Movement>,
    val query: String = "",
    val filter: StockFilter = StockFilter.ALL,
) {
    val visibleProducts: List<Product>
        get() = products.filter { p ->
            val okQuery = query.isBlank() ||
                p.name.contains(query, ignoreCase = true) || p.ref.contains(query, ignoreCase = true)
            val okFilter = when (filter) {
                StockFilter.ALL -> true
                StockFilter.LOW -> p.status == StockStatus.LOW
                StockFilter.OUT -> p.status == StockStatus.OUT
            }
            okQuery && okFilter
        }

    val stockValue get() = products.sumOf { it.buyPrice * it.qty }
    val lowCount get() = products.count { it.status == StockStatus.LOW }
    val outCount get() = products.count { it.status == StockStatus.OUT }
    val alerts get() = products.filter { it.status != StockStatus.IN_STOCK }
}

class StockViewModel(repo: MockRepository = MockRepository()) {
    private val _state = MutableStateFlow(StockState(repo.products(), repo.movements()))
    val state: StateFlow<StockState> = _state.asStateFlow()

    fun setQuery(q: String) = _state.update { it.copy(query = q) }
    fun setFilter(f: StockFilter) = _state.update { it.copy(filter = f) }

    fun addProduct(p: Product) = _state.update { s ->
        if (s.products.any { it.ref.equals(p.ref, ignoreCase = true) }) s
        else s.copy(products = s.products + p)
    }

    fun registerMovement(type: MovementType, ref: String, quantity: Int) = _state.update { s ->
        val d = type.delta(quantity)
        s.copy(
            products = s.products.map { if (it.ref == ref) it.copy(qty = (it.qty + d).coerceAtLeast(0)) else it },
            movements = listOf(Movement(type, ref, d, "Aujourd'hui")) + s.movements,
        )
    }
}
