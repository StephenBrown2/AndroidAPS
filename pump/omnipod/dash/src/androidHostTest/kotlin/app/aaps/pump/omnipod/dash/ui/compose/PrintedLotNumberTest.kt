package app.aaps.pump.omnipod.dash.ui.compose

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

internal class PrintedLotNumberTest {

    /** Two real lots, read from the pod and from its label. */
    @Test
    fun realPodsGiveTheLotOnTheirLabel() {
        assertThat(printedLotNumber(140146577L)).isEqualTo("PD1U08272611")
        assertThat(printedLotNumber(140138769L)).isEqualTo("PD1U06272611")
    }

    @Test
    fun aLeapYearHas366Days() {
        assertThat(printedLotNumber(lot(year = 28, dayOfYear = 366))).isEqualTo("PD1U12312811")
        assertThat(printedLotNumber(lot(year = 26, dayOfYear = 366))).isNull()
    }

    @Test
    fun aLotThatDoesNotFitTheFormatIsNotGuessed() {
        assertThat(printedLotNumber(135556289L)).isNull() // a pod from 2020, with another prefix code
        assertThat(printedLotNumber(lot(dayOfYear = 0))).isNull()
        assertThat(printedLotNumber(lot(lastDigits = 0x1A))).isNull()
        assertThat(printedLotNumber(0L)).isNull()
    }

    private fun lot(year: Long = 26, dayOfYear: Long = 178, lastDigits: Long = 0x11): Long =
        (33L shl 22) or (year shl 16) or (dayOfYear shl 7) or lastDigits
}
