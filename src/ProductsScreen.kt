import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.rememberDialogState

@Composable
fun ProductsScreen(state: StockState, vm: StockViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PageTitle("Produits")
            Spacer(Modifier.weight(1f))
            PrimaryButton("+ Nouveau produit", onClick = { showDialog = true })
        }
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(state.query, vm::setQuery, "Rechercher un produit ou une réf.", Modifier.width(380.dp))
            StockFilter.entries.forEach {
                OutlineButton(it.label, { vm.setFilter(it) }, selected = state.filter == it, pill = true)
            }
            Spacer(Modifier.weight(1f))
            Text("Importer / exporter CSV", color = Palette.Muted) // TODO : import/export CSV
        }
        Spacer(Modifier.height(20.dp))
        AppCard(Modifier.fillMaxWidth().weight(1f)) {
            val w = listOf(1f, 3f, 1.6f, .7f, .8f, 1.3f, 1.4f)
            HeaderRow(w, listOf("Réf.", "Produit", "Catégorie", "Qté", "Seuil", "Prix de vente", "Statut"))
            Column(Modifier.verticalScroll(rememberScrollState())) {
                state.visibleProducts.forEach { p ->
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(p.ref, Modifier.weight(w[0]), color = Palette.Text)
                        Row(Modifier.weight(w[1]), verticalAlignment = Alignment.CenterVertically) {
                            ProductThumb(p.colorIndex)
                            Text(p.name, Modifier.padding(start = 12.dp), fontWeight = FontWeight.Bold, color = Palette.Text)
                        }
                        Text(p.category, Modifier.weight(w[2]), color = Palette.Muted)
                        Text("${p.qty}", Modifier.weight(w[3]), fontWeight = FontWeight.Bold, color = Palette.Text)
                        Text("${p.threshold}", Modifier.weight(w[4]), color = Palette.Text)
                        Text(euro(p.price), Modifier.weight(w[5]), color = Palette.Text)
                        Box(Modifier.weight(w[6])) { StatusBadge(p.status) }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
    if (showDialog) {
        AddProductDialog(
            state = state,
            onDismiss = { showDialog = false },
            onSave = { p -> vm.addProduct(p); showDialog = false },
        )
    }
}

@Composable
private fun AddProductDialog(state: StockState, onDismiss: () -> Unit, onSave: (Product) -> Unit) {
    var name by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("") }
    var thresholdText by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var buyPriceText by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }

    fun int(s: String) = s.trim().toIntOrNull()
    fun double(s: String) = s.trim().replace(',', '.').toDoubleOrNull()

    val qty = int(qtyText)
    val threshold = int(thresholdText)
    val price = double(priceText)
    val buyPrice = double(buyPriceText)
    val refTaken = ref.isNotBlank() && state.products.any { it.ref.equals(ref.trim(), ignoreCase = true) }
    val valid = name.isNotBlank() && ref.isNotBlank() && !refTaken && category.isNotBlank() &&
        supplier.isNotBlank() && qty != null && qty >= 0 && threshold != null && threshold >= 0 &&
        price != null && price >= 0 && buyPrice != null && buyPrice >= 0

    DialogWindow(onCloseRequest = onDismiss, state = rememberDialogState(width = 560.dp), title = "Nouveau produit") {
        Column(
            Modifier.fillMaxWidth().background(Palette.Surface, RoundedCornerShape(16.dp))
                .border(1.dp, Palette.Border, RoundedCornerShape(16.dp))
                .padding(24.dp).verticalScroll(rememberScrollState()),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Nom")
                    AppTextField(name, { name = it }, "Ex. Article modèle I", Modifier.fillMaxWidth())
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("Référence")
                    AppTextField(ref, { ref = it }, "Ex. C-3021", Modifier.fillMaxWidth())
                }
            }
            if (refTaken) Text("Cette référence existe déjà.", color = Palette.RedFg, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Catégorie")
                    AppTextField(category, { category = it }, "Ex. Catégorie 3", Modifier.fillMaxWidth())
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("Fournisseur")
                    AppTextField(supplier, { supplier = it }, "Ex. Fournisseur 3", Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Quantité en stock")
                    AppTextField(qtyText, { qtyText = it.filter { c -> c.isDigit() } }, "0", Modifier.fillMaxWidth())
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("Seuil d'alerte")
                    AppTextField(thresholdText, { thresholdText = it.filter { c -> c.isDigit() } }, "10", Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Prix d'achat (€)")
                    AppTextField(buyPriceText, { buyPriceText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, "Ex. 7,00", Modifier.fillMaxWidth())
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("Prix de vente (€)")
                    AppTextField(priceText, { priceText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, "Ex. 14,00", Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                OutlineButton("Annuler", onDismiss)
                Spacer(Modifier.width(16.dp))
                PrimaryButton("Créer le produit", {
                    onSave(
                        Product(
                            ref = ref.trim(), name = name.trim(), category = category.trim(),
                            qty = qty!!, threshold = threshold!!, price = price!!, buyPrice = buyPrice!!,
                            supplier = supplier.trim(), colorIndex = state.products.size % Palette.Thumbs.size,
                        ),
                    )
                }, enabled = valid)
            }
        }
    }
}
