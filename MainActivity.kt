package ru.forsmaster.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Graphite = Color(0xFF171A1F)
private val Panel = Color(0xFF242932)
private val Yellow = Color(0xFFFFC107)
private val Muted = Color(0xFF9AA3AF)

data class ServiceOrder(
    val id: Long, val client: String, val phone: String, val car: String,
    val engine: String, val system: String, val price: Int, val complaint: String,
    val conclusion: String, val measurements: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ForsmasterApp() }
    }
}

@Composable
fun ForsmasterApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("forsmaster_orders", 0) }
    var orders by remember {
        mutableStateOf(loadOrders(prefs.getString("orders", "[]") ?: "[]"))
    }
    var page by remember { mutableStateOf("home") }
    var selected by remember { mutableStateOf<ServiceOrder?>(null) }

    fun save(updated: List<ServiceOrder>) {
        orders = updated
        prefs.edit().putString("orders", toJson(updated).toString()).apply()
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Yellow, background = Graphite, surface = Panel,
        onPrimary = Graphite, onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Graphite) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(Panel).padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("ФОРСМАСТЕР", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                        Text("PRO  •  УЧЁТ И ДИАГНОСТИКА", color = Yellow, fontSize = 10.sp, letterSpacing = 1.2.sp)
                    }
                    Text("v1.0", color = Muted, fontSize = 12.sp)
                }
                when (page) {
                    "add" -> AddOrderScreen(
                        onBack = { page = "home" },
                        onSave = { order -> save(listOf(order) + orders); page = "home" }
                    )
                    "detail" -> selected?.let { OrderDetail(it, onBack = { page = "orders" }) }
                    "orders" -> OrdersScreen(orders, onBack = { page = "home" }, onSelect = {
                        selected = it; page = "detail"
                    })
                    else -> HomeScreen(orders, onAdd = { page = "add" }, onOrders = { page = "orders" })
                }
                Spacer(Modifier.weight(1f))
                NavigationBar(containerColor = Panel, contentColor = Yellow) {
                    NavigationBarItem(selected = page == "home", onClick = { page = "home" },
                        icon = { Icon(Icons.Default.Home, null) }, label = { Text("Главная") })
                    NavigationBarItem(selected = page == "orders" || page == "detail", onClick = { page = "orders" },
                        icon = { Icon(Icons.Default.List, null) }, label = { Text("Заказы") })
                    NavigationBarItem(selected = page == "add", onClick = { page = "add" },
                        icon = { Icon(Icons.Default.Add, null) }, label = { Text("Новый заказ") })
                }
            }
        }
    }
}

@Composable
fun HomeScreen(orders: List<ServiceOrder>, onAdd: () -> Unit, onOrders: () -> Unit) {
    val revenue = orders.sumOf { it.price }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Рабочая панель", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Сводка по мастерской", color = Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("ЗАКАЗЫ", orders.size.toString(), Modifier.weight(1f))
            MetricCard("ВЫРУЧКА", "${revenue} ₽", Modifier.weight(1f))
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("БЫСТРОЕ ДЕЙСТВИЕ", color = Yellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Yellow)) {
                    Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp))
                    Text("Создать заказ", color = Graphite, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onOrders, modifier = Modifier.fillMaxWidth()) {
                    Text("Открыть историю заказов")
                }
            }
        }
        Text("ПОСЛЕДНИЕ ЗАКАЗЫ", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (orders.isEmpty()) Text("Пока нет заказов. Создай первый — данные сохранятся на телефоне.", color = Muted)
        orders.take(3).forEach { OrderCard(it, {}) }
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Yellow, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OrdersScreen(orders: List<ServiceOrder>, onBack: () -> Unit, onSelect: (ServiceOrder) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Yellow) }
            Text("История заказов", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        if (orders.isEmpty()) Text("Заказов пока нет", color = Muted)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(orders) { order -> OrderCard(order) { onSelect(order) } }
        }
    }
}

@Composable
fun OrderCard(order: ServiceOrder, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(order.car, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${order.client}  •  ${order.system}", color = Muted, fontSize = 12.sp)
            }
            Text("${order.price} ₽", color = Yellow, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AddOrderScreen(onBack: () -> Unit, onSave: (ServiceOrder) -> Unit) {
    var client by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var car by remember { mutableStateOf("") }
    var engine by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var complaint by remember { mutableStateOf("") }
    var conclusion by remember { mutableStateOf("Требуется диагностика") }
    var system by remember { mutableStateOf("MPI") }
    var measurements by remember { mutableStateOf("") }
    val scroll = androidx.compose.foundation.rememberScrollState()
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp).verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Yellow) }
            Text("Новый заказ", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Field("Клиент", client, { client = it })
        Field("Телефон", phone, { phone = it }, KeyboardType.Phone)
        Field("Автомобиль", car, { car = it })
        Field("Двигатель / объём", engine, { engine = it })
        Text("ТИП СИСТЕМЫ", color = Muted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("MPI", "GDI").forEach { type ->
                FilterChip(selected = system == type, onClick = { system = type }, label = { Text(type) })
            }
        }
        Field("Стоимость, ₽", price, { price = it }, KeyboardType.Number)
        Field("Жалоба клиента", complaint, { complaint = it })
        Field("Заключение мастера", conclusion, { conclusion = it })
        Field("Замеры / результаты проверки", measurements, { measurements = it })
        Button(
            onClick = {
                if (client.isNotBlank() && car.isNotBlank()) {
                    onSave(ServiceOrder(System.currentTimeMillis(), client, phone, car, engine, system,
                        price.toIntOrNull() ?: 0, complaint, conclusion, measurements))
                }
            },
            enabled = client.isNotBlank() && car.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow)
        ) { Text("Сохранить заказ", color = Graphite, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value, onChange, modifier = Modifier.fillMaxWidth(), label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboard), singleLine = keyboard != KeyboardType.Text,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Yellow, focusedLabelColor = Yellow,
            unfocusedBorderColor = Color(0xFF515966), focusedTextColor = Color.White,
            unfocusedTextColor = Color.White, cursorColor = Yellow
        ))
}

@Composable
fun OrderDetail(order: ServiceOrder, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Yellow) }
            Text("Карточка заказа", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(order.car, color = Yellow, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        DetailLine("Клиент", order.client)
        DetailLine("Телефон", order.phone)
        DetailLine("Двигатель", order.engine)
        DetailLine("Система", order.system)
        DetailLine("Стоимость", "${order.price} ₽")
        DetailLine("Жалоба", order.complaint)
        DetailLine("Заключение", order.conclusion)
        DetailLine("Замеры", order.measurements)
        Text("Данные хранятся локально на этом телефоне.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun DetailLine(label: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.fillMaxWidth().padding(13.dp)) {
            Text(label.uppercase(), color = Muted, fontSize = 10.sp)
            Text(value.ifBlank { "—" }, color = Color.White)
        }
    }
}

fun toJson(orders: List<ServiceOrder>): JSONArray = JSONArray().apply {
    orders.forEach { o ->
        put(JSONObject().apply {
            put("id", o.id); put("client", o.client); put("phone", o.phone); put("car", o.car)
            put("engine", o.engine); put("system", o.system); put("price", o.price)
            put("complaint", o.complaint); put("conclusion", o.conclusion); put("measurements", o.measurements)
        })
    }
}
fun loadOrders(raw: String): List<ServiceOrder> = try {
    val a = JSONArray(raw)
    (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        ServiceOrder(o.optLong("id"), o.optString("client"), o.optString("phone"), o.optString("car"),
            o.optString("engine"), o.optString("system", "MPI"), o.optInt("price"),
            o.optString("complaint"), o.optString("conclusion"), o.optString("measurements"))
    }
} catch (_: Exception) { emptyList() }
