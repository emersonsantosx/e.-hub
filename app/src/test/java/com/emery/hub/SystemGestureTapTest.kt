package com.emery.hub

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Gesto do sistema, voltar da margem lateral e inicio da inferior,
// nunca abre jogo. Tela do S21 FE em px, faixa de 32 dp a 2,625 de
// densidade e limiar de arrasto de 48 px, como no aparelho.
class SystemGestureTapTest {
    private val root = IntSize(1080, 2340)
    private val edge = 84f
    private val slop = 48f

    private fun tap(down: Offset, up: Offset) = tapSurvivesSystemGesture(
        down, up, root, edge, edge, edge, slop
    )

    @Test
    fun voltarDaMargemEsquerdaNaoAbre() {
        assertFalse(tap(Offset(30f, 1200f), Offset(55f, 1205f)))
    }

    @Test
    fun voltarDaMargemDireitaNaoAbre() {
        assertFalse(tap(Offset(1050f, 1200f), Offset(1025f, 1205f)))
    }

    @Test
    fun inicioDaMargemInferiorNaoAbre() {
        assertFalse(tap(Offset(540f, 2310f), Offset(540f, 2285f)))
    }

    @Test
    fun deslizeCurtoPertoDaMargemNaoAbre() {
        assertFalse(tap(Offset(120f, 1200f), Offset(150f, 1202f)))
        assertFalse(tap(Offset(540f, 2220f), Offset(540f, 2190f)))
    }

    @Test
    fun toqueNormalContinuaAbrindo() {
        assertTrue(tap(Offset(200f, 600f), Offset(205f, 604f)))
        assertTrue(tap(Offset(540f, 1200f), Offset(543f, 1203f)))
        assertTrue(tap(Offset(880f, 2100f), Offset(884f, 2104f)))
        // Perto da margem, sem deslize, tambem abre.
        assertTrue(tap(Offset(120f, 1200f), Offset(124f, 1203f)))
    }

    @Test
    fun nascimentoNaMargemEhDoSistema() {
        assertTrue(
            startsInSystemGestureZone(Offset(10f, 900f), root, edge, edge, edge)
        )
        assertTrue(
            startsInSystemGestureZone(Offset(540f, 2330f), root, edge, edge, edge)
        )
        assertFalse(
            startsInSystemGestureZone(Offset(200f, 900f), root, edge, edge, edge)
        )
    }
}
