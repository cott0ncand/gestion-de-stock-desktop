import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MovementScreen(state: StockState, onSave: (MovementType, String, Int) -> Unit, onCancel: () -> Unit) {
    var type by remember { mutableStateOf(MovementType.ENTRY) }
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Product?>(null) }
    var qtyText by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    // Quantité positive pour entrée/sortie ; l'ajustement accepte aussi un nombre négatif.
    val qty = qtyText.toIntOrNull()
    val validQty = qty != null && qty != 0 && (type == MovementType.ADJUSTMENT || qty > 0)
    val product = selected?.let { s -> state.products.first { it.ref == s.ref } } // toujours à jour
    val after = if (product != null && validQty) (product.qty + type.delta(qty)).coerceAtLeast(0) else null
    val canSave = product != null && validQty

    Column(Modifier.fillMaxSize()) {
        PageTitle("Nouveau mouvement")
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            AppCard(Modifier.weight(2f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MovementType.entries.forEach {
                        OutlineButton(it.label, { type = it }, selected = type == it, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(20.dp))

                FieldLabel("Produit")
                AppTextField(
                    search, { search = it; selected = null },
                    "Rechercher ou scanner un code-barres", Modifier.fillMaxWidth(),
                    onEnter = { // un scan de code-barres envoie la réf. suivie de Entrée
                        selected = state.products.firstOrNull { it.ref.equals(search.trim(), true) }
                            ?: state.products.firstOrNull { it.name.contains(search, true) }
                        selected?.let { search = "${it.name} · ${it.ref}" }
                    },
                )
                if (selected == null && search.isNotBlank()) {
                    state.products.filter {
                        it.name.contains(search, true) || it.ref.contains(search, true)
                    }.take(5).forEach { p ->
                        Text(
                            "${p.name} · ${p.ref}", color = Palette.Text,
                            modifier = Modifier.fillMaxWidth().clickable { selected = p; search = "${p.name} · ${p.ref}"; supplier = p.supplier }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel("Quantité")
                        AppTextField(qtyText, { qtyText = it.filter { c -> c.isDigit() || c == '-' } }, "20")
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel("Fournisseur")
                        AppTextField(supplier, { supplier = it }, "[FOURNISSEUR]")
                    }
                }
                Spacer(Modifier.height(20.dp))
                FieldLabel("Note (facultatif)")
                AppTextField(note, { note = it }, "Ex. livraison du jour")
                Spacer(Modifier.height(24.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    OutlineButton("Annuler", onCancel)
                    Spacer(Modifier.width(16.dp))
                    PrimaryButton("Enregistrer le mouvement", { onSave(type, product!!.ref, qty!!) }, enabled = canSave)
                }
            }

            AppCard(Modifier.weight(1f)) {
                Text("Aperçu", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Palette.Text)
                Spacer(Modifier.height(16.dp))
                if (product == null) {
                    Text("Sélectionnez un produit.", color = Palette.Muted)
                } else {
                    ProductThumb(product.colorIndex, 96.dp)
                    Spacer(Modifier.height(12.dp))
                    Text("${product.name} · ${product.ref}", color = Palette.Muted)
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column {
                            Text("Stock actuel", color = Palette.Muted)
                            Text("${product.qty}", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Palette.Text)
                        }
                        Text("→", fontSize = 22.sp, color = Palette.Muted)
                        Column {
                            Text("Après", color = Palette.Muted)
                            Text(
                                after?.toString() ?: "–", fontSize = 34.sp, fontWeight = FontWeight.Bold,
                                color = when {
                                    after == null -> Palette.Muted
                                    after < product.qty -> Palette.RedFg
                                    else -> Palette.GreenFg
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    StatusBadge((after ?: product.qty).let { a ->
                        when { a <= 0 -> StockStatus.OUT; a < product.threshold -> StockStatus.LOW; else -> StockStatus.IN_STOCK }
                    })
                    Spacer(Modifier.height(12.dp))
                    Text("Seuil d'alerte : ${product.threshold}", color = Palette.Muted)
                }
            }
        }
    }
}
