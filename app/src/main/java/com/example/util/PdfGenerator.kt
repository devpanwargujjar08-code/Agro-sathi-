package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.example.data.local.BoardPaperEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    private fun secureCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "secure_papers")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun paymentProofsDir(context: Context): File {
        val dir = File(context.filesDir, "payment_proofs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun copyPdfFromUri(context: Context, uri: Uri, targetFileName: String): String =
        withContext(Dispatchers.IO) {
            val safeName = targetFileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val outFile = File(secureCacheDir(context), safeName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            outFile.absolutePath
        }

    suspend fun copyImageProofFromUri(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val outFile = File(paymentProofsDir(context), "proof_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                outFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    suspend fun generateInAppPaperPdf(context: Context, paper: BoardPaperEntity): String =
        withContext(Dispatchers.IO) {
            val fileName = "inapp_${paper.id}_${paper.year}_${paper.classLevel}.pdf"
            val outFile = File(secureCacheDir(context), fileName)

            val pdf = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842

            val headerPaint = Paint().apply { color = Color.parseColor("#1B5E20") }
            val softMintPaint = Paint().apply { color = Color.parseColor("#E8F5E9") }
            val whiteTitlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val whiteSubPaint = Paint().apply {
                color = Color.parseColor("#C8E6C9")
                textSize = 11f
                isAntiAlias = true
            }
            val sectionPaint = Paint().apply {
                color = Color.parseColor("#1B5E20")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1A1A1A")
                textSize = 11f
                isAntiAlias = true
            }
            val mutedPaint = Paint().apply {
                color = Color.parseColor("#555555")
                textSize = 10f
                isAntiAlias = true
            }

            // Page 1
            val page1Info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page1 = pdf.startPage(page1Info)
            val c1: Canvas = page1.canvas

            c1.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerPaint)
            c1.drawText("AGRO SATHI - SECURE BOARD PAPER", 32f, 38f, whiteTitlePaint)
            c1.drawText(
                "${paper.board} | Class ${paper.classLevel} | ${paper.year} | ${paper.medium} Medium",
                32f,
                60f,
                whiteSubPaint
            )
            c1.drawText("Type: ${paper.paperType}  |  Subject: ${paper.subject}", 32f, 78f, whiteSubPaint)

            c1.drawRoundRect(28f, 114f, pageWidth - 28f, 174f, 10f, 10f, softMintPaint)
            c1.drawText("PARIKSHA NIRDESH (EXAM INSTRUCTIONS):", 42f, 136f, sectionPaint)
            c1.drawText("1. Samay: 3 Ghante 15 Minute  |  Purnank (Max Marks): 70 / 100", 42f, 154f, bodyPaint)
            c1.drawText("2. Sabhi prashn anivarya hain. Diagram saaf aur labelled banayein.", 42f, 168f, bodyPaint)

            var y = 205f
            c1.drawText("SECTION A: BAHUVIKALPIYA PRASHN (OBJECTIVE - 1 MARK EACH)", 32f, y, sectionPaint)
            y += 22f

            val questions = getSampleLinesForPaper(paper)
            questions.forEach { line ->
                if (y < pageHeight - 60f) {
                    if (line.startsWith("Q")) {
                        c1.drawText(line, 32f, y, bodyPaint.apply { typeface = Typeface.DEFAULT_BOLD })
                        bodyPaint.typeface = Typeface.DEFAULT
                    } else {
                        c1.drawText(line, 44f, y, bodyPaint)
                    }
                    y += 18f
                }
            }
            c1.drawText("Agro Sathi In-App Reader • View Only • Page 1 / 2", 32f, pageHeight - 24f, mutedPaint)
            pdf.finishPage(page1)

            // Page 2
            val page2Info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
            val page2 = pdf.startPage(page2Info)
            val c2: Canvas = page2.canvas

            c2.drawRect(0f, 0f, pageWidth.toFloat(), 68f, headerPaint)
            c2.drawText("SOLVED ANSWER KEY & TOPPER COPY GUIDE", 32f, 36f, whiteTitlePaint)
            c2.drawText("${paper.board} - ${paper.classLevel} (${paper.year})", 32f, 54f, whiteSubPaint)

            var y2 = 104f
            c2.drawText("OFFICIAL ANSWER KEY (SECTION A):", 32f, y2, sectionPaint)
            y2 += 22f
            val answerLines = listOf(
                "Q1 -> (A) CRI Stage (21 Days after sowing)  [Full Marks]",
                "Q2 -> (C) 46% Nitrogen in Urea (CO(NH2)2)",
                "Q3 -> (B) Zinc (Zn) Deficiency causes Khaira Disease in Rice",
                "Q4 -> (B) Dr. M.S. Swaminathan (Father of Indian Green Revolution)",
                "Q5 -> (B) Gypsum (CaSO4.2H2O) for Alkaline/Usar Soil Reclamation"
            )
            answerLines.forEach { ans ->
                c2.drawText(ans, 36f, y2, bodyPaint)
                y2 += 20f
            }

            y2 += 16f
            c2.drawRoundRect(28f, y2, pageWidth - 28f, y2 + 165f, 10f, 10f, softMintPaint)
            y2 += 26f
            c2.drawText("TOPPER COPY PRESENTATION TIPS (95%+ SCORE KAISE KAREIN):", 42f, y2, sectionPaint)
            y2 += 22f
            val topperTips = listOf(
                "• Har Long Answer ko Heading + Sub-points + Bullet format me likhein.",
                "• Crop Cultivation me 6 points zaroor likhein: Botanical Name, Climate,",
                "  Soil, Improved Varieties, Seed Rate & NPK Dose, Yield (q/ha).",
                "• Scientific names ko underline karna na bhoolein (e.g. Triticum aestivum).",
                "• Mould Board Plough / Drip Irrigation ka clean pencil diagram banayein.",
                "• Keywords ko black pen se highlight karein taaki examiner turant marks de."
            )
            topperTips.forEach { tip ->
                c2.drawText(tip, 42f, y2, bodyPaint)
                y2 += 20f
            }

            c2.drawText("Agro Sathi In-App Reader • View Only • Page 2 / 2", 32f, pageHeight - 24f, mutedPaint)
            pdf.finishPage(page2)

            FileOutputStream(outFile).use { fos ->
                pdf.writeTo(fos)
            }
            pdf.close()
            outFile.absolutePath
        }

    private fun getSampleLinesForPaper(paper: BoardPaperEntity): List<String> {
        val isEnglish = paper.medium.equals("English", ignoreCase = true)
        return if (isEnglish) {
            listOf(
                "Q1. Which irrigation stage is most critical in Wheat crop?",
                "    (A) CRI Stage (21 DAS)  (B) Flowering  (C) Milking  (D) Dough",
                "Q2. Percentage of Nitrogen present in Urea fertilizer is:",
                "    (A) 18%   (B) 26%   (C) 46%   (D) 60%",
                "Q3. Khaira disease in Paddy is caused by deficiency of:",
                "    (A) Iron   (B) Zinc   (C) Boron   (D) Sulphur",
                "Q4. Who is known as the Father of Green Revolution in India?",
                "    (A) V. Kurien  (B) M.S. Swaminathan  (C) B.P. Pal  (D) R.S. Paroda",
                "Q5. Which amendment is used to reclaim Sodic/Alkaline soil?",
                "    (A) Lime   (B) Gypsum   (C) Potash   (D) Single Super Phosphate",
                "",
                "SECTION B: SHORT & LONG ANSWER QUESTIONS (3 - 6 MARKS)",
                "Q6. Write scientific cultivation of Wheat under improved varieties, seed rate,",
                "    NPK fertilizer dose, and weed control.",
                "Q7. Explain Integrated Pest Management (IPM) with biological examples.",
                "Q8. Differentiate between Mould Board Plough and Desi Plough with diagram.",
                "Q9. Write short notes on: (a) Drip Irrigation  (b) Vermicompost",
                "Q10. Describe characteristics and milk yield of Sahiwal and Murrah breeds."
            )
        } else {
            listOf(
                "Q1. Gehun (Wheat) me sinchai ki sabse mahatvapurna avastha kaunsi hai?",
                "    (A) CRI Stage (21 din)  (B) Flowering  (C) Milking  (D) Tillering",
                "Q2. Urea urvarak me Nitrogen (N) ki matra kitne pratishat hoti hai?",
                "    (A) 18%   (B) 26%   (C) 46%   (D) 60%",
                "Q3. Dhan (Rice) me Khaira rog kis tatva ki kami se hota hai?",
                "    (A) Iron   (B) Zinc   (C) Boron   (D) Sulphur",
                "Q4. Bharat me Harit Kranti (Green Revolution) ke janak kaun hain?",
                "    (A) V. Kurien  (B) M.S. Swaminathan  (C) B.P. Pal  (D) N. Borlaug",
                "Q5. Usar (Alkaline) mitti ke sudhar ke liye kya milaya jata hai?",
                "    (A) Chuna   (B) Gypsum   (C) Potash   (D) SSP",
                "",
                "SECTION B: LAGHU EVAM DIRGHA UTTARIYA PRASHN (3 - 6 ANK)",
                "Q6. Gehun ki vaigyanik kheti: Unnat kismein, Beej dar, Khad-Urvarak (NPK)",
                "    aur Kharpatwar niyantran ka vistar se varnan karein.",
                "Q7. Samekit Keet Prabandhan (IPM) kya hai? Jaivik niyantran ke udaharan dein.",
                "Q8. Mould Board Hal aur Desi Hal me antar chitra sahit samjhayein.",
                "Q9. Tippani likhein: (a) Tapak Sinchai (Drip)  (b) Kechua Khad (Vermicompost)",
                "Q10. Sahiwal gay aur Murrah bhains ki pehchan aur dugdha utpadan likhein."
            )
        }
    }

    suspend fun renderPdfPages(filePath: String): List<Bitmap> = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext emptyList()
        val bitmaps = mutableListOf<Bitmap>()
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(pfd)
            val count = minOf(renderer.pageCount, 8)
            for (i in 0 until count) {
                val page = renderer.openPage(i)
                val width = page.width * 2
                val height = page.height * 2
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                bitmaps.add(bmp)
            }
        } catch (_: Exception) {
        } finally {
            renderer?.close()
            pfd?.close()
        }
        bitmaps
    }
}
