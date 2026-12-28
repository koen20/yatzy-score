package nl.koenhabets.yahtzeescore.model

import kotlinx.serialization.json.JsonObject

data class PlayerItem(
    val id: String,
    var name: String?,
    var score: Int?,
    var fullScore: JsonObject?,
    // Local elapsed time in milliseconds when this score was received.
    var lastUpdate: Long,
    val isLocal: Boolean,
    var game: String?
) : Comparable<PlayerItem> {
    override fun compareTo(other: PlayerItem): Int {
        other.score?.let {
            this.score?.let { scoreThis ->
                return it.compareTo(scoreThis)
            }
        }
        return 0
    }

    /*    val scoreCount: Int
            get() {
                var count = 0
                for (i in 0..13) {
                    var d = i
                    if (d > 6) {
                        d = i + 15
                    }
                    try {
                        if (fullScore.has(d.toString())) {
                            if (fullScore.getString(d.toString()) != "") {
                                count++
                            }
                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
                return count
            }*/
}

// Multiplayer sends a score every 30 seconds, even if it hasn't changed.
private const val PLAYER_TIMEOUT_MS = 90_000L

/** Remove stale rows and return the delay until the next expiry, or null if none remain. */
internal fun MutableList<PlayerItem>.pruneInactivePlayers(now: Long): Long? {
    removeAll { !it.isLocal && now - it.lastUpdate >= PLAYER_TIMEOUT_MS }
    val oldest = asSequence().filterNot { it.isLocal }.minOfOrNull { it.lastUpdate } ?: return null
    return PLAYER_TIMEOUT_MS - (now - oldest)
}
