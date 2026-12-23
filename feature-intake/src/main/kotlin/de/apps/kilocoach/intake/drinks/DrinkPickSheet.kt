// Diese Datei zeigt das Sheet „Getränk hinzufügen“ im Reiter Getränke (D-110): Titel, Suchfeld und alphabetische Liste der übrigen Getränke mit Name und kcal/l.
// Die Suche ist ein einfacher Teiltext-Filter über den Namen ohne Groß-/Kleinschreibung; ein Tipp ruft onPick auf und schließt das Sheet. DrinksTab öffnet es mit DrinksUiState.addable.
// Das Suchfeld ist FoodSearchField aus photo/edit, wie im DrinkCatalogSheet; Scrollen in der Liste schließt das Sheet nicht (ListSheet).
package de.apps.kilocoach.intake.drinks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.apps.kilocoach.domain.model.DrinkType
import de.apps.kilocoach.intake.ListSheet
import de.apps.kilocoach.intake.R
import de.apps.kilocoach.intake.photo.edit.FoodSearchField

@Composable
internal fun DrinkPickSheet(types: List<DrinkType>, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val shown = types.filter { it.name.contains(query.trim(), ignoreCase = true) }
    ListSheet(onDismiss) {
        Text(stringResource(R.string.drinks_pick_title), style = MaterialTheme.typography.titleMedium)
        FoodSearchField(query, { query = it }, stringResource(R.string.drinks_pick_search))
        LazyColumn(Modifier.weight(1f, fill = false)) {
            items(shown, key = { it.id }) { type ->
                ListItem(
                    modifier = Modifier.clickable {
                        onPick(type.id)
                        onDismiss()
                    },
                    headlineContent = { Text(type.name) },
                    supportingContent = { Text(stringResource(R.string.drinks_pick_kcal, type.kcalPerLiter)) },
                )
            }
        }
    }
}
