@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.screen.form

import androidx.compose.ui.res.dimensionResource
import com.example.ternakku.R
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.components.ErrorView
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.components.FieldShape
import com.example.ternakku.ui.components.ternakTextFieldColors
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.HewanFormState
import com.example.ternakku.ui.viewmodel.HewanFormViewModel
import com.example.ternakku.util.AppFormatter

/** Layar Tambah (hewanId = null) dan Edit (hewanId = angka). */
@Composable
fun FormScreen(
    hewanId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: HewanFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val form by viewModel.form.collectAsState()
    val isEdit = hewanId != null
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) { viewModel.init(hewanId) }

    LaunchedEffect(form.isSaved) {
        if (form.isSaved) {
            val message = if (isEdit) "Data hewan berhasil diperbarui" else "Data hewan berhasil ditambahkan"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        val loadError = form.loadError
        when {
            form.isLoadingData -> LoadingView(Modifier.padding(padding))

            loadError != null && hewanId != null -> ErrorView(
                message = loadError,
                onRetry = { viewModel.loadForEdit(hewanId) },
                modifier = Modifier.padding(padding)
            )

            else -> FormContent(
                form = form,
                isEdit = isEdit,
                viewModel = viewModel,
                onOpenDatePicker = { showDatePicker = true },
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = AppFormatter.apiDateToMillis(form.tanggalLahir),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        viewModel.onTanggalChange(AppFormatter.millisToApiDate(it))
                    }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun FormContent(
    form: HewanFormState,
    isEdit: Boolean,
    viewModel: HewanFormViewModel,
    onOpenDatePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.spacing_large))
    ) {
        OutlinedTextField(
            value = form.nama,
            onValueChange = viewModel::onNamaChange,
            label = { Text("Nama Hewan *") },
            placeholder = { Text("Contoh: Sapi Limosin 01") },
            isError = form.namaError != null,
            supportingText = { form.namaError?.let { Text(it) } },
            shape = FieldShape,
            colors = ternakTextFieldColors(),
            singleLine = true,
            enabled = !form.isSubmitting,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))

        OutlinedTextField(
            value = form.jenis,
            onValueChange = viewModel::onJenisChange,
            label = { Text("Jenis Hewan *") },
            placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
            isError = form.jenisError != null,
            supportingText = { form.jenisError?.let { Text(it) } },
            shape = FieldShape,
            colors = ternakTextFieldColors(),
            singleLine = true,
            enabled = !form.isSubmitting,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))

        OutlinedTextField(
            value = form.harga,
            onValueChange = viewModel::onHargaChange,
            label = { Text("Harga *") },
            prefix = { Text("Rp ") },
            isError = form.hargaError != null,
            supportingText = {
                Text(form.hargaError ?: if (form.harga.isNotEmpty()) AppFormatter.rupiah(form.harga.toLongOrNull()) else "")
            },
            shape = FieldShape,
            colors = ternakTextFieldColors(),
            singleLine = true,
            enabled = !form.isSubmitting,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))

        OutlinedTextField(
            value = form.tanggalLahir,
            onValueChange = viewModel::onTanggalChange,
            label = { Text("Tanggal Lahir") },
            placeholder = { Text("YYYY-MM-DD") },
            trailingIcon = {
                IconButton(onClick = onOpenDatePicker, enabled = !form.isSubmitting) {
                    Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                }
            },
            isError = form.tanggalError != null,
            supportingText = { Text(form.tanggalError ?: "Opsional") },
            shape = FieldShape,
            colors = ternakTextFieldColors(),
            singleLine = true,
            enabled = !form.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))

        Text("Status", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
            listOf(StatusHewan.TERSEDIA, StatusHewan.TERJUAL).forEach { status ->
                val selected = form.status == status
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.onStatusChange(status) },
                    enabled = !form.isSubmitting,
                    label = { Text(status.replaceFirstChar { it.uppercase() }) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.icon_small))) }
                    } else {
                        null
                    }
                )
            }
        }

        form.errorMessage?.let {
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xxlarge)))
        Button(
            onClick = viewModel::submit,
            enabled = !form.isSubmitting,
            shape = FieldShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            if (form.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.progress_size)),
                    strokeWidth = dimensionResource(R.dimen.progress_stroke),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan")
            }
        }
    }
}
