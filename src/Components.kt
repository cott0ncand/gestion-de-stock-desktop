import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

object Palette {
    val Sidebar = Color(0xFF161F33)
    val SidebarActive = Color(0xFF243350)
    val Background = Color(0xFFF4F5F7)
    val Surface = Color.White
    val Border = Color(0xFFE3E6EB)
    val Text = Color(0xFF161F33)
    val Muted = Color(0xFF5B6475)
    val Green = Color(0xFF0F7F65)
    val GreenBg = Color(0xFFDDF5E7)
    val GreenFg = Color(0xFF0B7A43)
    val AmberBg = Color(0xFFFDEFC6)
    val AmberFg = Color(0xFF8A4B08)
    val RedBg = Color(0xFFFCE1E1)
    val RedFg = Color(0xFFB42318)
    val Thumbs = listOf(
        Color(0xFFF5DCCB), Color(0xFFCFE2F0), Color(0xFFD7E8CF),
        Color(0xFFEBD3E6), Color(0xFFF5E5B5), Color(0xFFCFE6DF),
    )
}

fun euro(v: Double) = String.format(Locale.FRANCE, "%,.2f €", v)
fun euro0(v: Double) = String.format(Locale.FRANCE, "%,.0f €", v)
fun signed(v: Int) = if (v > 0) "+$v" else if (v < 0) "−${-v}" else "0"

@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.background(Palette.Surface, shape).border(1.dp, Palette.Border, shape).padding(20.dp),
        content = content,
    )
}

@Composable
fun PageTitle(text: String) =
    Text(text, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Palette.Text)

@Composable
fun Badge(text: String, bg: Color, fg: Color) =
    Text(
        text, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.background(bg, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp),
    )

@Composable
fun StatusBadge(s: StockStatus) = when (s) {
    StockStatus.IN_STOCK -> Badge(s.label, Palette.GreenBg, Palette.GreenFg)
    StockStatus.LOW -> Badge(s.label, Palette.AmberBg, Palette.AmberFg)
    StockStatus.OUT -> Badge(s.label, Palette.RedBg, Palette.RedFg)
}

@Composable
fun MovementBadge(t: MovementType) = when (t) {
    MovementType.ENTRY -> Badge(t.label, Palette.GreenBg, Palette.GreenFg)
    MovementType.EXIT -> Badge(t.label, Palette.RedBg, Palette.RedFg)
    MovementType.ADJUSTMENT -> Badge(t.label, Palette.AmberBg, Palette.AmberFg)
}

@Composable
fun ProductThumb(colorIndex: Int, size: Dp = 40.dp) =
    Box(
        Modifier.size(size).background(Palette.Thumbs[colorIndex % Palette.Thumbs.size], RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) { Text("▣", color = Palette.Muted, fontSize = (size.value * 0.45f).sp) }

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) =
    Box(
        Modifier.clip(RoundedCornerShape(10.dp))
            .background(if (enabled) Palette.Green else Palette.Green.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }

/** Bouton contour ; `selected` = version pleine sombre (onglets / filtres). */
@Composable
fun OutlineButton(text: String, onClick: () -> Unit, selected: Boolean = false, modifier: Modifier = Modifier, pill: Boolean = false) {
    val shape = RoundedCornerShape(if (pill) 50.dp else 10.dp)
    Box(
        modifier.clip(shape)
            .background(if (selected) Palette.Sidebar else Palette.Surface, shape)
            .border(1.dp, if (selected) Palette.Sidebar else Palette.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) Color.White else Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun AppTextField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onEnter: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(10.dp)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(color = Palette.Text, fontSize = 15.sp),
        cursorBrush = SolidColor(Palette.Text),
        modifier = modifier.onKeyEvent {
            if (onEnter != null && it.key == Key.Enter && it.type == KeyEventType.KeyUp) { onEnter(); true } else false
        },
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxWidth().background(Palette.Surface, shape)
                    .border(1.dp, Palette.Border, shape).padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                if (value.isEmpty()) Text(placeholder, color = Palette.Muted, fontSize = 15.sp)
                inner()
            }
        },
    )
}

@Composable
fun FieldLabel(text: String) =
    Text(text, color = Palette.Muted, fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp))

// ---- Tableaux ----

@Composable
fun HeaderRow(weights: List<Float>, labels: List<String>) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
        labels.forEachIndexed { i, l ->
            Text(l, Modifier.weight(weights[i]), color = Palette.Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
    HorizontalDivider()
}

@Composable
fun HorizontalDivider() = Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Border))
