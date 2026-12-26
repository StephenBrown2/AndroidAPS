package app.aaps.pump.omnipod.dash.ui.compose

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.plus

/** The pod's code for the printed prefix "PD1U", the only one seen next to its printed lot. */
private const val PREFIX_CODE_PD1U = 33L

/**
 * The lot as it is printed on a Dash pod, for example "PD1U06272611", or null when [lotNumber] does not fit the known
 * format. Insulet asks for the printed lot when a pod is replaced, but the pod sends it packed into 32 bits:
 * prefix code (10 bits), year (6), day of the year (9) and two last digits (3 and 4). The label has the date as MMDDYY.
 *
 * Found by comparing pods with their labels, not from a document of Insulet.
 * shortcut: the two last digits are only checked for "11", update when a pod with other digits is seen.
 */
internal fun printedLotNumber(lotNumber: Long): String? {
    if (lotNumber shr 22 != PREFIX_CODE_PD1U) return null
    val year = 2000 + (lotNumber shr 16 and 0x3F).toInt()
    val dayOfYear = (lotNumber shr 7 and 0x1FF).toInt()
    val lastDigits = (lotNumber and 0x7F).toString(16).padStart(2, '0')
    val date = LocalDate(year, 1, 1).plus(dayOfYear - 1, DateTimeUnit.DAY)
    if (date.year != year || !lastDigits.all { it.isDigit() }) return null
    return "PD1U" + listOf(date.month.number, date.day, year % 100).joinToString("") { it.toString().padStart(2, '0') } + lastDigits
}
