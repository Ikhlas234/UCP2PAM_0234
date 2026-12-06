package com.ikhlas.ternakku.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikhlas.ternakku.R
import com.ikhlas.ternakku.uicontroller.route.DestinasiEntry
import com.ikhlas.ternakku.uicontroller.viewmodel.DetailHewan
import com.ikhlas.ternakku.uicontroller.viewmodel.EntryViewModel
import com.ikhlas.ternakku.uicontroller.viewmodel.PenyediaViewModel
import com.ikhlas.ternakku.uicontroller.viewmodel.STATUS_TERJUAL
import com.ikhlas.ternakku.uicontroller.viewmodel.STATUS_TERSEDIA
import com.ikhlas.ternakku.uicontroller.viewmodel.UIStateHewan
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    // Kembali ke Home hanya jika data berhasil tersimpan
                    if (viewModel.addHewan()) navigateBack()
                }
            },
            pesanError = viewModel.pesanError,
            sedangMenyimpan = viewModel.sedangMenyimpan,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

// Dipakai juga oleh halaman Edit
@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    sedangMenyimpan: Boolean = false
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(id = R.dimen.padding_medium))
    ) {
        FormHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            enabled = !sedangMenyimpan,
            modifier = Modifier.fillMaxWidth()
        )
        if (pesanError != null) {
            Text(
                text = pesanError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid && !sedangMenyimpan,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sedangMenyimpan) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.btn_submit))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    var tampilkanKalender by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text(stringResource(R.string.jenis)) },
            placeholder = { Text(stringResource(R.string.contoh_jenis)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        // Tanggal lahir dipilih lewat kalender agar formatnya selalu yyyy-MM-dd
        OutlinedTextField(
            value = formatTanggal(detailHewan.tanggalLahir).orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.tanggal_lahir)) },
            trailingIcon = {
                Row {
                    if (detailHewan.tanggalLahir.isNotBlank()) {
                        IconButton(
                            onClick = { onValueChange(detailHewan.copy(tanggalLahir = "")) },
                            enabled = enabled
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.hapus_tanggal))
                        }
                    }
                    IconButton(onClick = { tampilkanKalender = true }, enabled = enabled) {
                        Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.pilih_tanggal))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detailHewan.harga,
            // Hanya angka yang diterima
            onValueChange = { onValueChange(detailHewan.copy(harga = it.filter { c -> c.isDigit() })) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text(stringResource(R.string.harga)) },
            prefix = { Text("Rp ") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        Text(
            text = stringResource(R.string.status),
            style = MaterialTheme.typography.titleSmall
        )
        Row(modifier = Modifier.selectableGroup()) {
            PilihanStatus(
                label = stringResource(R.string.tersedia),
                dipilih = detailHewan.status == STATUS_TERSEDIA,
                onClick = { onValueChange(detailHewan.copy(status = STATUS_TERSEDIA)) },
                enabled = enabled
            )
            PilihanStatus(
                label = stringResource(R.string.terjual),
                dipilih = detailHewan.status == STATUS_TERJUAL,
                onClick = { onValueChange(detailHewan.copy(status = STATUS_TERJUAL)) },
                enabled = enabled
            )
        }
        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                modifier = Modifier.padding(start = dimensionResource(id = R.dimen.padding_medium))
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_medium)),
            thickness = 1.dp,
            color = DividerDefaults.color
        )
    }

    if (tampilkanKalender) {
        val stateKalender = rememberDatePickerState(
            initialSelectedDateMillis = keMillis(detailHewan.tanggalLahir)
        )
        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(onClick = {
                    stateKalender.selectedDateMillis?.let {
                        onValueChange(detailHewan.copy(tanggalLahir = dariMillis(it)))
                    }
                    tampilkanKalender = false
                }) {
                    Text(stringResource(R.string.pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        ) {
            DatePicker(state = stateKalender)
        }
    }
}

@Composable
fun PilihanStatus(
    label: String,
    dipilih: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .selectable(selected = dipilih, onClick = onClick, enabled = enabled, role = Role.RadioButton)
            .padding(end = dimensionResource(id = R.dimen.padding_large))
    ) {
        RadioButton(selected = dipilih, onClick = null, enabled = enabled)
        Text(text = label, modifier = Modifier.padding(start = 4.dp))
    }
}

// Milidetik dari kalender -> "yyyy-MM-dd"
private fun dariMillis(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

// "yyyy-MM-dd" -> milidetik untuk kalender
private fun keMillis(tanggal: String): Long? = try {
    LocalDate.parse(tanggal).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
} catch (e: Exception) {
    null
}
