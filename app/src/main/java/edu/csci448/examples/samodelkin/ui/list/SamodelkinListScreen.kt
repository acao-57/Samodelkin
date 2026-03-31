package edu.csci448.examples.samodelkin.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.csci448.examples.samodelkin.R
import edu.csci448.examples.samodelkin.data.SamodelkinCharacter
import edu.csci448.examples.samodelkin.ui.common.SamodelkinButton
import edu.csci448.examples.samodelkin.ui.list.components.SamodelkinCharacterListItem
import edu.csci448.examples.samodelkin.util.SamodelkinCharacterGenerator

@Composable
fun SamodelkinListScreen(
    modifier: Modifier = Modifier,
    characterList: List<SamodelkinCharacter>,
    onSelectCharacter: (SamodelkinCharacter?) -> Unit
) {
    if (characterList.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center

            ) {
            Text(
                modifier = Modifier,
                textAlign = TextAlign.Center,
                text = "There are no characters stored in your codex.",
                fontSize = 22.sp
            )
            SamodelkinButton(
                text = "Add New Character",
                onClick = { onSelectCharacter(null) }
            )
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            items(characterList) { character ->
                SamodelkinCharacterListItem(
                    character = character,
                    onSelectCharacter = onSelectCharacter
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSamodelkinListScreen() {
    val characters: MutableList<SamodelkinCharacter> = mutableListOf()
    repeat(13) {
        characters += SamodelkinCharacterGenerator.generateRandomCharacter()
    }
    SamodelkinListScreen(
        characterList = characters,
        onSelectCharacter = {}
    )
}