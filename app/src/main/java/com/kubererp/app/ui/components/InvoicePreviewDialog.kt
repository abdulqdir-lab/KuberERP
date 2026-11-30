package com.kubererp.app.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kubererp.app.data.model.*
import com.kubererp.app.ui.theme.*
import com.kubererp.app.util.Formatters
import java.io.FileOutputStream

@Composable
fun InvoicePreviewDialog(
    voucher: Voucher,
    party: Party?,
    firm: FirmSettings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isPurchase = voucher.type == VoucherType.PURCHASE
    val title = when (voucher.type) {
        VoucherType.PURCHASE -> "PURCHASE INWARD BILL"
        VoucherType.RECEIPT -> "RECEIPT VOUCHER (JAMA)"
        VoucherType.PAYMENT -> "PAYMENT VOUCHER"
        else -> "TAX INVOICE"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Navy)
                    TextButton(onClick = onDismiss) { Text("Close") }
                }

                // Scrollable Invoice Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .border(1.dp, SlateGray)
                        .padding(10.dp)
                ) {
                    Text(
                        firm.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Navy,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        firm.address,
                        fontSize = 11.sp,
                        color = SlateGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "GSTIN: ${firm.gstin}",
                        fontSize = 11.sp,
                        color = SlateGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Bill No: ${voucher.vchNo}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Date: ${voucher.date}", fontSize = 11.sp)
                            Text("Mode: ${voucher.payMode}", fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (isPurchase) "Supplier:" else "Billed To:", fontSize = 10.sp, color = SlateGray)
                            Text(voucher.partyName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (party != null) {
                                Text("GSTIN: ${party.gstin} | ${party.city}", fontSize = 10.sp, color = SlateGray)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    if (voucher.lines.isNotEmpty()) {
                        // Table Header
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text("#", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.width(18.dp))
                            Text("Item", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1.8f))
                            Text("HSN", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.7f))
                            Text("Qty", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.6f), textAlign = TextAlign.End)
                            Text("Rate", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                            Text("GST", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.6f), textAlign = TextAlign.End)
                            Text("Net", fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                        HorizontalDivider()

                        voucher.lines.forEachIndexed { idx, line ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Text("${idx + 1}", fontSize = 10.sp, modifier = Modifier.width(18.dp))
                                Text("${line.name} (${line.unit})", fontSize = 10.sp, modifier = Modifier.weight(1.8f))
                                Text(line.hsn, fontSize = 10.sp, modifier = Modifier.weight(0.7f))
                                Text(
                                    line.qty.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() },
                                    fontSize = 10.sp,
                                    modifier = Modifier.weight(0.6f),
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    Formatters.formatAmount(line.rate),
                                    fontSize = 10.sp,
                                    modifier = Modifier.weight(0.8f),
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    "${line.gst}%",
                                    fontSize = 10.sp,
                                    modifier = Modifier.weight(0.6f),
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    Formatters.formatAmount(line.netAmt),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.End
                                )
                            }
                            HorizontalDivider(color = LightGray)
                        }
                    } else if (voucher.note.isNotBlank()) {
                        Text("Note: ${voucher.note}", fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Taxable Value:", fontSize = 12.sp)
                        Text(Formatters.formatIndianCurrency(voucher.taxable), fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total GST:", fontSize = 12.sp)
                        Text(Formatters.formatIndianCurrency(voucher.gstTotal), fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Round Off:", fontSize = 12.sp)
                        Text(Formatters.formatAmount(voucher.roundOff), fontSize = 12.sp)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("GRAND TOTAL:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Navy)
                        Text(
                            Formatters.formatIndianCurrency(voucher.grandTotal),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Navy
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { shareVoucherOnWhatsApp(context, voucher, firm, party) },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Send, "WhatsApp", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { printInvoicePdf(context, voucher, party, firm) },
                        colors = ButtonDefaults.buttonColors(containerColor = Blue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Print, "Print", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print / PDF", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun shareVoucherOnWhatsApp(
    context: Context,
    voucher: Voucher,
    firm: FirmSettings,
    party: Party?
) {
    val msg = buildString {
        append("*${firm.name}*\n")
        append("Bill No: ${voucher.vchNo}\n")
        append("Date: ${voucher.date}\n")
        append("Party: ${voucher.partyName}\n")
        if (voucher.lines.isNotEmpty()) {
            append("\nItems:\n")
            voucher.lines.forEach { line ->
                val qtyStr = if (line.qty % 1.0 == 0.0) line.qty.toInt().toString() else line.qty.toString()
                append("• ${line.name} ($qtyStr ${line.unit}) = ₹${Formatters.formatAmount(line.netAmt)}\n")
            }
        }
        append("\n*Grand Total: ${Formatters.formatIndianCurrency(voucher.grandTotal)}*\n")
        append("Thank you for your business!")
    }

    val phone = party?.phone?.replace("+", "")?.replace(" ", "") ?: ""
    val url = if (phone.isNotBlank()) {
        "https://wa.me/$phone?text=${Uri.encode(msg)}"
    } else {
        "https://wa.me/?text=${Uri.encode(msg)}"
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
        Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
    }
}

private fun printInvoicePdf(
    context: Context,
    voucher: Voucher,
    party: Party?,
    firm: FirmSettings
) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
    val jobName = "${firm.name}_${voucher.vchNo}"

    printManager.print(jobName, object : PrintDocumentAdapter() {
        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("$jobName.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.BLACK
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val subPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 11f
                textAlign = Paint.Align.CENTER
            }
            val textPaint = Paint().apply {
                color = Color.BLACK
                textSize = 11f
            }
            val boldPaint = Paint().apply {
                color = Color.BLACK
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val linePaint = Paint().apply {
                color = Color.GRAY
                strokeWidth = 1f
            }

            var y = 45f
            canvas.drawText(firm.name, 297.5f, y, titlePaint)
            y += 16f
            canvas.drawText(firm.address, 297.5f, y, subPaint)
            y += 14f
            canvas.drawText("GSTIN: ${firm.gstin}", 297.5f, y, subPaint)
            y += 14f
            canvas.drawLine(30f, y, 565f, y, linePaint)
            y += 18f

            canvas.drawText("Voucher No: ${voucher.vchNo}", 30f, y, boldPaint)
            canvas.drawText("Party: ${voucher.partyName}", 320f, y, boldPaint)
            y += 15f
            canvas.drawText("Date: ${voucher.date} | Mode: ${voucher.payMode}", 30f, y, textPaint)
            if (party != null) {
                canvas.drawText("GSTIN: ${party.gstin} | ${party.city}", 320f, y, textPaint)
            }
            y += 14f
            canvas.drawLine(30f, y, 565f, y, linePaint)
            y += 18f

            if (voucher.lines.isNotEmpty()) {
                canvas.drawText("#", 30f, y, boldPaint)
                canvas.drawText("Item", 55f, y, boldPaint)
                canvas.drawText("HSN", 270f, y, boldPaint)
                canvas.drawText("Qty", 330f, y, boldPaint)
                canvas.drawText("Rate", 385f, y, boldPaint)
                canvas.drawText("GST%", 450f, y, boldPaint)
                canvas.drawText("Net Amt", 505f, y, boldPaint)
                y += 8f
                canvas.drawLine(30f, y, 565f, y, linePaint)
                y += 16f

                voucher.lines.forEachIndexed { idx, line ->
                    if (y < 740f) {
                        canvas.drawText("${idx + 1}", 30f, y, textPaint)
                        canvas.drawText(line.name.take(30), 55f, y, textPaint)
                        canvas.drawText(line.hsn, 270f, y, textPaint)
                        canvas.drawText(line.qty.toString(), 330f, y, textPaint)
                        canvas.drawText(Formatters.formatAmount(line.rate), 385f, y, textPaint)
                        canvas.drawText("${line.gst}%", 450f, y, textPaint)
                        canvas.drawText(Formatters.formatAmount(line.netAmt), 505f, y, textPaint)
                        y += 16f
                    }
                }
                canvas.drawLine(30f, y, 565f, y, linePaint)
                y += 20f
            }

            canvas.drawText("Taxable Value: ${Formatters.formatIndianCurrency(voucher.taxable)}", 340f, y, textPaint)
            y += 16f
            canvas.drawText("Total GST: ${Formatters.formatIndianCurrency(voucher.gstTotal)}", 340f, y, textPaint)
            y += 16f
            canvas.drawText("Round Off: ${Formatters.formatAmount(voucher.roundOff)}", 340f, y, textPaint)
            y += 20f
            boldPaint.textSize = 14f
            canvas.drawText("Grand Total: ${Formatters.formatIndianCurrency(voucher.grandTotal)}", 340f, y, boldPaint)

            pdfDocument.finishPage(page)

            try {
                pdfDocument.writeTo(FileOutputStream(destination.fileDescriptor))
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.toString())
            } finally {
                pdfDocument.close()
            }
        }
    }, null)
}
