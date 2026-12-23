// Diese Datei zeigt das Sheet „Getränk im Katalog suchen“ der Getränkeverwaltung (D-106): Suchfeld und Trefferliste (Name, kcal/100 g), Tippen wählt; die Liste scrollt für sich, Titel und Suchfeld bleiben oben.
// Der Zustand (Suchtext, Treffer) liegt in DrinkTypeListViewModel (DrinkCatalogState); DrinkTypeListScreen öffnet das Sheet aus dem Bearbeiten-Dialog.
// Es nutzt ListSheet sowie FoodSearchField und FoodResultList aus photo/edit, hat aber weder Gramm- noch Eigenwert-Feld.
package de.apps.kilocoach.intake.drinks

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.apps.kilocoach.domain.food.FoodItem
import de.apps.kilocoach.intake.ListSheet
import de.apps.kilocoach.intake.R
import de.apps.kilocoach.intake.photo.edit.FoodResultList
import de.apps.kilocoach.intake.photo.edit.FoodSearchField

@Composable
internal fun DrinkCatalogSheet(state: DrinkCatalogState, onQuery: (String) -> Unit, onPick: (FoodItem) -> Unit, onDismiss: () -> Unit) {
    ListSheet(onDismiss) {
        Text(stringResource(R.string.drink_types_catalog_title), style = MaterialTheme.typography.titleMedium)
        FoodSearchField(state.query, onQuery)
        FoodResultList(state.results, state.query, selectedCode = null, onPick = onPick, modifier = Modifier.weight(1f, fill = false))
    }
}
