package uz.arabify.ui.screens.dictionary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import uz.arabify.data.LocalWordRepository
import uz.arabify.domain.model.Word
import uz.arabify.ui.components.AppTextField
import uz.arabify.ui.components.ArabicText
import uz.arabify.ui.components.HorizontalLine
import uz.arabify.ui.components.PageHeader
import uz.arabify.ui.components.Pill
import uz.arabify.ui.components.SecondaryButton
import uz.arabify.ui.components.SoundButton
import uz.arabify.ui.components.card
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.ArabifyTheme
import uz.arabify.ui.theme.TextStyles

/** "Lug'at": oddiy qidiriladigan so'zlar ro'yxati. */
@Composable
fun DictionaryScreen(viewModel: DictionaryViewModel = viewModel()) {
    DictionaryContent(
        state = viewModel.uiState,
        onQueryChange = viewModel::onQueryChange,
        onCategoryClick = viewModel::onCategoryClick,
        onWordClick = viewModel::onWordClick,
        onSoundClick = viewModel::onSoundClick,
        onReset = viewModel::onResetClick,
    )
}

@Composable
fun DictionaryContent(
    state: DictionaryUiState,
    onQueryChange: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onWordClick: (Word) -> Unit,
    onSoundClick: (Word) -> Unit,
    onReset: () -> Unit,
) {
    val colors = AppTheme.colors
    val words = state.visibleWords

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        PageHeader(title = "Lug'at") {
            Text(text = "${state.allWords.size} so'z", style = TextStyles.mono.copy(fontSize = 12.sp), color = colors.textSecondary)
        }

        AppTextField(
            value = state.query,
            onValueChange = onQueryChange,
            placeholder = "So'z qidiring: kitob, kitāb yoki كتاب",
            leadingSearchIcon = true,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(wordCategories) { (key, name) ->
                Pill(text = name, selected = state.category == key, onClick = { onCategoryClick(key) })
            }
        }
        HorizontalLine()

        if (words.isEmpty()) {
            EmptyResult(onReset = onReset)
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(words) { word ->
                    WordRow(
                        word = word,
                        isOpen = state.openWord == word,
                        onClick = { onWordClick(word) },
                        onSound = { onSoundClick(word) },
                    )
                    HorizontalLine()
                }
            }
        }
    }
}

/** Bitta so'z qatori. Bosilsa, ostida misol ibora ochiladi. */
@Composable
private fun WordRow(word: Word, isOpen: Boolean, onClick: () -> Unit, onSound: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isOpen) colors.soft else colors.background),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = word.meaning, style = TextStyles.bodyBold, color = colors.text)
                    Text(text = word.transliteration, style = TextStyles.mono.copy(fontSize = 12.sp), color = colors.textSecondary)
                }
                ArabicText(text = word.arabic, size = 26.sp)
            }
            SoundButton(onClick = onSound, size = 40.dp, modifier = Modifier.padding(start = 8.dp))
        }

        if (isOpen) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .card()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = word.exampleMeaning, style = TextStyles.small, color = colors.text, modifier = Modifier.weight(1f))
                    ArabicText(text = word.exampleArabic, size = 22.sp)
                }
                Text(text = "Bo'lim: ${categoryName(word.category)}", style = TextStyles.caption.copy(fontSize = 12.sp), color = colors.textSecondary)
            }
        }
    }
}

/** Hech narsa topilmaganda. */
@Composable
private fun EmptyResult(onReset: () -> Unit) {
    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Bu so'z lug'atda hali yo'q. Boshqa yozilishini sinab ko'ring yoki bo'limni o'zgartiring.",
            style = TextStyles.small,
            color = AppTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        SecondaryButton(text = "Qidiruvni tozalash", onClick = onReset, height = 48.dp)
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun DictionaryPreview() {
    val words = LocalWordRepository().getAllWords()
    ArabifyTheme {
        DictionaryContent(
            state = DictionaryUiState(allWords = words, openWord = words[0]),
            onQueryChange = {}, onCategoryClick = {}, onWordClick = {}, onSoundClick = {}, onReset = {},
        )
    }
}
