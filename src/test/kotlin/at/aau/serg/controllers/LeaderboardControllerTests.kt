package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.mockito.Mockito.`when` as whenever // when is a reserved keyword in Kotlin

class LeaderboardControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: LeaderboardController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = LeaderboardController(mockedService)
    }

    @Test
    fun test_getLeaderboard_correctScoreSorting() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 15, 10.0)
        val third = GameResult(3, "third", 10, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(first, res[0])
        assertEquals(second, res[1])
        assertEquals(third, res[2])
    }

    @Test
    fun test_getLeaderboard_sameScore_CorrectIdSorting() {
        val first = GameResult(1, "first", 20, 10.0)
        val second = GameResult(2, "second", 20, 15.0)
        val third = GameResult(3, "third", 20, 20.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res: List<GameResult> = controller.getLeaderboard(null)

        verify(mockedService).getGameResults()
        assertEquals(3, res.size)
        assertEquals(first, res[0])
        assertEquals(second, res[1])
        assertEquals(third, res[2])
    }

    @Test
    fun test_getLeaderboard_rankInvalid_tooSmall_throws400() {
        val first = GameResult(1, "first", 20, 10.0)
        whenever(mockedService.getGameResults()).thenReturn(listOf(first))

        val ex = assertFailsWith<ResponseStatusException> {
            controller.getLeaderboard(0)
        }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun test_getLeaderboard_rankInvalid_tooLarge_throws400() {
        val first = GameResult(1, "first", 20, 10.0)
        whenever(mockedService.getGameResults()).thenReturn(listOf(first))

        val ex = assertFailsWith<ResponseStatusException> {
            controller.getLeaderboard(2)
        }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun test_getLeaderboard_rankReturnsSubList_fromRankToRankPlus2() {
        // dein Code: from = rank-1, to = minOf(size, from+3) => max. 3 Einträge: rank..rank+2
        val a = GameResult(1, "a", 30, 5.0)
        val b = GameResult(2, "b", 25, 5.0)
        val c = GameResult(3, "c", 20, 5.0)
        val d = GameResult(4, "d", 15, 5.0)
        val e = GameResult(5, "e", 10, 5.0)

        val list = listOf(a, b, c, d, e)
        whenever(mockedService.getGameResults()).thenReturn(list)

        val res = controller.getLeaderboard(2) // rank=2 -> from=1 -> gibt b,c,d

        verify(mockedService).getGameResults()
        assertEquals(listOf(b, c, d), res)
    }

}