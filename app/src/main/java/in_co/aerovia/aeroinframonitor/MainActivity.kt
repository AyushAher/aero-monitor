package in_co.aerovia.aeroinframonitor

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
import androidx.lifecycle.lifecycleScope
import in_co.aerovia.aeroinframonitor.entity.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var dao: MonitorDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        dao = db.monitorDao()

        setContent {
            MaterialTheme {
                MonitorTable()
            }
        }
    }

    @Composable
    fun MonitorTable() {
        var entries by remember { mutableStateOf(listOf<MonitorEntry>()) }
        var ip by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }

        val dao = AppDatabase.getDatabase(this).monitorDao()
        val scope = rememberCoroutineScope()

        // Observe database entries
        LaunchedEffect(Unit) {
            dao.getAllEntries().collect { entries = it }
        }

        Column(modifier = Modifier.padding(16.dp)) {

            // --- Form to add new entry ---
            OutlinedTextField(
                value = ip,
                onValueChange = { ip = it },
                label = { Text("IP Address") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("URL") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (ip.isNotBlank() && url.isNotBlank()) {
                        scope.launch {
                            dao.insert(MonitorEntry(ip = ip, url = url))
                            ip = ""
                            url = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Entry")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Table showing all entries ---
            LazyColumn {
                items(entries) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("IP: ${entry.ip}")
                            Text("URL: ${entry.url}")
                            Text("Status: ${entry.status}")
                        }
                        Button(onClick = {
                            scope.launch { dao.delete(entry) }
                        }) {
                            Text("Delete")
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}