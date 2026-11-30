package com.kubererp.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.kubererp.app.data.model.*
import com.kubererp.app.ui.components.ConfirmDialog
import com.kubererp.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    firmSettings: FirmSettings,
    onUpdateFirmInfo: (String, String, String) -> Unit,
    onSetCashOpening: (Double) -> Unit,
    onExportBackup: suspend () -> BackupData,
    onRestoreBackup: (BackupData) -> Unit,
    onClearAllData: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var firmName by remember(firmSettings.name) { mutableStateOf(firmSettings.name) }
    var firmGstin by remember(firmSettings.gstin) { mutableStateOf(firmSettings.gstin) }
    var firmAddress by remember(firmSettings.address) { mutableStateOf(firmSettings.address) }
    var cashOpening by remember(firmSettings.cashInHandOpening) {
        mutableStateOf(firmSettings.cashInHandOpening.toString())
    }
    var showClearConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val data = onExportBackup()
                    val root = JsonObject().apply {
                        val firmObj = JsonObject().apply {
                            addProperty("name", data.firm.name)
                            addProperty("gstin", data.firm.gstin)
                            addProperty("address", data.firm.address)
                        }
                        add("firm", firmObj)
                        addProperty("nextInvoiceSeq", data.firm.nextInvoiceSeq)
                        addProperty("cashInHandOpening", data.firm.cashInHandOpening)
                        val gson = Gson()
                        add("items", gson.toJsonTree(data.items))
                        add("parties", gson.toJsonTree(data.parties))
                        add("vouchers", gson.toJsonTree(data.vouchers))
                    }
                    val jsonString = GsonBuilder().setPrettyPrinting().create().toJson(root)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonString.toByteArray(Charsets.UTF_8))
                    }
                    Toast.makeText(context, "JSON Backup exported successfully!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val jsonString = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader().readText()
                    } ?: throw IllegalStateException("Unable to read file")

                    val gson = Gson()
                    val root = gson.fromJson(jsonString, JsonObject::class.java)
                    val firmObj = root.getAsJsonObject("firm")
                    val name = firmObj?.get("name")?.asString ?: "ERP Project"
                    val gstin = firmObj?.get("gstin")?.asString ?: "URP"
                    val address = firmObj?.get("address")?.asString ?: "Main Bazaar, Surendranagar, Gujarat"
                    val nextSeq = root.get("nextInvoiceSeq")?.asInt
                        ?: firmObj?.get("nextInvoiceSeq")?.asInt ?: 101
                    val cashOpen = root.get("cashInHandOpening")?.asDouble
                        ?: firmObj?.get("cashInHandOpening")?.asDouble ?: 0.0

                    val itemsType = object : TypeToken<List<StockItem>>() {}.type
                    val partiesType = object : TypeToken<List<Party>>() {}.type
                    val vouchersType = object : TypeToken<List<Voucher>>() {}.type

                    val items: List<StockItem> = gson.fromJson(root.get("items"), itemsType) ?: emptyList()
                    val parties: List<Party> = gson.fromJson(root.get("parties"), partiesType) ?: emptyList()
                    val vouchers: List<Voucher> = gson.fromJson(root.get("vouchers"), vouchersType) ?: emptyList()

                    onRestoreBackup(
                        BackupData(
                            firm = FirmSettings(
                                name = name,
                                gstin = gstin,
                                address = address,
                                nextInvoiceSeq = nextSeq,
                                cashInHandOpening = cashOpen
                            ),
                            items = items,
                            parties = parties,
                            vouchers = vouchers
                        )
                    )
                    Toast.makeText(
                        context,
                        "Restored ${items.size} items, ${parties.size} parties, ${vouchers.size} vouchers!",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Restore failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    if (showClearConfirm) {
        ConfirmDialog(
            title = "Clear All Data (Start Fresh)",
            message = "This will permanently delete all items, parties, and vouchers, and reset settings to defaults. Are you sure?",
            onConfirm = {
                onClearAllData()
                Toast.makeText(context, "All data cleared. Started fresh.", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showClearConfirm = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Settings & JSON Backup/Restore",
            style = MaterialTheme.typography.headlineMedium,
            color = Navy
        )

        // Firm Header Details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Firm Header Details", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Navy)
                OutlinedTextField(
                    value = firmName,
                    onValueChange = { firmName = it },
                    label = { Text("Firm Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = firmGstin,
                    onValueChange = { firmGstin = it },
                    label = { Text("GSTIN") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = firmAddress,
                    onValueChange = { firmAddress = it },
                    label = { Text("Phone & City / Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = cashOpening,
                    onValueChange = { cashOpening = it },
                    label = { Text("Cash in Hand Opening ₹") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Button(
                    onClick = {
                        onUpdateFirmInfo(
                            firmName.trim().ifBlank { "ERP Project" },
                            firmGstin.trim().ifBlank { "URP" },
                            firmAddress.trim()
                        )
                        onSetCashOpening(cashOpening.toDoubleOrNull() ?: 0.0)
                        Toast.makeText(context, "Firm settings saved!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Blue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Save, "Save", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Firm Details")
                }
            }
        }

        // JSON Backup & Restore
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Offline JSON Backup & Restore", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Navy)
                Text(
                    "Export or restore offline JSON backups. Next Invoice Seq: ${firmSettings.nextInvoiceSeq}",
                    fontSize = 12.sp,
                    color = SlateGray
                )

                Button(
                    onClick = {
                        val today = java.time.LocalDate.now().toString()
                        exportLauncher.launch("erp_project_backup_$today.json")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, "Export", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("1. Export JSON Backup")
                }

                Button(
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Upload, "Restore", tint = Navy, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("2. Restore JSON Backup", color = Navy, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                OutlinedButton(
                    onClick = { showClearConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, "Clear", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("3. Clear All Data (Start Fresh)")
                }
            }
        }
    }
}
