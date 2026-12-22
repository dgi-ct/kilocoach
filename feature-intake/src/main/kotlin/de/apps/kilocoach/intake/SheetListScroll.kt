// Diese Datei enthält Modifier.keepSheetOpen für Listen in einem ModalBottomSheet: Scrollen in der Liste schließt das Sheet nicht mehr.
// Eingaben sind die Wischbewegungen, die die Liste an ihrem Anfang übrig lässt; ohne den Modifier zieht Material 3 damit das Sheet zu.
// Genutzt wird er von FoodResultList (photo/edit/FoodSearchSheet, drinks/DrinkCatalogSheet), drinks/DrinkPickSheet und dishes/DishPickSheet.
package de.apps.kilocoach.intake

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity

/** Verbraucht den Rest einer Abwärtsbewegung (Ziehen und Schwung), bevor er das Sheet erreicht. */
private object ConsumeDownwardRest : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        Offset(0f, available.y.coerceAtLeast(0f))

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
        Velocity(0f, available.y.coerceAtLeast(0f))
}

/** Für die Liste im Sheet; Titel, Griff, Zurück und Tippen daneben schließen es weiterhin. */
internal fun Modifier.keepSheetOpen(): Modifier = nestedScroll(ConsumeDownwardRest)
