package com.example.myapplication.ui.location

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.data.location.DeviceLocation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocationScreen(
    viewModel: LocationViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val coarseGranted =
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val fineGranted =
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (coarseGranted || fineGranted) {
            viewModel.refreshLocation()
        } else {
            viewModel.onPermissionDenied()
        }
    }

    val requestLocation: () -> Unit = {
        if (hasLocationPermission(context)) {
            viewModel.refreshLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    val openAppSettings: () -> Unit = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Lokasi", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Ambil satu lokasi terkini dengan izin foreground.",
            style = MaterialTheme.typography.bodyMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (val state = uiState) {
                    LocationUiState.Idle -> {
                        Text(
                            "Lokasi belum diminta",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Tekan tombol Ambil Lokasi Saya. Dialog izin akan muncul jika izin belum diberikan.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    LocationUiState.Loading -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Mengambil lokasi...")
                        }
                    }

                    is LocationUiState.Success -> {
                        LocationSuccessContent(state.location)
                    }

                    LocationUiState.PermissionDenied -> {
                        Text(
                            "Izin lokasi ditolak",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Aplikasi tidak dapat membaca lokasi tanpa izin. Tekan Minta Izin Lagi untuk mencoba kembali.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = requestLocation) {
                            Text("Minta Izin Lagi")
                        }
                        OutlinedButton(onClick = openAppSettings) {
                            Text("Buka Pengaturan Izin")
                        }
                    }

                    is LocationUiState.Error -> {
                        Text(
                            "Lokasi tidak tersedia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            state.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = requestLocation) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }
        }

        val isSuccess = uiState is LocationUiState.Success
        Button(
            onClick = requestLocation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSuccess) "Perbarui Lokasi" else "Ambil Lokasi Saya")
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }
    }
}

@Composable
private fun LocationSuccessContent(location: DeviceLocation) {
    val accessLabel = if (location.isPrecise) "Precise" else "Approximate"
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = "Jenis akses: $accessLabel",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }

    Text(
        text = "Latitude: ${formatCoordinate(location.latitude)}",
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = "Longitude: ${formatCoordinate(location.longitude)}",
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = "Accuracy: ${formatAccuracy(location.accuracy)}",
        style = MaterialTheme.typography.bodyLarge
    )

    val timeFormatter = remember {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    }
    Text(
        text = "Terakhir diperbarui: ${timeFormatter.format(Date(location.timestamp))}",
        style = MaterialTheme.typography.bodyMedium
    )
}

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

private fun formatCoordinate(value: Double): String =
    "%.6f".format(Locale.US, value)

private fun formatAccuracy(accuracy: Float?): String =
    accuracy?.let { "±%.1f m".format(Locale.US, it) } ?: "Tidak tersedia"
