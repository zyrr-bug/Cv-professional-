package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.TemplateCatalog
import com.example.ui.CvStudioViewModel
import com.example.ui.UiEvent
import com.example.ui.screens.CvEditorScreen
import com.example.ui.screens.CvPreviewScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.FolioCvTheme

private object Routes {
    const val HOME = "home"
    const val TEMPLATES = "templates"
    const val EDITOR = "editor/{cvId}"
    const val PREVIEW = "preview/{cvId}"

    fun editor(cvId: Long) = "editor/$cvId"
    fun preview(cvId: Long) = "preview/$cvId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FolioCvTheme {
                FolioCvRootApp()
            }
        }
    }
}

@Composable
fun FolioCvRootApp(
    viewModel: CvStudioViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val cvs by viewModel.cvs.collectAsStateWithLifecycle()
    val customTemplates by viewModel.customTemplates.collectAsStateWithLifecycle()
    val allTemplates by viewModel.allTemplates.collectAsStateWithLifecycle()
    val editorCv by viewModel.editorCv.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is UiEvent.OpenEditor -> navController.navigate(Routes.editor(event.cvId))
                is UiEvent.OpenPreview -> navController.navigate(Routes.preview(event.cvId))
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = currentRoute == Routes.HOME || currentRoute == Routes.TEMPLATES
    val isExpandedWidth = LocalConfiguration.current.screenWidthDp >= 600

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showTopLevelNav && !isExpandedWidth) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                if (currentRoute == Routes.HOME) Icons.Filled.Description else Icons.Outlined.Description,
                                contentDescription = stringResource(R.string.nav_my_cvs)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_my_cvs)) },
                        modifier = Modifier.testTag("nav_home_tab")
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.TEMPLATES,
                        onClick = {
                            navController.navigate(Routes.TEMPLATES) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                if (currentRoute == Routes.TEMPLATES) Icons.Filled.GridView else Icons.Outlined.GridView,
                                contentDescription = stringResource(R.string.nav_templates)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_templates)) },
                        modifier = Modifier.testTag("nav_templates_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showTopLevelNav && isExpandedWidth) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NavigationRailItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                if (currentRoute == Routes.HOME) Icons.Filled.Description else Icons.Outlined.Description,
                                contentDescription = stringResource(R.string.nav_my_cvs)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_my_cvs)) }
                    )
                    NavigationRailItem(
                        selected = currentRoute == Routes.TEMPLATES,
                        onClick = {
                            navController.navigate(Routes.TEMPLATES) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                if (currentRoute == Routes.TEMPLATES) Icons.Filled.GridView else Icons.Outlined.GridView,
                                contentDescription = stringResource(R.string.nav_templates)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_templates)) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            cvs = cvs,
                            templates = allTemplates,
                            onCreateBlank = { viewModel.createNewCvAndOpen(useSample = false) },
                            onCreateSample = { viewModel.createNewCvAndOpen(useSample = true) },
                            onEditCv = { cvId -> navController.navigate(Routes.editor(cvId)) },
                            onPreviewCv = { cvId -> navController.navigate(Routes.preview(cvId)) },
                            onSharePdf = { cv -> viewModel.generateAndSharePdf(context, cv) },
                            onDuplicateCv = { cv -> viewModel.duplicateCv(cv) },
                            onDeleteCv = { cv -> viewModel.deleteCv(cv) },
                            onBrowseTemplates = {
                                navController.navigate(Routes.TEMPLATES) {
                                    popUpTo(Routes.HOME)
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(Routes.TEMPLATES) {
                        TemplatesScreen(
                            builtInTemplates = TemplateCatalog.builtInTemplates,
                            customTemplates = customTemplates,
                            onUploadTemplateFile = { uri -> viewModel.importTemplateFile(uri) },
                            onCreateCustomTemplate = { name, layout, font, hex, headerUri, showPhoto ->
                                viewModel.createCustomTemplate(name, layout, font, hex, headerUri, showPhoto)
                            },
                            onDeleteCustomTemplate = { template -> viewModel.deleteCustomTemplate(template) },
                            onShareTemplateJson = { template -> viewModel.shareTemplateJson(context, template) },
                            onUseTemplate = { template, useSample ->
                                viewModel.createNewCvAndOpen(
                                    useSample = useSample,
                                    templateId = template.id,
                                    accentHex = template.defaultAccentHex
                                )
                            }
                        )
                    }

                    composable(
                        route = Routes.EDITOR,
                        arguments = listOf(navArgument("cvId") { type = NavType.LongType })
                    ) { entry ->
                        val cvId = entry.arguments?.getLong("cvId") ?: 0L
                        LaunchedEffect(cvId) {
                            viewModel.loadCvIntoEditor(cvId)
                        }
                        CvEditorScreen(
                            cv = editorCv,
                            templates = allTemplates,
                            onUpdateCv = viewModel::updateEditorCv,
                            onPickPhoto = viewModel::importProfilePhoto,
                            onRemovePhoto = viewModel::removeProfilePhoto,
                            onUpsertExperience = viewModel::upsertExperience,
                            onRemoveExperience = viewModel::removeExperience,
                            onUpsertEducation = viewModel::upsertEducation,
                            onRemoveEducation = viewModel::removeEducation,
                            onAddSkill = viewModel::addSkill,
                            onRemoveSkill = viewModel::removeSkill,
                            onAddLanguage = viewModel::addLanguage,
                            onRemoveLanguage = viewModel::removeLanguage,
                            onUpsertCertification = viewModel::upsertCertification,
                            onRemoveCertification = viewModel::removeCertification,
                            onUpsertProject = viewModel::upsertProject,
                            onRemoveProject = viewModel::removeProject,
                            onSelectTemplate = viewModel::applyTemplateToEditor,
                            onSaveOnly = { viewModel.saveEditorCv(openPreviewAfter = false) },
                            onSaveAndPreview = { viewModel.saveEditorCv(openPreviewAfter = true) },
                            onNavigateToUploadTemplates = {
                                viewModel.saveEditorCv(openPreviewAfter = false)
                                navController.navigate(Routes.TEMPLATES)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.PREVIEW,
                        arguments = listOf(navArgument("cvId") { type = NavType.LongType })
                    ) { entry ->
                        val cvId = entry.arguments?.getLong("cvId") ?: 0L
                        val previewCv = cvs.firstOrNull { it.id == cvId } ?: editorCv
                        CvPreviewScreen(
                            cv = previewCv,
                            templates = allTemplates,
                            isBusy = isBusy,
                            onSelectTemplate = { tpl -> viewModel.applyTemplateAndSave(previewCv, tpl) },
                            onSelectAccent = { hex -> viewModel.updateAccentAndSave(previewCv, hex) },
                            onEditCv = {
                                navController.navigate(Routes.editor(previewCv.id)) {
                                    launchSingleTop = true
                                }
                            },
                            onSharePdf = { viewModel.generateAndSharePdf(context, previewCv) },
                            onSavePdfToUri = { uri -> viewModel.savePdfToUserUri(context, previewCv, uri) },
                            onOpenPdf = { viewModel.generateAndOpenPdf(context, previewCv) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
