package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.CostCalculatorEngine
import com.example.domain.ProductRecord
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842
    private const val MARGIN_H = 38f
    private const val CONTENT_WIDTH = A4_WIDTH - (MARGIN_H * 2)

    private val colorObsidian = Color.parseColor("#11131A")
    private val colorViolet = Color.parseColor("#6D28D9")
    private val colorVioletSoft = Color.parseColor("#F3EFFE")
    private val colorTurquoise = Color.parseColor("#0D9488")
    private val colorTurquoiseSoft = Color.parseColor("#E6FBF8")
    private val colorSlate = Color.parseColor("#475569")
    private val colorLightBorder = Color.parseColor("#E2E8F0")
    private val colorRowStripe = Color.parseColor("#F8FAFC")

    fun generateProductPdf(
        context: Context,
        product: ProductRecord,
        settings: AppSettings
    ): File {
        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val safeFileName = product.name
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(40)
            .ifBlank { "producto" }
        val outFile = File(pdfDir, "Ficha_Costos_${safeFileName}.pdf")

        val document = PdfDocument()
        try {
            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNumber).create())
            var canvas = page.canvas
            var y = drawHeader(canvas, product, settings, isFirstPage = true)

            // Product Details Card
            y = drawProductInfoBox(canvas, product, y)
            y += 16f

            // Materials Table Header
            y = drawMaterialsHeader(canvas, y)

            val rowHeight = 22f
            val materials = product.materials
            if (materials.isEmpty()) {
                val emptyPaint = paint(10f, colorSlate, false)
                canvas.drawText("Sin materiales cargados.", MARGIN_H + 8f, y + 15f, emptyPaint)
                y += 26f
            } else {
                materials.forEachIndexed { index, item ->
                    if (y + rowHeight > A4_HEIGHT - 80f) {
                        drawFooter(canvas, settings, pageNumber)
                        document.finishPage(page)
                        pageNumber += 1
                        page = document.startPage(
                            PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNumber).create()
                        )
                        canvas = page.canvas
                        y = drawHeader(canvas, product, settings, isFirstPage = false)
                        y = drawMaterialsHeader(canvas, y)
                    }

                    if (index % 2 == 1) {
                        val bgPaint = Paint().apply { color = colorRowStripe }
                        canvas.drawRect(MARGIN_H, y, A4_WIDTH - MARGIN_H, y + rowHeight, bgPaint)
                    }

                    val textPaint = paint(9.5f, colorObsidian, false)
                    val numPaint = paint(9.5f, colorObsidian, false).apply { textAlign = Paint.Align.RIGHT }
                    val boldNumPaint = paint(9.5f, colorObsidian, true).apply { textAlign = Paint.Align.RIGHT }

                    canvas.drawText(truncateText(item.name, 34), MARGIN_H + 8f, y + 15f, textPaint)
                    canvas.drawText(
                        CostCalculatorEngine.formatDecimal(item.quantity, 2),
                        MARGIN_H + 310f,
                        y + 15f,
                        numPaint
                    )
                    canvas.drawText(
                        CostCalculatorEngine.formatCurrency(item.unitPrice, settings.currencySymbol),
                        MARGIN_H + 415f,
                        y + 15f,
                        numPaint
                    )
                    canvas.drawText(
                        CostCalculatorEngine.formatCurrency(item.totalCost, settings.currencySymbol),
                        A4_WIDTH - MARGIN_H - 8f,
                        y + 15f,
                        boldNumPaint
                    )

                    val linePaint = Paint().apply {
                        color = colorLightBorder
                        strokeWidth = 0.7f
                    }
                    canvas.drawLine(MARGIN_H, y + rowHeight, A4_WIDTH - MARGIN_H, y + rowHeight, linePaint)
                    y += rowHeight
                }
            }

            y += 18f

            // Check space for Summary & Pricing blocks (~265pt needed)
            if (y + 265f > A4_HEIGHT - 56f) {
                drawFooter(canvas, settings, pageNumber)
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNumber).create()
                )
                canvas = page.canvas
                y = drawHeader(canvas, product, settings, isFirstPage = false)
            }

            y = drawCostBreakdownBox(canvas, product, settings, y)
            y += 16f
            y = drawPricingCards(canvas, product, settings, y)
            drawFooter(canvas, settings, pageNumber)

            document.finishPage(page)

            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
        } finally {
            document.close()
        }

        return outFile
    }

    private fun drawHeader(
        canvas: Canvas,
        product: ProductRecord,
        settings: AppSettings,
        isFirstPage: Boolean
    ): Float {
        val headerHeight = if (isFirstPage) 88f else 56f
        val bgPaint = Paint().apply { color = colorObsidian }
        canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), headerHeight, bgPaint)

        // Violet & Turquoise accent bar
        val violetPaint = Paint().apply { color = colorViolet }
        val turquoisePaint = Paint().apply { color = colorTurquoise }
        canvas.drawRect(0f, headerHeight - 4f, A4_WIDTH * 0.65f, headerHeight, violetPaint)
        canvas.drawRect(A4_WIDTH * 0.65f, headerHeight - 4f, A4_WIDTH.toFloat(), headerHeight, turquoisePaint)

        val businessPaint = paint(18f, Color.WHITE, true)
        canvas.drawText(settings.businessName.uppercase(), MARGIN_H, 32f, businessPaint)

        val subtitlePaint = paint(9.5f, Color.parseColor("#CBD5E1"), false)
        canvas.drawText(
            "${AppDefaults.VISIBLE_APP_TITLE} · Ficha de Costos y Precios",
            MARGIN_H,
            49f,
            subtitlePaint
        )

        if (isFirstPage && settings.contactInfo.isNotBlank()) {
            val contactPaint = paint(8.5f, Color.parseColor("#94A3B8"), false)
            canvas.drawText(truncateText(settings.contactInfo, 64), MARGIN_H, 66f, contactPaint)
        }

        val datePaint = paint(9f, Color.WHITE, false).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(
            "Fecha: ${CostCalculatorEngine.formatShortDate(product.updatedAt)}",
            A4_WIDTH - MARGIN_H,
            32f,
            datePaint
        )

        val currencyPaint = paint(8.5f, Color.parseColor("#5EEAD4"), true).apply {
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "Moneda: ${settings.currencyCode} (${settings.currencySymbol})",
            A4_WIDTH - MARGIN_H,
            49f,
            currencyPaint
        )

        return headerHeight + 18f
    }

    private fun drawProductInfoBox(canvas: Canvas, product: ProductRecord, startY: Float): Float {
        val boxHeight = if (product.description.isBlank()) 58f else 74f
        val rect = RectF(MARGIN_H, startY, A4_WIDTH - MARGIN_H, startY + boxHeight)
        val fillPaint = Paint().apply { color = colorRowStripe }
        val strokePaint = Paint().apply {
            color = colorLightBorder
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
        canvas.drawRoundRect(rect, 8f, 8f, strokePaint)

        val titlePaint = paint(14f, colorObsidian, true)
        canvas.drawText(truncateText(product.name, 42), MARGIN_H + 12f, startY + 22f, titlePaint)

        val metaPaint = paint(9.5f, colorSlate, false)
        val unitsStr = CostCalculatorEngine.formatDecimal(product.unitsProduced, 2)
        canvas.drawText(
            "Categoría: ${product.category}   ·   Unidades producidas: $unitsStr",
            MARGIN_H + 12f,
            startY + 40f,
            metaPaint
        )

        if (product.description.isNotBlank()) {
            canvas.drawText(
                truncateText(product.description, 85),
                MARGIN_H + 12f,
                startY + 58f,
                metaPaint
            )
        }

        return startY + boxHeight
    }

    private fun drawMaterialsHeader(canvas: Canvas, startY: Float): Float {
        val sectionTitle = paint(11f, colorObsidian, true)
        canvas.drawText("DETALLE DE MATERIALES E INSUMOS", MARGIN_H, startY, sectionTitle)

        val headerY = startY + 8f
        val headerHeight = 24f
        val bgPaint = Paint().apply { color = colorObsidian }
        canvas.drawRect(MARGIN_H, headerY, A4_WIDTH - MARGIN_H, headerY + headerHeight, bgPaint)

        val colPaint = paint(9f, Color.WHITE, true)
        val colRightPaint = paint(9f, Color.WHITE, true).apply { textAlign = Paint.Align.RIGHT }

        canvas.drawText("Material", MARGIN_H + 8f, headerY + 16f, colPaint)
        canvas.drawText("Cantidad", MARGIN_H + 310f, headerY + 16f, colRightPaint)
        canvas.drawText("Precio Unit.", MARGIN_H + 415f, headerY + 16f, colRightPaint)
        canvas.drawText("Subtotal", A4_WIDTH - MARGIN_H - 8f, headerY + 16f, colRightPaint)

        return headerY + headerHeight
    }

    private fun drawCostBreakdownBox(
        canvas: Canvas,
        product: ProductRecord,
        settings: AppSettings,
        startY: Float
    ): Float {
        val boxHeight = 122f
        val rect = RectF(MARGIN_H, startY, A4_WIDTH - MARGIN_H, startY + boxHeight)
        val strokePaint = Paint().apply {
            color = colorLightBorder
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 8f, 8f, strokePaint)

        val sectionPaint = paint(11f, colorObsidian, true)
        canvas.drawText("RESUMEN DE COSTOS DE PRODUCCIÓN", MARGIN_H + 12f, startY + 20f, sectionPaint)

        val labelPaint = paint(10f, colorSlate, false)
        val valuePaint = paint(10f, colorObsidian, true).apply { textAlign = Paint.Align.RIGHT }

        var rowY = startY + 40f
        val rows = listOf(
            "Total de materiales" to product.materialsTotal,
            "Mano de obra" to product.laborCost,
            "Otros gastos" to product.otherExpenses,
            "Costo total de producción" to product.totalProductionCost
        )
        rows.forEachIndexed { idx, (label, amount) ->
            val isTotal = idx == rows.lastIndex
            canvas.drawText(
                label,
                MARGIN_H + 12f,
                rowY,
                if (isTotal) paint(10.5f, colorObsidian, true) else labelPaint
            )
            canvas.drawText(
                CostCalculatorEngine.formatCurrency(amount, settings.currencySymbol),
                A4_WIDTH - MARGIN_H - 12f,
                rowY,
                if (isTotal) paint(10.5f, colorViolet, true).apply { textAlign = Paint.Align.RIGHT } else valuePaint
            )
            rowY += 18f
        }

        val unitBarRect = RectF(MARGIN_H + 8f, startY + boxHeight - 26f, A4_WIDTH - MARGIN_H - 8f, startY + boxHeight - 6f)
        val unitBarPaint = Paint().apply { color = colorVioletSoft }
        canvas.drawRoundRect(unitBarRect, 5f, 5f, unitBarPaint)

        canvas.drawText(
            "COSTO POR UNIDAD (${CostCalculatorEngine.formatDecimal(product.unitsProduced, 2)} u.)",
            MARGIN_H + 16f,
            startY + boxHeight - 12f,
            paint(10f, colorViolet, true)
        )
        canvas.drawText(
            CostCalculatorEngine.formatCurrency(product.unitCost, settings.currencySymbol),
            A4_WIDTH - MARGIN_H - 16f,
            startY + boxHeight - 12f,
            paint(11f, colorViolet, true).apply { textAlign = Paint.Align.RIGHT }
        )

        return startY + boxHeight
    }

    private fun drawPricingCards(
        canvas: Canvas,
        product: ProductRecord,
        settings: AppSettings,
        startY: Float
    ): Float {
        val gap = 14f
        val cardWidth = (CONTENT_WIDTH - gap) / 2f
        val cardHeight = 104f

        // Wholesale Card (Turquoise)
        val leftRect = RectF(MARGIN_H, startY, MARGIN_H + cardWidth, startY + cardHeight)
        canvas.drawRoundRect(leftRect, 8f, 8f, Paint().apply { color = colorTurquoiseSoft })
        canvas.drawRoundRect(
            leftRect,
            8f,
            8f,
            Paint().apply {
                color = colorTurquoise
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
        )

        canvas.drawText(
            "PRECIO MAYORISTA (+${CostCalculatorEngine.formatDecimal(product.wholesaleMarkupPercent, 1)}%)",
            MARGIN_H + 12f,
            startY + 22f,
            paint(9.5f, colorTurquoise, true)
        )
        canvas.drawText(
            CostCalculatorEngine.formatCurrency(product.wholesalePrice, settings.currencySymbol),
            MARGIN_H + 12f,
            startY + 46f,
            paint(17f, colorObsidian, true)
        )
        canvas.drawText(
            "Ganancia por unidad: ${CostCalculatorEngine.formatCurrency(product.wholesaleProfitPerUnit, settings.currencySymbol)}",
            MARGIN_H + 12f,
            startY + 68f,
            paint(9.5f, colorObsidian, false)
        )
        val totalWholesaleProfit = product.wholesaleProfitPerUnit * product.unitsProduced
        canvas.drawText(
            "Ganancia lote: ${CostCalculatorEngine.formatCurrency(totalWholesaleProfit, settings.currencySymbol)}",
            MARGIN_H + 12f,
            startY + 86f,
            paint(9f, colorSlate, false)
        )

        // Retail Card (Violet)
        val rightX = MARGIN_H + cardWidth + gap
        val rightRect = RectF(rightX, startY, rightX + cardWidth, startY + cardHeight)
        canvas.drawRoundRect(rightRect, 8f, 8f, Paint().apply { color = colorVioletSoft })
        canvas.drawRoundRect(
            rightRect,
            8f,
            8f,
            Paint().apply {
                color = colorViolet
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
        )

        canvas.drawText(
            "PRECIO MINORISTA (+${CostCalculatorEngine.formatDecimal(product.retailMarkupPercent, 1)}%)",
            rightX + 12f,
            startY + 22f,
            paint(9.5f, colorViolet, true)
        )
        canvas.drawText(
            CostCalculatorEngine.formatCurrency(product.retailPrice, settings.currencySymbol),
            rightX + 12f,
            startY + 46f,
            paint(17f, colorObsidian, true)
        )
        canvas.drawText(
            "Ganancia por unidad: ${CostCalculatorEngine.formatCurrency(product.retailProfitPerUnit, settings.currencySymbol)}",
            rightX + 12f,
            startY + 68f,
            paint(9.5f, colorObsidian, false)
        )
        val totalRetailProfit = product.retailProfitPerUnit * product.unitsProduced
        canvas.drawText(
            "Ganancia lote: ${CostCalculatorEngine.formatCurrency(totalRetailProfit, settings.currencySymbol)}",
            rightX + 12f,
            startY + 86f,
            paint(9f, colorSlate, false)
        )

        return startY + cardHeight
    }

    private fun drawFooter(canvas: Canvas, settings: AppSettings, pageNumber: Int) {
        val footerY = A4_HEIGHT - 28f
        val linePaint = Paint().apply {
            color = colorLightBorder
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN_H, footerY - 14f, A4_WIDTH - MARGIN_H, footerY - 14f, linePaint)

        val notePaint = paint(8f, colorSlate, false)
        canvas.drawText(
            "Nota: Porcentajes calculados como recargo sobre el costo unitario. Documento generado por ${settings.businessName}.",
            MARGIN_H,
            footerY,
            notePaint
        )

        val pagePaint = paint(8f, colorSlate, true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Página $pageNumber", A4_WIDTH - MARGIN_H, footerY, pagePaint)
    }

    private fun paint(size: Float, color: Int, bold: Boolean): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) {
                Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            } else {
                Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
        }
    }

    private fun truncateText(text: String, maxChars: Int): String {
        return if (text.length <= maxChars) text else text.take(maxChars - 1) + "…"
    }
}
