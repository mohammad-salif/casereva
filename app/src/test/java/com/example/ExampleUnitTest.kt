package com.example

import com.example.data.CurriculumOverview
import com.example.data.Deck8AndExpeditionsCurriculum
import com.example.model.CardProgress
import com.example.model.CardStatus
import com.example.ui.screens.resolveCardStatus
import com.example.util.QrCodeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun artistRotationCyclesEverySevenDaysAcrossExactSevenArtists() {
        val expectedOrder = listOf(
            "Rembrandt",
            "J. M. W. Turner",
            "Caravaggio",
            "Vincent van Gogh",
            "Claude Monet",
            "Edgar Degas",
            "Wassily Kandinsky"
        )
        expectedOrder.forEachIndexed { weekIndex, artistName ->
            val day1 = CurriculumOverview.activeArtistWeek(weekIndex * 7 + 1)
            val day7 = CurriculumOverview.activeArtistWeek(weekIndex * 7 + 7)
            assertEquals(artistName, day1.artist.name)
            assertEquals(artistName, day7.artist.name)
            assertEquals(1, day1.dayInWeek)
            assertEquals(7, day7.dayInWeek)
        }
        // Day 50 wraps cleanly back to Rembrandt (Week 8)
        assertEquals("Rembrandt", CurriculumOverview.activeArtistWeek(50).artist.name)
    }

    @Test
    fun allSevenTerritoriesHaveStarterCardAvailableInParallel() {
        for (deckId in 1..7) {
            val cards = Deck8AndExpeditionsCurriculum.cardsForDeck(deckId)
            val firstPlayable = cards.first { it.id != "deck1_01" }
            val status = resolveCardStatus(
                card = firstPlayable,
                deckCards = cards,
                progress = null,
                allProgress = emptyMap<String, CardProgress>()
            )
            assertEquals("Deck $deckId starter should be immediately available", CardStatus.AVAILABLE, status)
        }
    }

    @Test
    fun qrInviteSupportsCasarevaAndLegacySchemes() {
        assertEquals("ARCH92F1", QrCodeUtils.parseInvitePayload("casareva://invite/arch92f1"))
        assertEquals("ARCH92F1", QrCodeUtils.parseInvitePayload("casamoriva://invite/arch92f1"))
        assertEquals("ARCH92F1", QrCodeUtils.parseInvitePayload("atelier://invite/ARCH92F1"))
        assertTrue(CurriculumOverview.coreDecks.size == 7)
    }

    @Test
    fun allSevenTerritoriesCardsCarryValidXpAndDifficulty() {
        for (deckId in 1..7) {
            val cards = Deck8AndExpeditionsCurriculum.cardsForDeck(deckId)
            assertTrue("Territory $deckId should contain challenges", cards.isNotEmpty())
            cards.forEach { card ->
                assertTrue("Card ${card.id} should have positive XP", card.xpReward > 0)
                assertTrue("Card ${card.id} should have difficulty 1..5", card.difficultyStars in 1..5)
            }
        }
    }
}
