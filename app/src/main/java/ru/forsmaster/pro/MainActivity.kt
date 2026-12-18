
package ru.forsmaster.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Dark = Color(0xFF151719)
private val CardColor = Color(0xFF24282B)
private val Yellow = Color(0xFFFFC107)
private val White = Color(0xFFF5F5F5)

data class Order(
    val client: String,
    val car: String,
    val price: String,
    val result: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Yellow,
                    background = Dark,
                    surface = CardColor
                )
            ) {
                ForsmasterApp()
            }
        }
    }
}

@Composable
fun ForsmasterApp() {
    var orders by remember { mutableStateOf(listOf<Order>()) }
    var showForm by remember { mutableStateOf(false) }

    val total = orders.sumOf {
        it.price.toDoubleOrNull() ?: 0.0
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Dark
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                "ФОРСМАСТЕР",
                color = Yellow,
                fontSize = 27.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "PRO • ДИАГНОСТИКА ФОРСУНОК",
                color = White,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(25.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("ЗАКАЗЫ", orders.size.toString(), Modifier.weight(1f))
                StatCard("ВЫРУЧКА", "${total.toInt()} ₽", Modifier.weight(1f))
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { showForm = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Yellow,
                    contentColor = Dark
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("НОВЫЙ ЗАКАЗ", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "ИСТОРИЯ ЗАКАЗОВ",
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(Modifier.height(10.dp))

            if (orders.isEmpty()) {
                Text(
                    "Пока нет заказов. Создайте первую запись.",
                    color = Color.LightGray
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(orders) { order ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(CardColor, RoundedCornerShape(14.dp))
                                .padding(16.dp)
                        ) {
                            Text(order.client, color = Yellow, fontWeight = FontWeight.Bold)
                            Text(order.car, color = White)
                            Text("Стоимость: ${order.price} ₽", color = White)
                            Text(order.result, color = Color.LightGray)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        OrderDialog(
            onDismiss = { showForm = false },
            onSave = {
                orders = orders + it
                showForm = false
            }
        )
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(CardColor, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(title, color = Color.LightGray, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        Text(value, color = Yellow, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun OrderDialog(
    onDismiss: () -> Unit,
    onSave: (Order) -> Unit
) {
    var client by remember { mutableStateOf("") }
    var car by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("2000") }
    var result by remember { mutableStateOf("Проверка выполнена") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardColor,
        title = { Text("Новый заказ", color = Yellow) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(client, { client = it }, label = { Text("Клиент") })
                OutlinedTextField(car, { car = it }, label = { Text("Автомобиль") })
                OutlinedTextField(price, { price = it }, label = { Text("Стоимость, ₽") })
                OutlinedTextField(result, { result = it }, label = { Text("Заключение") })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (client.isNotBlank() && car.isNotBlank()) {
                        onSave(Order(client, car, price, result))
                    }
                }
            ) {
                Text("СОХРАНИТЬ", color = Yellow)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ОТМЕНА", color = White)
            }
        }
    )
}
