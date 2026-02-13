package com.example.downloadmanagerexample

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.downloadmanagerexample.ui.theme.DownloadManagerExampleTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- BITS PILANI THEME COLORS ---
val BitsBlue = Color(0xFF2B2B88)
val BitsGold = Color(0xFFE99B2D)
val LightGold = Color(0xFFFFF8E1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DownloadManagerExampleTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { HeaderSection() },
                    bottomBar = { FooterSection() }
                ) { innerPadding ->
                    DownloadScreen(paddingValues = innerPadding)
                }
            }
        }
    }
}

@Composable
fun DownloadScreen(paddingValues: PaddingValues) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- STATE VARIABLES ---
    // downloadId: The unique ID returned by Android when we start a download.
    // We use this ID to query status or open the file later.
    var downloadId by remember { mutableLongStateOf(-1L) }

    // Status text to show the user
    var statusMessage by remember { mutableStateOf("Ready to Download") }

    // Progress for the UI indicator (0.0 to 1.0)
    var isDownloading by remember { mutableStateOf(false) }

    // --- DOWNLOAD LOGIC ---
    fun startDownload(url: String) {
        try {
            // 1. Get the DownloadManager System Service
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

            // 2. Create the Request
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("Sample PDF Download")
                .setDescription("Downloading file using Android DownloadManager")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "BitsSample.pdf")
                // Best Practice: Restrict to WiFi if file is huge (Optional)
                .setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI or DownloadManager.Request.NETWORK_MOBILE)

            // 3. Enqueue the download and save the ID
            downloadId = dm.enqueue(request)
            statusMessage = "Download Started..."
            isDownloading = true

        } catch (e: Exception) {
            statusMessage = "Error: ${e.message}"
        }
    }

    // --- OPEN FILE LOGIC ---
    fun openDownloadedFile() {
        if (downloadId == -1L) return

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        // Safe URI access for scoped storage
        val fileUri = dm.getUriForDownloadedFile(downloadId)

        if (fileUri != null) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Essential for security
            }
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "No PDF Viewer App Found", Toast.LENGTH_SHORT).show()
            }
        } else {
            statusMessage = "File not found (Maybe deleted?)"
        }
    }

    // --- STATUS CHECKER (Polling) ---
    // Automatically checks status every 1 second while downloading
    LaunchedEffect(isDownloading, downloadId) {
        while (isDownloading && downloadId != -1L) {
            delay(1000) // Check every 1 second

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val query = DownloadManager.Query().setFilterById(downloadId)
            val cursor = dm.query(query)

            if (cursor.moveToFirst()) {
                val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val status = cursor.getInt(statusIndex)

                when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> {
                        statusMessage = "Download Complete! ✅"
                        isDownloading = false
                    }
                    DownloadManager.STATUS_FAILED -> {
                        val reasonIndex = cursor.getColumnIndex(DownloadManager.COLUMN_REASON)
                        val reason = cursor.getInt(reasonIndex)
                        statusMessage = "Failed. Reason Code: $reason ❌"
                        isDownloading = false
                    }
                    DownloadManager.STATUS_RUNNING -> {
                        statusMessage = "Downloading in progress..."
                    }
                    DownloadManager.STATUS_PAUSED -> {
                        statusMessage = "Download Paused."
                    }
                }
            }
            cursor.close()
        }
    }

    // --- UI LAYOUT ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. CONCEPT CARD
        EducationalCard(
            title = "Concept: Download Manager",
            description = "For large files (PDF, ZIP, Video), we don't use Parsing.\n\n" +
                    "We use the system 'DownloadManager'. It handles background downloading, " +
                    "network fluctuations, and file saving automatically."
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 2. STATUS DISPLAY
        Text(
            text = "Status: $statusMessage",
            style = MaterialTheme.typography.titleMedium,
            color = if (statusMessage.contains("Complete")) Color(0xFF2E7D32) else BitsBlue,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        // 3. ACTION BUTTONS
        if (!isDownloading && !statusMessage.contains("Complete")) {
            Button(
                onClick = {
                    // Using a dummy PDF sample URL
                    startDownload("https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf")
                },
                colors = ButtonDefaults.buttonColors(containerColor = BitsBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Download (Sample PDF)")
            }
        } else if (isDownloading) {
            CircularProgressIndicator(color = BitsGold)
            Text("Download ID: $downloadId", fontSize = 12.sp, color = Color.Gray)
        }

        // 4. OPEN BUTTON (Only visible when done)
        if (statusMessage.contains("Complete")) {
            Button(
                onClick = { openDownloadedFile() },
                colors = ButtonDefaults.buttonColors(containerColor = BitsGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Downloaded File", color = BitsBlue)
            }

            // Reset Button
            TextButton(onClick = {
                statusMessage = "Ready"
                downloadId = -1L
            }) {
                Text("Reset", color = Color.Gray)
            }
        }
    }
}

// --- HELPER COMPOSABLES ---

@Composable
fun EducationalCard(title: String, description: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightGold),
        border = BorderStroke(1.dp, BitsGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = BitsBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, fontWeight = FontWeight.Bold, color = BitsBlue)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(BitsBlue)
            .statusBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("SDPD CS #08", color = BitsGold, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FooterSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(BitsBlue)
            .navigationBarsPadding()
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("WILP BITS PILANI", color = BitsGold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    }
}