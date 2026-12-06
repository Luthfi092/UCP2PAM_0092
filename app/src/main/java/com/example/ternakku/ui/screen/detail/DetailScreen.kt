@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.screen.detail

import androidx.compose.ui.res.dimensionResource
import com.example.ternakku.R
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.AnimalAvatar
import com.example.ternakku.ui.components.CardShape
import com.example.ternakku.ui.components.ErrorView
import com.example.ternakku.ui.components.FieldShape
import com.example.ternakku.ui.components.HeroGradient
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.theme.Charcoal
import com.example.ternakku.ui.theme.Coral
import com.example.ternakku.ui.theme.Emerald
import com.example.ternakku.ui.theme.Night
import com.example.ternakku.ui.theme.Smoke
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.HewanDetailViewModel
import com.example.ternakku.util.AppFormatter

@Composable
fun DetailScreen(
    hewanId: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    viewModel: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val detailState by viewModel.detailState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isDeleting = deleteState is UiState.Loading

    // Dimuat ulang setiap kali layar tampil (termasuk setelah kembali dari Edit)
    LaunchedEffect(hewanId) { viewModel.load(hewanId) }

    LaunchedEffect(deleteState) {
        when (val state = deleteState) {
            is UiState.Success -> {
                Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
                viewModel.resetDeleteState()
                onDeleted()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetDeleteState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Night)
            )
        }
    ) { padding ->
        when (val state = detailState) {
            UiState.Idle, UiState.Loading -> LoadingView(Modifier.padding(padding))

            is UiState.Error -> ErrorView(
                message = state.message,
                onRetry = { viewModel.load(hewanId) },
                modifier = Modifier.padding(padding)
            )

            is UiState.Success -> DetailContent(
                hewan = state.data,
                isDeleting = isDeleting,
                onEdit = { onEdit(hewanId) },
                onDelete = { showDeleteDialog = true },
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (showDeleteDialog) {
        val current = detailState
        val nama = if (current is UiState.Success) current.data.nama ?: "ini" else "ini"
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Charcoal,
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Coral) },
            title = { Text("Hapus data hewan?") },
            text = { Text("\"$nama\" akan dihapus permanen dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete(hewanId)
                }) {
                    Text("Hapus", color = Coral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isDeleting: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.spacing_large))
    ) {
        // Header bergradasi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeroGradient, CardShape)
                .padding(dimensionResource(R.dimen.spacing_xxlarge)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimalAvatar(text = hewan.jenis ?: hewan.nama, size = dimensionResource(R.dimen.avatar_large), highlighted = true)
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_regular)))
            Text(
                text = hewan.nama ?: "-",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = hewan.jenis ?: "-",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_compact)))
            StatusBadge(status = hewan.status)
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_large)))
            Text(
                text = AppFormatter.rupiah(hewan.harga),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Emerald
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_large)))

        // Informasi
        Card(
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Charcoal),
            border = BorderStroke(dimensionResource(R.dimen.border_width), Smoke),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_xlarge), vertical = dimensionResource(R.dimen.spacing_small))) {
                DetailRow("Jenis", hewan.jenis ?: "-")
                HorizontalDivider(color = Smoke)
                DetailRow("Tanggal Lahir", AppFormatter.tanggalIndonesia(hewan.tanggalLahir))
                HorizontalDivider(color = Smoke)
                DetailRow("Harga", AppFormatter.rupiah(hewan.harga))
                HorizontalDivider(color = Smoke)
                DetailRow("ID Katalog", "#${hewan.id ?: "-"}")
            }
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xxlarge)))
        Button(
            onClick = onEdit,
            enabled = !isDeleting,
            shape = FieldShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            Icon(Icons.Default.Edit, contentDescription = null)
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            Text("Edit Data", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
        OutlinedButton(
            onClick = onDelete,
            enabled = !isDeleting,
            shape = FieldShape,
            border = BorderStroke(dimensionResource(R.dimen.border_width), Coral.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Coral),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            if (isDeleting) {
                CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.progress_size)), strokeWidth = dimensionResource(R.dimen.progress_stroke), color = Coral)
            } else {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
                Text("Hapus Data", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spacing_regular)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}
