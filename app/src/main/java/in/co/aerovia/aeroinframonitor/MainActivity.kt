package in_co.aerovia.aeroinframonitor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.work.*
import java.util.concurrent.TimeUnit
class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Handle permission result if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var ip by remember { mutableStateOf("") }
                var url by remember { mutableStateOf("") }

                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)) {

                    OutlinedTextField(
                        value = ip,
                        onValueChange = { ip = it },
                        label = { Text("Enter IP") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Enter URL") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            requestNotificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            val workRequest = PeriodicWorkRequestBuilder<NetworkMonitorWorker>(15, TimeUnit.MINUTES)
                                .setInputData(workDataOf("IP" to ip, "URL" to url))
                                .build()

                            WorkManager.getInstance(this@MainActivity).enqueueUniquePeriodicWork(
                                "network_monitor",
                                ExistingPeriodicWorkPolicy.REPLACE,
                                workRequest
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start Monitoring")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
