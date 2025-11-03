package lotto

import camp.nextstep.edu.missionutils.Console.readLine
import camp.nextstep.edu.missionutils.Randoms

enum class LottoRank(val prize: Int) {
    FIRST(2_000_000_000),
    SECOND(30_000_000),
    THIRD(1_500_000),
    FOURTH(50_000),
    FIFTH(5_000),
    NONE(0),
}

fun main() {
    println("구입금액을 입력해 주세요.")
    val amount = readLine().toInt()
    val price = 1000
    val lottoCnt = buyLotto(amount, price)
    val lottoTickets = generateLottoTickets(lottoCnt)

    println("당첨 번호를 입력해 주세요.")
    val winningNum = readLine()
    val numList = winningNum.split(",").map { it.toInt() }

    println("보너스 번호를 입력해주세요.")
    val bonusNum = readLine().toInt()

    val results = checkWinningResults(lottoTickets, numList, bonusNum)
}

fun buyLotto(amount: Int, price: Int): Int {
    return amount / price
}

fun pickLottoNumbers(): Lotto {
    return Lotto(Randoms.pickUniqueNumbersInRange(1, 45, 6).sorted())
}

fun generateLottoTickets(count: Int): List<Lotto> {
    println("${count}개를 구매했습니다.")
    val lottoTickets = mutableListOf<Lotto>()

    repeat(count) {
        val lotto = pickLottoNumbers()
        println(lotto.toString())
        lottoTickets.add(lotto)
    }

    return lottoTickets
}

fun checkWinningResults(lottoTickets: List<Lotto>, winningNumbers: List<Int>, bonusNumber: Int): List<Int> {
    val results = mutableListOf(0, 0, 0, 0, 0, 0)
    
    lottoTickets.forEach { lotto ->
        val rank = determineLottoRank(lotto, winningNumbers, bonusNumber)
        results[rank]++
    }
    
    return results
}

fun determineLottoRank(lotto: Lotto, winningNumbers: List<Int>, bonusNumber: Int): Int {
    val lottoNumbers = lotto.getNumbers()
    val matchCount = lottoNumbers.intersect(winningNumbers.toSet()).size
    val hasBonus = lottoNumbers.contains(bonusNumber)
    
    return when {
        matchCount == 6 -> 0
        matchCount == 5 && hasBonus -> 1
        matchCount == 5 -> 2
        matchCount == 4 -> 3
        matchCount == 3 -> 4
        else -> 5
    }
}
