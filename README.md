Here is the complete `README.md` file for your **Download Manager** project. It explains the concepts clearly for your students.

```markdown
# SDPD CS #08: Android Download Manager 📥

**WILP BITS Pilani** | Mobile Application Development

This Android application demonstrates how to **download large files** (like PDFs, Images, or Videos) efficiently using the Android **DownloadManager** system service.

Unlike the "Parsing" project which handles small text data (JSON), this project focuses on handling heavy files that take time to download.

---

## 🧐 The Core Concept

### Why not use Retrofit?
* [cite_start]**Retrofit & Moshi** are designed for **structured API data** (small text responses like JSON)[cite: 367].
* [cite_start]**DownloadManager** is designed for **large files** (PDFs, ZIPs, Media)[cite: 369].

### Why DownloadManager?
It is a **System Service** that runs in the background. It is superior for large files because:
1.  [cite_start]**Resilience:** It continues downloading even if the app is minimized or closed[cite: 371, 497].
2.  [cite_start]**Network Awareness:** It handles network fluctuations and retries automatically[cite: 496].
3.  **Notifications:** It (optionally) shows a progress notification to the user.

---

## 🛠️ Project Setup

### 1. Dependencies
**Good news!** You do not need any external libraries (like Retrofit or Moshi). `DownloadManager` is built into the Android SDK.

### 2. Permissions (`AndroidManifest.xml`)
We must explicitly ask the Android OS for permission to use the internet.

```xml
<uses-permission android:name="android.permission.INTERNET" />

```

---

## 💻 Code Structure

### Step 1: Starting a Download

We create a `DownloadManager.Request` and "enqueue" it. The system returns a unique **Download ID** which we must save to track progress .

```kotlin
val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
val request = DownloadManager.Request(Uri.parse(url))
    .setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI) // Best practice for large files
    .setTitle("Sample PDF")

// Important: Save this ID!
val downloadId = dm.enqueue(request) 

```

### Step 2: Checking Status (Polling)

We cannot assume the file is downloaded immediately. We must query the system using the `downloadId` to check the status .

**Common Statuses:**

* `STATUS_RUNNING`: Still downloading.
* 
`STATUS_SUCCESSFUL`: Download complete.


* 
`STATUS_FAILED`: Download failed (e.g., lost internet).



### Step 3: Opening the File Safely

We do not use raw file paths (like `/sdcard/Downloads`) because of Android's security (Scoped Storage). Instead, we ask DownloadManager for a **safe URI** .

```kotlin
val fileUri = dm.getUriForDownloadedFile(downloadId)
val intent = Intent(Intent.ACTION_VIEW).apply {
    setDataAndType(fileUri, "application/pdf")
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Grant temporary access
}
startActivity(intent)

```

---

## 🚀 How to Run

1. **Clone** this repository.
2. **Open** in Android Studio.
3. **Sync Gradle** (standard setup).
4. **Run** on an Emulator or Device (ensure it has Internet).
5. Click **"Start Download"**.
6. Watch the Status update from "Running" to "Success".
7. Click **"Open Downloaded File"** to view the PDF.

```

```

## 🚀 Screenshots

<img width="1449" height="873" alt="Screenshot 2026-02-13 at 9 42 53 AM" src="https://github.com/user-attachments/assets/a2e0c0fc-5c27-4bb8-89c4-d4a801700b0a" />

<img width="1464" height="913" alt="Screenshot 2026-02-13 at 9 43 02 AM" src="https://github.com/user-attachments/assets/567cd402-792c-4fdd-87d1-7c8dbc09f962" />

<img width="1453" height="909" alt="Screenshot 2026-02-13 at 9 43 11 AM" src="https://github.com/user-attachments/assets/4f7a9cf6-2ab3-463a-a238-292dc4cc6e75" />



