package nl.koenhabets.yahtzeescore.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerExpiryTest {
    private fun player(id: String, time: Long, local: Boolean = false) =
        PlayerItem(id, null, 10, null, time, local, null)

    @Test
    fun expiresAtTheDeadlineAndKeepsTheLocalPlayer() {
        val local = player("me", 0, local = true)
        val players = mutableListOf(local, player("a", 1_000))

        assertEquals(1L, players.pruneInactivePlayers(90_999))
        assertEquals(2, players.size)
        assertNull(players.pruneInactivePlayers(91_000))
        assertEquals(listOf(local), players)
    }

    @Test
    fun refreshingOnePlayerDoesNotExtendAnotherPlayersDeadline() {
        val a = player("a", 1_000)
        val b = player("b", 5_000)
        val players = mutableListOf(a, b)

        assertEquals(86_000L, players.pruneInactivePlayers(5_000))
        a.lastUpdate = 31_000
        assertEquals(64_000L, players.pruneInactivePlayers(31_000))
        assertEquals(26_000L, players.pruneInactivePlayers(95_000))
        assertEquals(listOf(a), players)
    }

    @Test
    fun prunesAllMissedDeadlinesOnReturnAndAllowsRejoining() {
        val players = mutableListOf(player("a", 10), player("b", 20))
        assertNull(players.pruneInactivePlayers(180_000))
        assertEquals(0, players.size)

        players.add(player("a", 181_000))
        assertEquals(90_000L, players.pruneInactivePlayers(181_000))
        assertEquals("a", players.single().id)
    }
}
