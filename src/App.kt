import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

sealed class Screen(val title: String, val glyph: String) {
    data object Dashboard : Screen("Tableau de bord", "▦")
    data object Products : Screen("Produits", "⬡")
    data object Movements : Screen("Mouvements", "⇅")
    data object Suppliers : Screen("Fournisseurs", "🚚")
    data object Reports : Screen("Rapports", "▥")
}

private val menu = listOf(Screen.Dashboard, Screen.Products, Screen.Movements, Screen.Suppliers, Screen.Reports)

@Composable
fun App() {
    val vm = remember { StockViewModel() }
    val state by vm.state.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

    Row(Modifier.fillMaxSize().background(Palette.Background)) {
        Sidebar(screen) { screen = it }
        Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 32.dp, vertical = 28.dp)) {
            when (screen) {
                Screen.Dashboard -> DashboardScreen(
                    state,
                    onSearch = { vm.setQuery(it); screen = Screen.Products },
                    onNewMovement = { screen = Screen.Movements },
                )
                Screen.Products -> ProductsScreen(state, vm)
                Screen.Movements -> MovementScreen(
                    state,
                    onSave = { type, ref, qty -> vm.registerMovement(type, ref, qty); screen = Screen.Dashboard },
                    onCancel = { screen = Screen.Dashboard },
                )
                else -> Column {
                    PageTitle(screen.title) // TODO : écrans Fournisseurs et Rapports
                    Spacer(Modifier.height(24.dp))
                    AppCard(Modifier.fillMaxWidth()) {
                        Text("Cet écran sera implémenté prochainement.", color = Palette.Muted, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Sidebar(current: Screen, onSelect: (Screen) -> Unit) {
    Column(Modifier.width(240.dp).fillMaxHeight().background(Palette.Sidebar).padding(12.dp)) {
        Text(
            "[NOM DE LA BOUTIQUE]", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp,
            modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 28.dp),
        )
        menu.forEach { s ->
            val active = s == current
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) Palette.SidebarActive else Color.Transparent)
                    .clickable { onSelect(s) }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(s.glyph, color = Color(0xFFB8C0D0), fontSize = 16.sp, modifier = Modifier.width(30.dp))
                Text(
                    s.title, fontSize = 16.sp,
                    color = if (active) Color.White else Color(0xFFB8C0D0),
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}
