package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import java.nio.charset.StandardCharsets

/**
 * Lightweight pure-Kotlin Byte-mode QR Code (Version 4, ECC Level L) generator
 * so UPI payment strings (e.g. upi://pay?pa=7302605350@fam&...) render as a genuine
 * scannable QR code bitmap without extra dependencies.
 */
object QrCodeGenerator {

    private const val VERSION = 4
    private const val SIZE = 17 + VERSION * 4 // 33x33 modules
    private const val TOTAL_CODEWORDS = 100
    private const val DATA_CODEWORDS = 80
    private const val ECC_CODEWORDS = 20

    fun generateUpiQrBitmap(upiUri: String, pixelSize: Int = 528): Bitmap {
        val matrix = encodeVersion4L(upiUri)
        val scale = (pixelSize / SIZE).coerceAtLeast(1)
        val margin = 2
        val dim = (SIZE + margin * 2) * scale
        val bmp = Bitmap.createBitmap(dim, dim, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.WHITE)

        val dark = Color.parseColor("#102A14")
        for (y in 0 until SIZE) {
            for (x in 0 until SIZE) {
                if (matrix[y][x]) {
                    val startX = (x + margin) * scale
                    val startY = (y + margin) * scale
                    for (dy in 0 until scale) {
                        for (dx in 0 until scale) {
                            bmp.setPixel(startX + dx, startY + dy, dark)
                        }
                    }
                }
            }
        }
        return bmp
    }

    private fun encodeVersion4L(text: String): Array<BooleanArray> {
        val bytes = text.toByteArray(StandardCharsets.UTF_8)
        val bits = ArrayList<Int>(DATA_CODEWORDS * 8)

        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        // Byte mode indicator: 0100, length: 8 bits for version 1..9
        appendBits(0b0100, 4)
        val maxLen = DATA_CODEWORDS - 2
        val payloadLen = minOf(bytes.size, maxLen)
        appendBits(payloadLen, 8)
        for (i in 0 until payloadLen) {
            appendBits(bytes[i].toInt() and 0xFF, 8)
        }
        // Terminator up to 4 zeros
        val maxDataBits = DATA_CODEWORDS * 8
        val termLen = minOf(4, maxDataBits - bits.size)
        appendBits(0, termLen)
        while (bits.size % 8 != 0) bits.add(0)

        var padIdx = 0
        while (bits.size < maxDataBits) {
            appendBits(if (padIdx % 2 == 0) 0xEC else 0x11, 8)
            padIdx++
        }

        val dataBytes = IntArray(DATA_CODEWORDS) { idx ->
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or bits[idx * 8 + b]
            }
            v
        }

        val eccBytes = computeReedSolomon(dataBytes, ECC_CODEWORDS)
        val allCodewords = dataBytes + eccBytes

        val modules = Array(SIZE) { BooleanArray(SIZE) }
        val isFunction = Array(SIZE) { BooleanArray(SIZE) }

        fun setModule(r: Int, c: Int, dark: Boolean, function: Boolean = true) {
            if (r in 0 until SIZE && c in 0 until SIZE) {
                modules[r][c] = dark
                if (function) isFunction[r][c] = true
            }
        }

        fun drawFinder(top: Int, left: Int) {
            for (dy in -1..7) {
                for (dx in -1..7) {
                    val r = top + dy
                    val c = left + dx
                    if (r !in 0 until SIZE || c !in 0 until SIZE) continue
                    val inBox = dy in 0..6 && dx in 0..6
                    val dark = inBox && (
                        dy == 0 || dy == 6 || dx == 0 || dx == 6 ||
                            (dy in 2..4 && dx in 2..4)
                        )
                    setModule(r, c, dark)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, SIZE - 7)
        drawFinder(SIZE - 7, 0)

        // Alignment pattern for Version 4 at (26, 26)
        val alignCenter = 26
        for (dy in -2..2) {
            for (dx in -2..2) {
                val dist = maxOf(kotlin.math.abs(dy), kotlin.math.abs(dx))
                setModule(alignCenter + dy, alignCenter + dx, dist != 1)
            }
        }

        // Timing patterns
        for (i in 8 until SIZE - 8) {
            val dark = i % 2 == 0
            if (!isFunction[6][i]) setModule(6, i, dark)
            if (!isFunction[i][6]) setModule(i, 6, dark)
        }

        // Dark module & reserve format bits
        setModule(SIZE - 8, 8, true)
        for (i in 0..8) {
            if (i != 6) {
                if (!isFunction[8][i]) setModule(8, i, false)
                if (!isFunction[i][8]) setModule(i, 8, false)
            }
        }
        for (i in 0 until 8) {
            if (!isFunction[8][SIZE - 1 - i]) setModule(8, SIZE - 1 - i, false)
            if (!isFunction[SIZE - 1 - i][8]) setModule(SIZE - 1 - i, 8, false)
        }

        // Place codewords in zig-zag
        var bitIndex = 0
        val totalBits = TOTAL_CODEWORDS * 8
        var right = SIZE - 1
        while (right >= 1) {
            if (right == 6) right = 5
            for (vert in 0 until SIZE) {
                for (j in 0..1) {
                    val x = right - j
                    val upward = ((right + 1) and 2) == 0
                    val y = if (upward) SIZE - 1 - vert else vert
                    if (!isFunction[y][x] && bitIndex < totalBits) {
                        val cw = allCodewords[bitIndex ushr 3]
                        val bit = (cw ushr (7 - (bitIndex and 7))) and 1
                        val mask = ((y + x) % 2 == 0) // Mask pattern 0
                        modules[y][x] = (bit == 1) xor mask
                        bitIndex++
                    }
                }
            }
            right -= 2
        }

        // Format info for ECC L (01) + Mask 0 (000) -> 0b01000 -> BCH+mask = 0x77C4 (111011111000100)
        val formatBits = 0b111011111000100
        for (i in 0 until 15) {
            val dark = ((formatBits ushr i) and 1) == 1
            if (i < 6) setModule(8, i, dark)
            else if (i < 8) setModule(8, i + 1, dark)
            else setModule(8, SIZE - 15 + i, dark)

            if (i < 8) setModule(SIZE - 1 - i, 8, dark)
            else if (i < 9) setModule(15 - i, 8, dark)
            else setModule(14 - i, 8, dark)
        }

        return modules
    }

    private fun computeReedSolomon(data: IntArray, eccCount: Int): IntArray {
        val gen = rsGeneratorPoly(eccCount)
        val result = IntArray(eccCount)
        for (b in data) {
            val factor = b xor result[0]
            System.arraycopy(result, 1, result, 0, eccCount - 1)
            result[eccCount - 1] = 0
            for (i in 0 until eccCount) {
                result[i] = result[i] xor gfMultiply(gen[i], factor)
            }
        }
        return result
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        var root = 1
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMultiply(poly[j], root)
            }
            poly = next
            root = gfMultiply(root, 2)
        }
        return poly.drop(1).toIntArray()
    }

    private fun gfMultiply(a: Int, b: Int): Int {
        var x = a
        var y = b
        var res = 0
        while (y > 0) {
            if ((y and 1) != 0) res = res xor x
            y = y ushr 1
            x = x shl 1
            if ((x and 0x100) != 0) x = x xor 0x11D
        }
        return res
    }
}
