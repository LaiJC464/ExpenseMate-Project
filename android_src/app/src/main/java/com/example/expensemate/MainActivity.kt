package com.example.expensemate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expensemate.ui.theme.ExpenseMateTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Expense(
    val id: Long,
    val description: String,
    val amount: Double,
    val category: String,
    val date: String
)

const val API_URL = "http://10.0.2.2:3000/api/expenses"

suspend fun getExpenses(): List<Expense> = withContext(Dispatchers.IO) {
    val connection = URL(API_URL).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        val responseCode = connection.responseCode

        val response = if (responseCode in 200..299) {
            connection.inputStream.bufferedReader().use { it.readText() }
        } else {
            connection.errorStream?.bufferedReader()?.use { it.readText() }
                ?: "HTTP error $responseCode"
        }

        if (responseCode !in 200..299) {
            throw Exception("HTTP $responseCode: $response")
        }

        val json = JSONObject(response)
        val array = json.getJSONArray("expenses")
        val result = mutableListOf<Expense>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            result.add(
                Expense(
                    id = item.getLong("id"),
                    description = item.getString("description"),
                    amount = item.getDouble("amount"),
                    category = item.getString("category"),
                    date = item.getString("date")
                )
            )
        }

        result
    } finally {
        connection.disconnect()
    }
}

suspend fun addExpense(
    description: String,
    amount: Double,
    category: String,
    date: String
) = withContext(Dispatchers.IO) {
    val connection = URL(API_URL).openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true

        val json = JSONObject().apply {
            put("description", description)
            put("amount", amount)
            put("category", category)
            put("date", date)
        }

        connection.outputStream.use {
            it.write(json.toString().toByteArray())
        }

        val responseCode = connection.responseCode

        val response = if (responseCode in 200..299) {
            connection.inputStream.bufferedReader().use { it.readText() }
        } else {
            connection.errorStream?.bufferedReader()?.use { it.readText() }
                ?: "HTTP error $responseCode"
        }

        if (responseCode !in 200..299) {
            throw Exception("HTTP $responseCode: $response")
        }

        JSONObject(response).getBoolean("success")
    } finally {
        connection.disconnect()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ExpenseMateTheme {
                ExpenseMateApp()
            }
        }
    }
}

@Composable
fun ExpenseMateApp() {
    val expenses = remember { mutableStateListOf<Expense>() }
    val scope = rememberCoroutineScope()

    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var date by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        )
    }

    var budget by remember { mutableStateOf("10000") }
    var message by remember { mutableStateOf("Connecting to server...") }
    var loading by remember { mutableStateOf(false) }

    val total = expenses.sumOf { it.amount }
    val budgetValue = budget.toDoubleOrNull() ?: 0.0

    fun refreshExpenses() {
        scope.launch {
            loading = true

            try {
                val result = getExpenses()
                expenses.clear()
                expenses.addAll(result)
                message = "Connected to ExpenseMate server"
            } catch (e: Exception) {
                message = "Error: ${e.javaClass.simpleName}: ${e.message}"
            }

            loading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshExpenses()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "ExpenseMate",
            style = MaterialTheme.typography.headlineLarge
        )

        Text("Personal Expense Tracker")

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Total Spending",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "NT$${"%,.0f".format(total)}",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text("Number of expenses: ${expenses.size}")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = budget,
            onValueChange = { budget = it },
            label = { Text("Monthly Budget (NT$)") },
            modifier = Modifier.fillMaxWidth()
        )

        if (budgetValue > 0 && total >= budgetValue) {
            Text(
                text = "Warning: You have reached or exceeded your budget!",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Add New Expense",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount (NT$)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category (Food, Shopping, etc.)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val expenseAmount = amount.toDoubleOrNull()

                if (
                    description.isBlank() ||
                    expenseAmount == null ||
                    expenseAmount <= 0 ||
                    category.isBlank() ||
                    date.isBlank()
                ) {
                    message = "Please enter valid expense details."
                } else {
                    scope.launch {
                        try {
                            addExpense(
                                description.trim(),
                                expenseAmount,
                                category.trim(),
                                date.trim()
                            )

                            description = ""
                            amount = ""
                            message = "Expense added successfully!"
                            refreshExpenses()
                        } catch (e: Exception) {
                            message = "Error: ${e.javaClass.simpleName}: ${e.message}"
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Expense")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Expense History",
                style = MaterialTheme.typography.titleLarge
            )

            TextButton(onClick = { refreshExpenses() }) {
                Text("Refresh")
            }
        }

        if (loading) {
            CircularProgressIndicator()
        }

        LazyColumn {
            items(expenses) { expense ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            expense.description,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("NT$${expense.amount}")
                        Text("${expense.category} | ${expense.date}")
                    }
                }
            }
        }
    }
}