// Diese Datei zeigt das Sheet „Gericht hinzufügen“ im Modus „Liste“ (D-113): Titel, Suchfeld und alphabetische Liste der Nicht-Favoriten mit Herkunftssymbol, Name, kcal und Stern.
// Die Gerichte und der Suchtext kommen aus DishListViewModel (über DishList); ein Tipp auf die Zeile ruft onPick (Eintrag für den Tag) auf und schließt das Sheet, der Stern macht das Gericht zum Favoriten.
// Aufbau, Suchfeld (FoodSearchField) und Scrollverhalten (ListSheet) wie DrinkPickSheet.
package de.apps.kilocoach.intake.dishes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.apps.kilocoach.domain.model.Dish
import de.apps.kilocoach.intake.ListSheet
import de.apps.kilocoach.intake.OriginIcon
import de.apps.kilocoach.intake.R
import de.apps.kilocoach.intake.photo.edit.FoodSearchField
import de.apps.kilocoach.intake.toOriginIcon
import de.apps.kilocoach.ui.components.KcalText

@Composable
internal fun DishPickSheet(
    dishes: List<Dish>,
    search: String,
    onSearchChange: (String) -> Unit,
    onPick: (Dish) -> Unit,
    onToggleFavorite: (Dish) -> Unit,
    onDismiss: () -> Unit,
) {
    ListSheet(onDismiss) {
        Text(stringResource(R.string.intake_dish_pick), style = MaterialTheme.typography.titleMedium)
        FoodSearchField(search, onSearchChange, stringResource(R.string.intake_dish_pick_search))
        LazyColumn(Modifier.weight(1f, fill = false)) {
            items(dishes, key = { it.id }) { dish ->
                ListItem(
                    modifier = Modifier.clickable {
                        onPick(dish)
                        onDismiss()
                    },
                    leadingContent = { OriginIcon(dish.origin.toOriginIcon()) },
                    headlineContent = { Text(dish.name) },
                    supportingContent = { KcalText(dish.kcal) },
                    trailingContent = { DishStarButton(dish, onToggleFavorite) },
                )
            }
        }
    }
}
