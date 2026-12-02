package com.olive.app.wear

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchContrastTest {
    @Test
    fun watchPaletteMeetsContrastAcrossColorVisionSimulations() {
        val surfaces = listOf(WatchBackground, WatchSurface, WatchPaleOlive, WatchLightSage)
        val foregrounds = listOf(WatchText, WatchSubtle, WatchAccent)
        for (surface in surfaces) for (foreground in foregrounds) {
            assertSimContrast(foreground, surface, 4.5, "Watch text/accent")
        }
        assertSimContrast(WatchSurface, WatchAccent, 4.5, "Watch primary button")
        assertSimContrast(WatchSurface, WatchRed, 4.5, "Watch stop button")
    }

    private fun assertSimContrast(foreground: Color, background: Color, minimum: Double, label: String) {
        val simulations = listOf(
            arrayOf(doubleArrayOf(1.0, 0.0, 0.0), doubleArrayOf(0.0, 1.0, 0.0), doubleArrayOf(0.0, 0.0, 1.0)),
            arrayOf(doubleArrayOf(.152286, 1.052583, -.204868), doubleArrayOf(.114503, .786281, .099216), doubleArrayOf(-.003882, -.048116, 1.051998)),
            arrayOf(doubleArrayOf(.367322, .860646, -.227968), doubleArrayOf(.280085, .672501, .047413), doubleArrayOf(-.011820, .042940, .968881)),
            arrayOf(doubleArrayOf(1.255528, -.076749, -.178779), doubleArrayOf(-.078411, .930809, .147602), doubleArrayOf(.004733, .691367, .303900)),
            Array(3) { doubleArrayOf(.2126, .7152, .0722) },
        )
        fun luminance(color: Color, matrix: Array<DoubleArray>): Double {
            val rgb = doubleArrayOf(color.red.toDouble(), color.green.toDouble(), color.blue.toDouble())
                .map { if (it <= .04045) it / 12.92 else ((it + .055) / 1.055).pow(2.4) }
            val transformed = matrix.map { row -> row.indices.sumOf { row[it] * rgb[it] }.coerceIn(0.0, 1.0) }
            return transformed[0] * .2126 + transformed[1] * .7152 + transformed[2] * .0722
        }
        for (matrix in simulations) {
            val first = luminance(foreground, matrix)
            val second = luminance(background, matrix)
            val ratio = (maxOf(first, second) + .05) / (minOf(first, second) + .05)
            assertTrue("$label contrast was $ratio for $foreground on $background", ratio >= minimum)
        }
    }
}
