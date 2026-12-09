package com.example.util

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code matrix generator (Byte mode, Error Correction Level M, Versions 1..12).
 * Supports UTF-8 payloads up to 287 bytes with zero external dependencies or network calls.
 */
object QrCodeGenerator {

    data class QrMatrix(
        val size: Int,
        val modules: BooleanArray
    ) {
        operator fun get(row: Int, col: Int): Boolean = modules[row * size + col]

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is QrMatrix) return false
            return size == other.size && modules.contentEquals(other.modules)
        }

        override fun hashCode(): Int = 31 * size + modules.contentHashCode()
    }

    private data class VersionSpec(
        val version: Int,
        val totalCodewords: Int,
        val ecPerBlock: Int,
        val group1Blocks: Int,
        val group1DataCw: Int,
        val group2Blocks: Int,
        val group2DataCw: Int,
        val alignmentCenters: IntArray
    ) {
        val totalDataCodewords: Int get() = group1Blocks * group1DataCw + group2Blocks * group2DataCw
        val charCountBits: Int get() = if (version < 10) 8 else 16
        val maxByteCapacity: Int get() = (totalDataCodewords * 8 - 4 - charCountBits) / 8
    }

    // ISO/IEC 18004 Level M specifications for Versions 1..12
    private val VERSION_SPECS = listOf(
        VersionSpec(1, 26, 10, 1, 16, 0, 0, intArrayOf()),
        VersionSpec(2, 44, 16, 1, 28, 0, 0, intArrayOf(6, 18)),
        VersionSpec(3, 70, 26, 1, 44, 0, 0, intArrayOf(6, 22)),
        VersionSpec(4, 100, 18, 2, 32, 0, 0, intArrayOf(6, 26)),
        VersionSpec(5, 134, 24, 2, 43, 0, 0, intArrayOf(6, 30)),
        VersionSpec(6, 172, 16, 4, 27, 0, 0, intArrayOf(6, 34)),
        VersionSpec(7, 196, 18, 4, 31, 0, 0, intArrayOf(6, 22, 38)),
        VersionSpec(8, 242, 22, 2, 38, 2, 39, intArrayOf(6, 24, 42)),
        VersionSpec(9, 292, 22, 3, 36, 2, 37, intArrayOf(6, 26, 46)),
        VersionSpec(10, 346, 26, 4, 43, 1, 44, intArrayOf(6, 28, 50)),
        VersionSpec(11, 404, 30, 1, 50, 4, 51, intArrayOf(6, 30, 54)),
        VersionSpec(12, 466, 22, 6, 36, 2, 37, intArrayOf(6, 32, 58))
    )

    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            GF_EXP[i] = GF_EXP[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return GF_EXP[GF_LOG[a] + GF_LOG[b]]
    }

    private fun rsGeneratorPoly(ecCount: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until ecCount) {
            val factor = intArrayOf(1, GF_EXP[i])
            val next = IntArray(poly.size + 1)
            for (j in poly.indices) {
                for (k in factor.indices) {
                    next[j + k] = next[j + k] xor gfMul(poly[j], factor[k])
                }
            }
            poly = next
        }
        return poly
    }

    private fun rsComputeEc(data: IntArray, ecCount: Int): IntArray {
        val gen = rsGeneratorPoly(ecCount)
        val buffer = IntArray(data.size + ecCount)
        System.arraycopy(data, 0, buffer, 0, data.size)
        for (i in data.indices) {
            val coef = buffer[i]
            if (coef != 0) {
                for (j in gen.indices) {
                    buffer[i + j] = buffer[i + j] xor gfMul(gen[j], coef)
                }
            }
        }
        return buffer.copyOfRange(data.size, buffer.size)
    }

    fun generate(text: String): QrMatrix? {
        val payloadBytes = text.toByteArray(Charsets.UTF_8)
        if (payloadBytes.isEmpty()) return null
        val spec = VERSION_SPECS.firstOrNull { payloadBytes.size <= it.maxByteCapacity } ?: return null

        val dataCodewords = encodeDataCodewords(payloadBytes, spec)
        val finalCodewords = interleaveBlocks(dataCodewords, spec)
        val bits = toBitList(finalCodewords)

        val size = spec.version * 4 + 17
        val baseModules = BooleanArray(size * size)
        val isFunction = BooleanArray(size * size)

        drawFinderPatterns(baseModules, isFunction, size)
        drawAlignmentPatterns(baseModules, isFunction, size, spec.alignmentCenters)
        drawTimingPatterns(baseModules, isFunction, size)
        // Dark module required by ISO/IEC 18004
        setFunctionModule(baseModules, isFunction, size, size - 8, 8, true)
        reserveFormatAndVersionAreas(isFunction, size, spec.version)
        if (spec.version >= 7) {
            drawVersionInfo(baseModules, isFunction, size, spec.version)
        }
        placeDataBits(baseModules, isFunction, size, bits)

        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestModules = baseModules

        for (mask in 0..7) {
            val candidate = applyMask(baseModules, isFunction, size, mask)
            drawFormatInfo(candidate, size, mask)
            val penalty = evaluatePenalty(candidate, size)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestModules = candidate
            }
        }

        // Ensure format info matches winning mask cleanly
        drawFormatInfo(bestModules, size, bestMask)
        return QrMatrix(size = size, modules = bestModules)
    }

    private fun encodeDataCodewords(payload: ByteArray, spec: VersionSpec): IntArray {
        val bits = ArrayList<Int>(spec.totalDataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        // Mode indicator: Byte (0100)
        appendBits(0b0100, 4)
        appendBits(payload.size, spec.charCountBits)
        for (b in payload) {
            appendBits(b.toInt() and 0xFF, 8)
        }

        val maxBits = spec.totalDataCodewords * 8
        val terminatorLen = minOf(4, maxBits - bits.size)
        repeat(terminatorLen) { bits.add(0) }
        while (bits.size % 8 != 0) {
            bits.add(0)
        }

        val codewords = IntArray(spec.totalDataCodewords)
        var cwIdx = 0
        var bitIdx = 0
        while (bitIdx < bits.size && cwIdx < codewords.size) {
            var byteVal = 0
            for (b in 0 until 8) {
                byteVal = (byteVal shl 1) or bits[bitIdx + b]
            }
            codewords[cwIdx++] = byteVal
            bitIdx += 8
        }

        var padToggle = true
        while (cwIdx < codewords.size) {
            codewords[cwIdx++] = if (padToggle) 0xEC else 0x11
            padToggle = !padToggle
        }
        return codewords
    }

    private fun interleaveBlocks(data: IntArray, spec: VersionSpec): IntArray {
        val totalBlocks = spec.group1Blocks + spec.group2Blocks
        val dataBlocks = ArrayList<IntArray>(totalBlocks)
        val ecBlocks = ArrayList<IntArray>(totalBlocks)

        var offset = 0
        repeat(spec.group1Blocks) {
            val block = data.copyOfRange(offset, offset + spec.group1DataCw)
            dataBlocks.add(block)
            ecBlocks.add(rsComputeEc(block, spec.ecPerBlock))
            offset += spec.group1DataCw
        }
        repeat(spec.group2Blocks) {
            val block = data.copyOfRange(offset, offset + spec.group2DataCw)
            dataBlocks.add(block)
            ecBlocks.add(rsComputeEc(block, spec.ecPerBlock))
            offset += spec.group2DataCw
        }

        val result = IntArray(spec.totalCodewords)
        var outIdx = 0
        val maxDataLen = maxOf(spec.group1DataCw, spec.group2DataCw)
        for (col in 0 until maxDataLen) {
            for (blk in dataBlocks) {
                if (col < blk.size) {
                    result[outIdx++] = blk[col]
                }
            }
        }
        for (col in 0 until spec.ecPerBlock) {
            for (blk in ecBlocks) {
                result[outIdx++] = blk[col]
            }
        }
        return result
    }

    private fun toBitList(codewords: IntArray): BooleanArray {
        val bits = BooleanArray(codewords.size * 8)
        var idx = 0
        for (cw in codewords) {
            for (b in 7 downTo 0) {
                bits[idx++] = ((cw ushr b) and 1) != 0
            }
        }
        return bits
    }

    private fun setFunctionModule(
        modules: BooleanArray,
        isFunction: BooleanArray,
        size: Int,
        row: Int,
        col: Int,
        dark: Boolean
    ) {
        if (row in 0 until size && col in 0 until size) {
            val idx = row * size + col
            modules[idx] = dark
            isFunction[idx] = true
        }
    }

    private fun drawFinderPatterns(modules: BooleanArray, isFunction: BooleanArray, size: Int) {
        val origins = listOf(0 to 0, 0 to (size - 7), (size - 7) to 0)
        for ((r0, c0) in origins) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val r = r0 + dr
                    val c = c0 + dc
                    if (r !in 0 until size || c !in 0 until size) continue
                    val dark = if (dr in 0..6 && dc in 0..6) {
                        dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4)
                    } else {
                        false // 1-module white separator
                    }
                    setFunctionModule(modules, isFunction, size, r, c, dark)
                }
            }
        }
    }

    private fun drawAlignmentPatterns(
        modules: BooleanArray,
        isFunction: BooleanArray,
        size: Int,
        centers: IntArray
    ) {
        if (centers.isEmpty()) return
        for (cr in centers) {
            for (cc in centers) {
                // Skip corners overlapping the 3 finder patterns
                if ((cr <= 8 && cc <= 8) ||
                    (cr <= 8 && cc >= size - 9) ||
                    (cr >= size - 9 && cc <= 8)
                ) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val dark = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                        setFunctionModule(modules, isFunction, size, cr + dr, cc + dc, dark)
                    }
                }
            }
        }
    }

    private fun drawTimingPatterns(modules: BooleanArray, isFunction: BooleanArray, size: Int) {
        for (i in 8 until size - 8) {
            val dark = (i % 2) == 0
            setFunctionModule(modules, isFunction, size, 6, i, dark)
            setFunctionModule(modules, isFunction, size, i, 6, dark)
        }
    }

    private fun reserveFormatAndVersionAreas(isFunction: BooleanArray, size: Int, version: Int) {
        // Format info areas around top-left, bottom-left, top-right
        for (i in 0..8) {
            if (i != 6) {
                isFunction[8 * size + i] = true
                isFunction[i * size + 8] = true
            }
        }
        for (i in 0..6) {
            isFunction[(size - 1 - i) * size + 8] = true
        }
        for (i in 0..7) {
            isFunction[8 * size + (size - 8 + i)] = true
        }
        if (version >= 7) {
            for (i in 0..5) {
                for (j in 0..2) {
                    isFunction[(size - 11 + j) * size + i] = true
                    isFunction[i * size + (size - 11 + j)] = true
                }
            }
        }
    }

    private fun drawVersionInfo(
        modules: BooleanArray,
        isFunction: BooleanArray,
        size: Int,
        version: Int
    ) {
        var rem = version
        for (i in 0 until 12) {
            rem = (rem shl 1) xor (((rem ushr 11) and 1) * 0x1F25)
        }
        val bits = (version shl 12) or rem
        for (i in 0 until 18) {
            val dark = ((bits ushr i) and 1) != 0
            val a = size - 11 + (i % 3)
            val b = i / 3
            setFunctionModule(modules, isFunction, size, a, b, dark)
            setFunctionModule(modules, isFunction, size, b, a, dark)
        }
    }

    private fun placeDataBits(
        modules: BooleanArray,
        isFunction: BooleanArray,
        size: Int,
        bits: BooleanArray
    ) {
        var bitIndex = 0
        var upward = true
        var right = size - 1
        while (right >= 1) {
            if (right == 6) right-- // Skip vertical timing column
            for (vert in 0 until size) {
                val row = if (upward) size - 1 - vert else vert
                for (dx in 0..1) {
                    val col = right - dx
                    val idx = row * size + col
                    if (!isFunction[idx]) {
                        modules[idx] = if (bitIndex < bits.size) bits[bitIndex] else false
                        bitIndex++
                    }
                }
            }
            upward = !upward
            right -= 2
        }
    }

    private fun applyMask(
        base: BooleanArray,
        isFunction: BooleanArray,
        size: Int,
        mask: Int
    ): BooleanArray {
        val result = base.copyOf()
        for (r in 0 until size) {
            for (c in 0 until size) {
                val idx = r * size + c
                if (!isFunction[idx]) {
                    val invert = when (mask) {
                        0 -> (r + c) % 2 == 0
                        1 -> r % 2 == 0
                        2 -> c % 3 == 0
                        3 -> (r + c) % 3 == 0
                        4 -> (r / 2 + c / 3) % 2 == 0
                        5 -> (r * c) % 2 + (r * c) % 3 == 0
                        6 -> ((r * c) % 2 + (r * c) % 3) % 2 == 0
                        else -> ((r + c) % 2 + (r * c) % 3) % 2 == 0
                    }
                    if (invert) result[idx] = !result[idx]
                }
            }
        }
        return result
    }

    private fun drawFormatInfo(modules: BooleanArray, size: Int, mask: Int) {
        // Error Correction Level M = 00
        val data = (0b00 shl 3) or mask
        var rem = data
        for (i in 0 until 10) {
            rem = (rem shl 1) xor (((rem ushr 9) and 1) * 0x537)
        }
        val bits = ((data shl 10) or rem) xor 0x5412

        // Copy 1: around top-left finder
        for (i in 0..5) {
            modules[8 * size + i] = ((bits ushr (14 - i)) and 1) != 0
        }
        modules[8 * size + 7] = ((bits ushr 8) and 1) != 0
        modules[8 * size + 8] = ((bits ushr 7) and 1) != 0
        modules[7 * size + 8] = ((bits ushr 6) and 1) != 0
        for (i in 0..5) {
            modules[(5 - i) * size + 8] = ((bits ushr (5 - i)) and 1) != 0
        }

        // Copy 2: bottom-left (bits 14..8) and top-right (bits 7..0)
        for (i in 0..6) {
            modules[(size - 1 - i) * size + 8] = ((bits ushr (14 - i)) and 1) != 0
        }
        for (i in 0..7) {
            modules[8 * size + (size - 8 + i)] = ((bits ushr (7 - i)) and 1) != 0
        }
    }

    private fun evaluatePenalty(modules: BooleanArray, size: Int): Int {
        var penalty = 0
        // 1. Horizontal & vertical runs >= 5
        for (r in 0 until size) {
            var runColor = modules[r * size]
            var runLen = 1
            for (c in 1 until size) {
                val color = modules[r * size + c]
                if (color == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = color
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }
        for (c in 0 until size) {
            var runColor = modules[c]
            var runLen = 1
            for (r in 1 until size) {
                val color = modules[r * size + c]
                if (color == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = color
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }

        // 2. 2x2 blocks of same color
        for (r in 0 until size - 1) {
            for (c in 0 until size - 1) {
                val v = modules[r * size + c]
                if (v == modules[r * size + c + 1] &&
                    v == modules[(r + 1) * size + c] &&
                    v == modules[(r + 1) * size + c + 1]
                ) {
                    penalty += 3
                }
            }
        }

        // 3. Dark ratio penalty
        var darkCount = 0
        for (m in modules) if (m) darkCount++
        val total = size * size
        val percent = (darkCount * 100) / total
        penalty += (kotlin.math.abs(percent - 50) / 5) * 10
        return penalty
    }
}
