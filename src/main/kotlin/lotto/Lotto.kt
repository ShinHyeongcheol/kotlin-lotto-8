package lotto

class Lotto(private val numbers: List<Int>) {
    init {
        require(numbers.size == 6) { "[ERROR] 로또 번호는 6개여야 합니다." }
    }

    fun getNumbers(): List<Int> {
        return numbers
    }

    fun countMatchNumbers(winningNumbers: List<Int>): Int {
        return numbers.intersect(winningNumbers.toSet()).size
    }

    fun hasBonusNumber(bonusNumber: Int): Boolean {
        return numbers.contains(bonusNumber)
    }

    fun determineRank(winningNumbers: List<Int>, bonusNumber: Int): LottoRank {
        val matchCount = countMatchNumbers(winningNumbers)
        val hasBonus = hasBonusNumber(bonusNumber)

        return when {
            matchCount == 6 -> LottoRank.FIRST
            matchCount == 5 && hasBonus -> LottoRank.SECOND
            matchCount == 5 -> LottoRank.THIRD
            matchCount == 4 -> LottoRank.FOURTH
            matchCount == 3 -> LottoRank.FIFTH
            else -> LottoRank.NONE
        }
    }

    override fun toString(): String {
        return numbers.toString()
    }
}
