import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(state: StockState, onSearch: (String) -> Unit, onNewMovement: () -> Unit) {
    var search by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PageTitle("Tableau de bord")
            Spacer(Modifier.weight(1f))
            AppTextField(search, { search = it }, "Rechercher un produit ou une réf.",
                Modifier.width(360.dp), onEnter = { onSearch(search) })
            Spacer(Modifier.width(16.dp))
            PrimaryButton("Nouveau mouvement", onNewMovement)
        }
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Kpi("Valeur du stock", euro0(state.stockValue), "Prix d'achat", Modifier.weight(1f))
            Kpi("Références", "${state.products.size}", "actives", Modifier.weight(1f))
            Kpi("Stock bas", "${state.lowCount}", "sous le seuil", Modifier.weight(1f))
            Kpi("Ruptures", "${state.outCount}", "à réapprovisionner", Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))

        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AppCard(Modifier.weight(1.4f).fillMaxHeight()) {
                SectionTitle("Stock bas et ruptures")
                val w = listOf(1f, 3f, .6f, .7f, 1.3f)
                HeaderRow(w, listOf("Réf.", "Produit", "Qté", "Seuil", "Statut"))
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    state.alerts.forEach { p ->
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(p.ref, Modifier.weight(w[0]), color = Palette.Text)
                            Row(Modifier.weight(w[1]), verticalAlignment = Alignment.CenterVertically) {
                                ProductThumb(p.colorIndex)
                                Text(p.name, Modifier.padding(start = 12.dp), fontWeight = FontWeight.Bold, color = Palette.Text)
                            }
                            Text("${p.qty}", Modifier.weight(w[2]), color = Palette.Text)
                            Text("${p.threshold}", Modifier.weight(w[3]), color = Palette.Text)
                            Box(Modifier.weight(w[4])) { StatusBadge(p.status) }
                        }
                        HorizontalDivider()
                    }
                }
            }
            AppCard(Modifier.weight(1f).fillMaxHeight()) {
                SectionTitle("Derniers mouvements")
                val w = listOf(1.4f, 1f, .7f, 1f)
                HeaderRow(w, listOf("Type", "Réf.", "Qté", "Quand"))
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    state.movements.take(10).forEach { m ->
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(w[0])) { MovementBadge(m.type) }
                            Text(m.ref, Modifier.weight(w[1]), color = Palette.Text)
                            Text(signed(m.delta), Modifier.weight(w[2]), fontWeight = FontWeight.Bold, color = Palette.Text)
                            Text(m.whenLabel, Modifier.weight(w[3]), color = Palette.Muted)
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(t: String) =
    Text(t, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Palette.Text, modifier = Modifier.padding(bottom = 12.dp))

@Composable
private fun Kpi(label: String, value: String, sub: String, modifier: Modifier) =
    AppCard(modifier) {
        Text(label, color = Palette.Muted, fontSize = 15.sp)
        Text(value, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Palette.Text, modifier = Modifier.padding(vertical = 6.dp))
        Text(sub, color = Palette.Muted, fontSize = 15.sp)
    }
