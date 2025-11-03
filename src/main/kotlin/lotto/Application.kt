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
    val amount = readPurchaseAmount()
    val price = 1000
    val lottoCnt = buyLotto(amount, price)
    val lottoTickets = generateLottoTickets(lottoCnt)

    val winningNumbers = readWinningNumbers()
    val bonusNum = readBonusNumber(winningNumbers)

    val results = checkWinningResults(lottoTickets, winningNumbers, bonusNum)
    printWinningStatistics(results, amount)
}

fun readPurchaseAmount(): Int {
    while (true) {
        try {
            println("구입금액을 입력해 주세요.")
            val input = readLine()
            requireNotNull(input) { "[ERROR] 입력이 비어있습니다." }
            val amount = input.toInt()
            validatePurchaseAmount(amount)
            return amount
        } catch (e: IllegalArgumentException) {
            println("[ERROR] 잘못된 입력입니다.")
        } catch (e: NumberFormatException) {
            println("[ERROR] 숫자 형식이 올바르지 않습니다.")
        }
    }
}

fun validatePurchaseAmount(amount: Int) {
    require(amount > 0) { "[ERROR] 구입 금액은 0보다 커야 합니다." }
    require(amount % 1000 == 0) { "[ERROR] 1,000원 단위로 입력해야 합니다." }
}

fun readWinningNumbers(): List<Int> {
    while (true) {
        try {
            println("당첨 번호를 입력해 주세요.")
            val input = readLine()
            requireNotNull(input) { "[ERROR] 입력이 비어있습니다." }
            val numbers = input.split(",").map { it.trim().toInt() }
            validateWinningNumbers(numbers)
            return numbers
        } catch (e: IllegalArgumentException) {
            println("[ERROR] 잘못된 입력입니다.")
        } catch (e: NumberFormatException) {
            println("[ERROR] 숫자 형식이 올바르지 않습니다.")
        }
    }
}

fun validateWinningNumbers(numbers: List<Int>) {
    require(numbers.size == 6) { "[ERROR] 로또 번호는 6개여야 합니다." }
    require(numbers.all { it in 1..45 }) { "[ERROR] 로또 번호는 1부터 45 사이의 숫자여야 합니다." }
    require(numbers.size == numbers.distinct().size) { "[ERROR] 로또 번호에 중복된 숫자가 있습니다." }
}

fun readBonusNumber(winningNumbers: List<Int>): Int {
    while (true) {
        try {
            println("보너스 번호를 입력해주세요.")
            val input = readLine()
            requireNotNull(input) { "[ERROR] 입력이 비어있습니다." }
            val bonusNumber = input.toInt()
            validateBonusNumber(bonusNumber, winningNumbers)
            return bonusNumber
        } catch (e: IllegalArgumentException) {
            println("[ERROR] 잘못된 입력입니다.")
        } catch (e: NumberFormatException) {
            println("[ERROR] 숫자 형식이 올바르지 않습니다.")
        }
    }
}

fun validateBonusNumber(bonusNumber: Int, winningNumbers: List<Int>) {
    require(bonusNumber in 1..45) { "[ERROR] 보너스 번호는 1부터 45 사이의 숫자여야 합니다." }
    require(bonusNumber !in winningNumbers) { "[ERROR] 당첨 번호에 보너스 번호가 있습니다." }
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
        val rank = lotto.determineRank(winningNumbers, bonusNumber)
        results[rankToIndex(rank)]++
    }
    
    return results
}

fun rankToIndex(rank: LottoRank): Int {
    return when (rank) {
        LottoRank.FIRST -> 0
        LottoRank.SECOND -> 1
        LottoRank.THIRD -> 2
        LottoRank.FOURTH -> 3
        LottoRank.FIFTH -> 4
        LottoRank.NONE -> 5
    }
}

fun printWinningStatistics(results: List<Int>, purchaseAmount: Int) {
    println("당첨 통계")
    println("---")
    printMatchResults(results)
    val totalPrize = calculateTotalEarnings(results)
    printTotalReturnRate(totalPrize, purchaseAmount)
}

fun printMatchResults(results: List<Int>) {
    println("3개 일치 (${LottoRank.FIFTH.prize.formatPrice()}원) - ${results[4]}개")
    println("4개 일치 (${LottoRank.FOURTH.prize.formatPrice()}원) - ${results[3]}개")
    println("5개 일치 (${LottoRank.THIRD.prize.formatPrice()}원) - ${results[2]}개")
    println("5개 일치, 보너스 볼 일치 (${LottoRank.SECOND.prize.formatPrice()}원) - ${results[1]}개")
    println("6개 일치 (${LottoRank.FIRST.prize.formatPrice()}원) - ${results[0]}개")
}

fun Int.formatPrice(): String {
    return String.format("%,d", this)
}

fun calculateTotalEarnings(results: List<Int>): Long {
    return (results[0] * LottoRank.FIRST.prize.toLong()) +
           (results[1] * LottoRank.SECOND.prize.toLong()) +
           (results[2] * LottoRank.THIRD.prize.toLong()) +
           (results[3] * LottoRank.FOURTH.prize.toLong()) +
           (results[4] * LottoRank.FIFTH.prize.toLong())
}

fun printTotalReturnRate(totalEarnings: Long, purchaseAmount: Int) {
    val returnRate = (totalEarnings.toDouble() / purchaseAmount) * 100
    println("총 수익률은 ${String.format("%.1f", returnRate)}%입니다.")
}