package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import io.ktor.client.plugins.ResponseException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/leaderboard")
class LeaderboardController(
    private val gameResultService: GameResultService
) {
    /*
    @GetMapping
    fun getLeaderboard(): List<GameResult> =
        gameResultService.getGameResults().sortedWith(compareBy({ -it.score }, { it.id }))
    */
    //2.2.1 Sortierung
    /*
    @GetMapping
    fun getLeaderboard(): List<GameResult> {
        val list: List<GameResult> = gameResultService.getGameResults();
        return list.sortedWith(compareByDescending<GameResult> { it.score }.thenBy { it.timeInSeconds })
    }
     */
    //2.2.2 Zusätzliche Abfrage
    @GetMapping
    fun getLeaderboard(@RequestParam(required = false) rank: Int?): List<GameResult> {
        val list: List<GameResult> = gameResultService.getGameResults();

        if (rank == null) return list.sortedWith(compareByDescending<GameResult> { it.score }.thenBy { it.timeInSeconds })
        if (rank < 1 || rank > list.size) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "nicht verfügbarer Rank")
        }

        val from = rank - 1
        val to = minOf(list.size, from + 3)
        return list.subList(from, to)
    }
}