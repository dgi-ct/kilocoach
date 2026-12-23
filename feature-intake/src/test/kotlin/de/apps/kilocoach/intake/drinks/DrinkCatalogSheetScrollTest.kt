// Diese Testdatei prüft mit Robolectric und Compose-Test, dass das Getränke-Sheet „Getränk im Katalog suchen“ beim Scrollen offen bleibt und sich über den Griff schließen lässt.
// Eingaben sind DrinkCatalogState-Werte; gewischt wird in beide Richtungen, auch schnell hintereinander in die laufende Bewegung hinein (Testuhr von Hand).
// Sie sichert DrinkCatalogSheet.kt zusammen mit ListSheet.kt.
package de.apps.kilocoach.intake.drinks

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import de.apps.kilocoach.domain.food.FoodItem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w384dp-h832dp-600dpi")
class DrinkCatalogSheetScrollTest {
    @get:Rule val rule = createComposeRule()

    private var state by mutableStateOf(DrinkCatalogState("ha"))
    private var open by mutableStateOf(true)
    private var dismissed = 0
    private val list get() = rule.onNode(hasScrollToIndexAction())

    private fun show() = rule.setContent {
        MaterialTheme { if (open) DrinkCatalogSheet(state, {}, {}, { dismissed++; open = false }) }
    }

    private fun foods(n: Int) = (1..n).map { FoodItem("B$it", "Treffer $it", 40.0) }

    private fun SemanticsNodeInteraction.dragDown() {
        performTouchInput { swipe(center, Offset(centerX, centerY + 2000f), 100) }
        rule.waitForIdle()
    }

    /** Material 3 federt nach einem Wischer über die Endlage; ein zweiter Wischer in diesem Moment schloss das Sheet. */
    @Test fun `Schnelles Scrollen nach unten laesst das Sheet offen`() {
        show()
        val closed = mutableListOf<Long>()
        for (gap in 240L..336L step 16) { // ohne den Schutz schließt es bei 288 ms
            dismissed = 0
            rule.mainClock.autoAdvance = true
            open = false
            rule.waitForIdle()
            state = DrinkCatalogState("ha", foods(3))
            open = true
            rule.waitForIdle()
            rule.mainClock.autoAdvance = false
            state = DrinkCatalogState("ha", foods(60))
            rule.mainClock.advanceTimeBy(48)
            repeat(5) {
                if (dismissed == 0) list.performTouchInput { swipe(center, Offset(centerX, centerY - 400f), 60) }
                rule.mainClock.advanceTimeBy(gap)
            }
            rule.mainClock.advanceTimeBy(3000)
            if (dismissed > 0) closed += gap
        }
        assertEquals(emptyList(), closed, "geschlossen bei diesen Abständen in ms")
    }

    @Test fun `Ziehen nach unten auf Liste Suchfeld und Titel laesst das Sheet offen`() {
        show()
        for (n in listOf(3, 60)) {
            state = DrinkCatalogState("ha", foods(n))
            rule.waitForIdle()
            list.dragDown()
            rule.onNodeWithText("Suche im BLS").dragDown()
            rule.onNodeWithText("Getränk im Katalog suchen").dragDown()
            assertEquals(0, dismissed, "geschlossen bei $n Treffern")
        }
    }

    @Test fun `Ziehen am Griff schliesst das Sheet`() {
        show()
        rule.onNodeWithContentDescription("Drag handle").dragDown()
        assertEquals(1, dismissed)
    }
}
