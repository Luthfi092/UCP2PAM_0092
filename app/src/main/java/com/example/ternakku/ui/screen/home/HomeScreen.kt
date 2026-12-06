@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.screen.home

import androidx.compose.ui.res.dimensionResource
import com.example.ternakku.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.components.AnimalAvatar
import com.example.ternakku.ui.components.CardShape
import com.example.ternakku.ui.components.EmptyView
import com.example.ternakku.ui.components.ErrorView
import com.example.ternakku.ui.components.FieldShape
import com.example.ternakku.ui.components.HeroGradient
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.theme.Charcoal
import com.example.ternakku.ui.theme.Coral
import com.example.ternakku.ui.theme.Emerald
import com.example.ternakku.ui.theme.Graphite
import com.example.ternakku.ui.theme.Night
import com.example.ternakku.ui.theme.OnEmerald
import com.example.ternakku.ui.theme.Smoke
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.HewanListViewModel
import com.example.ternakku.util.AppFormatter

@Composable
fun HomeScreen(
    username: String?,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: HewanListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val listState by viewModel.listState.collectAsState()
    val query by viewModel.query.collectAsState()
    val filtered by viewModel.filteredHewan.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Dipanggil setiap kali layar ini tampil (termasuk setelah kembali dari form/detail)
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Halo, ${username ?: "Peternak"} 👋",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("Ternak")
                                withStyle(SpanStyle(color = Emerald)) { append("KU") }
                            },
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.loadHewan() },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Graphite)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                    Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
                    IconButton(
                        onClick = { showLogoutDialog = true },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Graphite)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Keluar", tint = Coral)
                    }
                    Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Night)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                containerColor = Emerald,
                contentColor = OnEmerald,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Hewan", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = listState) {
                UiState.Idle, UiState.Loading -> LoadingView()

                is UiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = { viewModel.loadHewan() }
                )

                is UiState.Success -> {
                    SummaryCard(all = state.data)

                    OutlinedTextField(
                        value = query,
                        onValueChange = viewModel::onQueryChange,
                        placeholder = { Text("Cari nama, jenis, atau status") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                                }
                            }
                        },
                        singleLine = true,
                        shape = FieldShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Emerald,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Charcoal,
                            unfocusedContainerColor = Charcoal,
                            focusedLeadingIconColor = Emerald,
                            cursorColor = Emerald
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensionResource(R.dimen.spacing_large), vertical = dimensionResource(R.dimen.spacing_medium))
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensionResource(R.dimen.spacing_xlarge), vertical = dimensionResource(R.dimen.spacing_tiny)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (query.isBlank()) "Katalog Ternak" else "Hasil Pencarian",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${filtered.size} hewan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (filtered.isEmpty()) {
                        EmptyView(
                            message = if (query.isBlank()) {
                                "Belum ada data hewan.\nTekan \"Tambah Hewan\" untuk menambahkan."
                            } else {
                                "Tidak ada hewan yang cocok dengan \"$query\""
                            }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = dimensionResource(R.dimen.spacing_large), end = dimensionResource(R.dimen.spacing_large), top = dimensionResource(R.dimen.spacing_small), bottom = dimensionResource(R.dimen.list_bottom_padding)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_compact))
                        ) {
                            items(filtered, key = { it.id ?: it.hashCode() }) { hewan ->
                                HewanCard(hewan = hewan, onClick = { hewan.id?.let(onItemClick) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Charcoal,
            title = { Text("Keluar dari akun?") },
            text = { Text("Kamu perlu login lagi untuk mengakses katalog ternak.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Keluar", color = Coral, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            }
        )
    }
}

/** Kartu ringkasan bergradasi: total, tersedia, dan terjual. */
@Composable
private fun SummaryCard(all: List<Hewan>) {
    val tersedia = all.count { it.status == StatusHewan.TERSEDIA }
    val terjual = all.count { it.status == StatusHewan.TERJUAL }
    val nilaiTersedia = all.filter { it.status == StatusHewan.TERSEDIA }.sumOf { it.harga ?: 0L }

    Box(
        modifier = Modifier
            .padding(horizontal = dimensionResource(R.dimen.spacing_large))
            .fillMaxWidth()
            .background(HeroGradient, CardShape)
            .padding(dimensionResource(R.dimen.spacing_xlarge))
    ) {
        Column {
            Text(
                text = "Total Ternak",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = all.size.toString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Nilai stok tersedia ${AppFormatter.rupiah(nilaiTersedia)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_large)))
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_compact))) {
                StatChip(label = "Tersedia", value = tersedia, color = Emerald, modifier = Modifier.weight(1f))
                StatChip(label = "Terjual", value = terjual, color = Coral, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Night.copy(alpha = 0.55f), FieldShape)
            .padding(horizontal = dimensionResource(R.dimen.spacing_regular), vertical = dimensionResource(R.dimen.spacing_compact)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.spacing_small))
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(text = value.toString(), fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = Charcoal),
        border = BorderStroke(dimensionResource(R.dimen.border_width), Smoke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_regular)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimalAvatar(text = hewan.jenis ?: hewan.nama)
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_regular)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama ?: "-",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = hewan.jenis ?: "-",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xsmall)))
                Text(
                    text = AppFormatter.rupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Emerald
                )
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            StatusBadge(status = hewan.status)
        }
    }
}
