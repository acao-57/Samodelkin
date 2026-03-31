package edu.csci448.examples.samodelkin.ui.navigation.specs

import android.content.Intent
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import edu.csci448.examples.samodelkin.ui.details.SamodelkinCharacterDetailScreen
import edu.csci448.examples.samodelkin.ui.viewmodel.DetailViewModel
import edu.csci448.examples.samodelkin.ui.viewmodel.ListViewModel
import edu.csci448.examples.samodelkin.ui.viewmodel.SamodelkinViewModelFactory
import edu.csci448.examples.samodelkin.ui.viewmodel.intent.DetailIntent
import java.util.UUID
import edu.csci448.examples.samodelkin.R
import edu.csci448.examples.samodelkin.ui.viewmodel.collectInLaunchedEffect
import edu.csci448.examples.samodelkin.ui.viewmodel.effect.DetailEffect

data object DetailScreenSpec : IScreenSpec {
    private const val LOG_TAG = "448.DetailScreenSpec"

    private const val ROUTE_BASE = "detail"
    private const val ARG_UUID_NAME = "uuid"

    private fun buildFullRoute(argVal: String): String {
        var fullRoute = ROUTE_BASE
        if(argVal == ARG_UUID_NAME) {
            fullRoute += "/{$argVal}"
            Log.d(LOG_TAG, "Built base route $fullRoute")
        } else {
            fullRoute += "/$argVal"
            Log.d(LOG_TAG, "Built specific route $fullRoute")
        }
        return fullRoute
    }
    override val title = R.string.app_name
    override val route = buildFullRoute(ARG_UUID_NAME)

    override val arguments: List<NamedNavArgument> = listOf(
        navArgument(ARG_UUID_NAME) {
            type = NavType.StringType
        }
    )

    override fun buildRoute(vararg args: String?): String = buildFullRoute(args[0] ?: ARG_UUID_NAME)

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun TopAppBarActions(
        navController: NavHostController,
        navBackStackEntry: NavBackStackEntry?
    ) {
        val navBackStackEntry = navBackStackEntry?: return
        val context = LocalContext.current
        val resources = LocalResources.current
        val viewModel = ViewModelProvider(
            store = navBackStackEntry.viewModelStore,
            factory = SamodelkinViewModelFactory(),
            defaultCreationExtras = SamodelkinViewModelFactory.creationExtras(
                navBackStackEntry.defaultViewModelCreationExtras,
                context
            )
        )[DetailViewModel::class]
        val (state, dispatcher, effects) = viewModel.use(navBackStackEntry)
//        val argUUID = UUID.fromString(navBackStackEntry.arguments?.getString("uuid"))

        var showDialog by remember { mutableStateOf(false)}



        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Delete Character") },
                text = { Text("Are you sure you want to delete this character?") },
                confirmButton = {
                    TextButton(onClick = {
//                        dispatcher.invoke(DetailIntent.DeleteCharacterByUUID(argUUID))
                        dispatcher.invoke(DetailIntent.DeleteCharacter(state.character!!))
                        showDialog = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                }
            )
        }

        IconButton(
            onClick = {
                val action = Intent(Intent.ACTION_SEND)
                action.type = "text/plain"
                action.putExtra(Intent.EXTRA_SUBJECT, "Checkout my new SamodelkinCharacter!")
                action.putExtra(Intent.EXTRA_TEXT, resources.getString(
                    R.string.send_character_msg_formatter,
                    state.character!!.name,
                    state.character.race,
                    state.character.profession)
                )
            val intent = Intent.createChooser(action, "Share Samodelkin Character")
            context.startActivity(intent)
            }
        ) {
            Image(
                painter = painterResource(id = R.drawable.share),
                contentDescription = "Share",
                colorFilter = ColorFilter.tint(Color.Black)
            )
        }

        IconButton(
//            onClick = { dispatcher.invoke(DetailIntent.DeleteCharacterByUUID(argUUID)) },
            onClick = {showDialog = true},
            enabled = state.character != null
        ) {
            Image(
                painter = painterResource(id = R.drawable.delete_forever),
                contentDescription = stringResource(id = R.string.menu_delete_character_desc)
            )
        }
    }

    @Composable
    override fun Content(
        modifier: Modifier,
        navController: NavHostController,
        navBackStackEntry: NavBackStackEntry,
        snackbarHostState: SnackbarHostState
    ) {
        val context = LocalContext.current

        val viewModel = ViewModelProvider(
            store = navBackStackEntry.viewModelStore,
            factory = SamodelkinViewModelFactory(),
            defaultCreationExtras = SamodelkinViewModelFactory.creationExtras(
                navBackStackEntry.defaultViewModelCreationExtras,
                context
            )
        )[DetailViewModel::class]
        val (state, dispatcher, effects) = viewModel.use(navBackStackEntry)

        val argUUID = UUID.fromString(navBackStackEntry.arguments?.getString("uuid"))
        LaunchedEffect(Unit) {
            dispatcher.invoke(DetailIntent.LoadCharacter(argUUID))
        }

        effects.collectInLaunchedEffect {
            when(it)
            {
                is DetailEffect.DeleteFailed -> { }
                is DetailEffect.DeleteSucceeded -> {
                    navController.navigateUp()
                    snackbarHostState.showSnackbar(
                        "Character deleted!",
                        duration = SnackbarDuration.Short
                    )
                }
                null -> { }
            }
        }

        if(state.character != null) {
            SamodelkinCharacterDetailScreen(character = state.character)
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.width(64.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
    }
}