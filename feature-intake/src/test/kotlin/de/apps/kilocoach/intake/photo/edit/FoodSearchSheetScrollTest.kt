// Diese Testdatei prüft mit Robolectric und Compose-Test, dass sich das Sheet „Zutat hinzufügen“ beim Scrollen der Trefferliste nicht schließt.
// Eingaben sind ein fester FoodSheetState mit 60 Treffern und Wischgesten auf Liste und Titel; gezählt werden die Aufrufe von onDismiss.
// Sie sichert ListSheet (ListSheet.kt), das auch die Sheets für Getränke und Gerichte nutzen.
package de.apps.kilocoach.intake.photo.edit

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import de.apps.kilocoach.domain.food.FoodItem
import de.apps.kilocoach.intake.photo.FoodSheetState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class FoodSearchSheetScrollTest {
    @get:Rule val rule = createComposeRule()

    private var dismissed = 0
    private val items = (1..60).map { FoodItem("B$it", "Treffer $it", 100.0) }

    private fun show() {
        rule.setContent {
            MaterialTheme {
                FoodSearchSheet(FoodSheetState(null, "Treffer", items), {}, {}, {}, {}, {}, {}, onDismiss = { dismissed++ })
            }
        }
        rule.onNodeWithText("Treffer 1").assertIsDisplayed()
    }

    private val list get() = rule.onNode(hasScrollToIndexAction())

    @Test fun `Wischen nach unten am Listenanfang schliesst das Sheet nicht`() {
        show()
        list.performTouchInput { swipeDown(durationMillis = 100) }
        rule.waitForIdle()
        assertEquals(0, dismissed)
        rule.onNodeWithText("Treffer 1").assertIsDisplayed()
    }

    @Test fun `Schwung zurueck zum Listenanfang schliesst das Sheet nicht`() {
        show()
        list.performScrollToIndex(5)
        list.performTouchInput { swipeDown(durationMillis = 100) }
        rule.waitForIdle()
        assertEquals(0, dismissed)
        rule.onNodeWithText("Treffer 1").assertIsDisplayed()
    }

    @Test fun `Wischen nach oben scrollt die Liste und laesst das Sheet offen`() {
        show()
        list.performTouchInput { swipeUp(durationMillis = 100) }
        rule.waitForIdle()
        assertEquals(0, dismissed)
        rule.onNodeWithText("Treffer 1").assertDoesNotExist()
    }

    @Test fun `Wischen nach unten auf Titel und Suchfeld schliesst das Sheet nicht`() {
        show()
        for (text in listOf("Zutat hinzufügen", "Suche im BLS")) {
            rule.onNodeWithText(text).performTouchInput { swipeDown(startY = 0f, endY = 1500f, durationMillis = 100) }
            rule.waitForIdle()
        }
        assertEquals(0, dismissed)
    }
}
