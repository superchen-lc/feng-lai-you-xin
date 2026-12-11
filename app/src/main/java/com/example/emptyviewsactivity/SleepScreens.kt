package com.example.emptyviewsactivity

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RuleHomeScreen(
    source: String,
    keyword: String,
    selectedActions: List<String>,
    options: SleepRuleOptions,
    hasUnsavedChanges: Boolean,
    canPostNotifications: Boolean,
    dndAccess: Boolean,
    onOptionsChange: (SleepRuleOptions) -> Unit,
    sourceApps: List<Pair<String, String>>,
    notificationAccess: Boolean,
    adminActive: Boolean,
    onSourceChange: (String) -> Unit,
    onKeywordChange: (String) -> Unit,
    onActionsChange: (List<String>) -> Unit,
    onSaveRule: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
) {
    val seasons = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF345C49),
        onPrimary = Color(0xFFFFFDF6),
        primaryContainer = Color(0xFFDDE8D5).copy(alpha = 0.94f),
        onPrimaryContainer = Color(0xFF213C2D),
        secondary = Color(0xFF667B61),
        secondaryContainer = Color(0xFFE6E9DC),
        onSecondaryContainer = Color(0xFF293A30),
        tertiary = Color(0xFF8B652C),
        background = Color(0xFFF4F1E7),
        onBackground = Color(0xFF293A30),
        surface = Color(0xFFFAF8F0),
        onSurface = Color(0xFF293A30),
        onSurfaceVariant = Color(0xFF555E50),
        outline = Color(0xFF89927A),
        outlineVariant = Color(0xFFC1C5AE),
        surfaceContainerLow = Color(0xFFF8F5EB).copy(alpha = 0.93f),
        surfaceContainerLowest = Color(0xFFFFFDF5).copy(alpha = 0.94f),
        surfaceContainerHigh = Color(0xFFE6E9DC),
    )
    MaterialTheme(colorScheme = seasons) {
        SeasonalRuleHomeScreen(
            source, keyword, selectedActions, options, hasUnsavedChanges,
            canPostNotifications, dndAccess, onOptionsChange,
            sourceApps, notificationAccess, adminActive, onSourceChange, onKeywordChange,
            onActionsChange, onSaveRule, onOpenSettings, onOpenPermissions,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeasonalRuleHomeScreen(
    source: String,
    keyword: String,
    selectedActions: List<String>,
    options: SleepRuleOptions,
    hasUnsavedChanges: Boolean,
    canPostNotifications: Boolean,
    dndAccess: Boolean,
    onOptionsChange: (SleepRuleOptions) -> Unit,
    sourceApps: List<Pair<String, String>>,
    notificationAccess: Boolean,
    adminActive: Boolean,
    onSourceChange: (String) -> Unit,
    onKeywordChange: (String) -> Unit,
    onActionsChange: (List<String>) -> Unit,
    onSaveRule: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
) {
    var showSourcePicker by rememberSaveable { mutableStateOf(false) }

    var expandedItem by remember { mutableStateOf<String?>(null) }
    val hasPermissionGap = (options.triggers.isNotEmpty() && !notificationAccess) ||
        (!adminActive && SleepAction.LOCK_SCREEN.key in selectedActions) ||
        (!canPostNotifications && options.triggers.isNotEmpty() && selectedActions.isNotEmpty()) ||
        (!dndAccess && SleepAction.SET_RINGER_MODE.key in selectedActions)
    val currentSourceName = resolveAppName(source, sourceApps)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Image(
            painter = painterResource(R.drawable.home_seasons),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFF8F5EA).copy(alpha = 0.68f),
                        Color(0xFFF8F5EA).copy(alpha = 0.12f),
                        Color(0xFFECEDDE).copy(alpha = 0.20f),
                    ),
                ),
            ),
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                            )
                            SealBadge(text = "信")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                    ),
                    actions = {
                        IconButton(onClick = if (hasPermissionGap) onOpenPermissions else onOpenSettings) {
                            BadgedBox(
                                badge = {
                                    if (hasPermissionGap) {
                                        Badge(containerColor = MaterialTheme.colorScheme.tertiary)
                                    }
                                },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_settings),
                                    contentDescription = stringResource(R.string.open_settings),
                                )
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    RuleMenuHeading(
                        title = R.string.flow_when,
                        addLabel = R.string.add_trigger,
                        onOpen = { expandedItem = null },
                        choices = SleepTrigger.entries.filterNot { it in options.triggers }.map { it to it.label },
                        onAdd = {
                            onOptionsChange(options.copy(triggers = options.triggers + it))
                            expandedItem = null
                        },
                    )
                    if (options.triggers.size > 1) {
                        Text(
                            stringResource(R.string.triggers_any),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (options.triggers.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            options.triggers.forEach { trigger ->
                                key(trigger) {
                                    val item = "trigger/${trigger.name}"
                                    val expanded = expandedItem == item
                                    val summary = when (trigger) {
                                        SleepTrigger.NOTIFICATION -> if (keyword.isBlank()) {
                                            stringResource(R.string.keyword_example)
                                        } else {
                                            stringResource(R.string.rule_summary, currentSourceName, keyword.trim())
                                        }
                                        SleepTrigger.DO_NOT_DISTURB ->
                                            stringResource(if (options.dndEnabled) R.string.dnd_on else R.string.dnd_off)
                                        SleepTrigger.RINGER_MODE -> stringResource(options.triggerRingerMode.label)
                                    }
                                    RuleMenuRow(
                                        label = trigger.label,
                                        summary = summary,
                                        expanded = expanded,
                                        onExpand = { expandedItem = if (expanded) null else item },
                                        onRemove = {
                                            onOptionsChange(options.copy(triggers = options.triggers - trigger))
                                            if (expanded) expandedItem = null
                                        },
                                    )
                                    if (expanded) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                when (trigger) {
                                                    SleepTrigger.NOTIFICATION -> NotificationTriggerOptions(
                                                        source = source,
                                                        sourceName = currentSourceName,
                                                        keyword = keyword,
                                                        onChooseSource = { showSourcePicker = true },
                                                        onKeywordChange = onKeywordChange,
                                                    )
                                                    SleepTrigger.DO_NOT_DISTURB -> RuleChoice(
                                                        label = R.string.trigger_target,
                                                        value = options.dndEnabled,
                                                        choices = listOf(true to R.string.dnd_on, false to R.string.dnd_off),
                                                        onChoose = { onOptionsChange(options.copy(dndEnabled = it)) },
                                                    )
                                                    SleepTrigger.RINGER_MODE -> RuleChoice(
                                                        label = R.string.trigger_target,
                                                        value = options.triggerRingerMode,
                                                        choices = RingerMode.entries.map { it to it.label },
                                                        onChoose = { onOptionsChange(options.copy(triggerRingerMode = it)) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val orderedActions = readSleepActions(selectedActions.joinToString(","))
                    RuleMenuHeading(
                        title = R.string.flow_then,
                        addLabel = R.string.add_action,
                        onOpen = { expandedItem = null },
                        choices = SleepAction.entries.filterNot { it in orderedActions }.map { it to it.label },
                        onAdd = {
                            onActionsChange(selectedActions + it.key)
                            expandedItem = null
                        },
                    )
                    if (orderedActions.size > 1) {
                        Text(
                            stringResource(R.string.drag_to_reorder),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (orderedActions.isNotEmpty()) {
                        val rowCenters = remember { mutableMapOf<String, Float>() }
                        val moveUp = stringResource(R.string.move_up)
                        val moveDown = stringResource(R.string.move_down)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            orderedActions.forEachIndexed { index, action ->
                                key(action.key) {
                                    val item = "action/${action.key}"
                                    val expanded = expandedItem == item
                                    val hasOptions = when (action) {
                                        SleepAction.PAUSE_MEDIA, SleepAction.LOCK_SCREEN -> false
                                        else -> true
                                    }
                                    val detail = when (action) {
                                        SleepAction.SEND_NOTIFICATION ->
                                            options.notificationTitle.ifBlank { stringResource(R.string.app_name) }
                                        SleepAction.SET_MEDIA_VOLUME ->
                                            stringResource(R.string.media_volume_percent, options.mediaVolume)
                                        SleepAction.SET_RINGER_MODE -> stringResource(options.actionRingerMode.label)
                                        else -> null
                                    }
                                    val step = stringResource(R.string.action_step, index + 1)
                                    val summary = if (detail == null) step else "$step · $detail"
                                    var isDragging by remember { mutableStateOf(false) }
                                    var dragOffset by remember { mutableFloatStateOf(0f) }
                                    val currentOnActionsChange by rememberUpdatedState(onActionsChange)
                                    val moveTo = { targetIndex: Int ->
                                        if (targetIndex != index) {
                                            currentOnActionsChange(selectedActions.toMutableList().apply {
                                                add(targetIndex, removeAt(index))
                                            })
                                        }
                                    }
                                    val reorderModifier = if (orderedActions.size > 1) {
                                        Modifier
                                            .semantics {
                                                customActions = buildList {
                                                    if (index > 0) {
                                                        add(CustomAccessibilityAction(moveUp) {
                                                            moveTo(index - 1)
                                                            true
                                                        })
                                                    }
                                                    if (index < orderedActions.lastIndex) {
                                                        add(CustomAccessibilityAction(moveDown) {
                                                            moveTo(index + 1)
                                                            true
                                                        })
                                                    }
                                                }
                                            }
                                            .pointerInput(selectedActions) {
                                                try {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = { isDragging = true },
                                                        onDragEnd = {
                                                            val draggedCenter = rowCenters.getValue(action.key) + dragOffset
                                                            val target = orderedActions.indices.minBy { candidate ->
                                                                abs(rowCenters.getValue(orderedActions[candidate].key) - draggedCenter)
                                                            }
                                                            dragOffset = 0f
                                                            isDragging = false
                                                            moveTo(target)
                                                        },
                                                        onDragCancel = {
                                                            dragOffset = 0f
                                                            isDragging = false
                                                        },
                                                        onDrag = { change, amount ->
                                                            change.consume()
                                                            dragOffset += amount.y
                                                        },
                                                    )
                                                } finally {
                                                    dragOffset = 0f
                                                    isDragging = false
                                                }
                                            }
                                    } else {
                                        Modifier
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .zIndex(if (isDragging) 1f else 0f)
                                            .onGloballyPositioned { coordinates ->
                                                rowCenters[action.key] =
                                                    coordinates.positionInParent().y + coordinates.size.height / 2f
                                            }
                                            .graphicsLayer { translationY = dragOffset },
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        RuleMenuRow(
                                            label = action.label,
                                            summary = summary,
                                            expanded = expanded,
                                            onExpand = if (hasOptions) {
                                                { expandedItem = if (expanded) null else item }
                                            } else {
                                                null
                                            },
                                            onRemove = {
                                                onActionsChange(selectedActions - action.key)
                                                if (expanded) expandedItem = null
                                            },
                                            modifier = reorderModifier,
                                        )
                                        if (expanded) {
                                            ActionOptions(
                                                action = action,
                                                options = options,
                                                canPostNotifications = canPostNotifications,
                                                dndAccess = dndAccess,
                                                onOptionsChange = onOptionsChange,
                                                onOpenPermissions = onOpenPermissions,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(84.dp))
                }

                // Floating Save Pill (appears only when changes exist)
                AnimatedVisibility(
                    visible = hasUnsavedChanges,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                ) {
                    Button(
                        onClick = onSaveRule,
                        shape = RoundedCornerShape(50),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.save_rule),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                        )
                    }
                }
            }
        }
    }

    if (showSourcePicker) {
        SourceAppBottomSheet(
            sourceApps = sourceApps,
            selectedPackage = source,
            onSelect = { pkg ->
                onSourceChange(pkg)
                showSourcePicker = false
            },
            onDismiss = { showSourcePicker = false },
        )
    }
}

@Composable
private fun <T> RuleChoice(
    label: Int,
    value: T,
    choices: List<Pair<T, Int>>,
    onChoose: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
        Box(modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(choices.first { it.first == value }.second),
                    modifier = Modifier.weight(1f),
                )
                Icon(painterResource(R.drawable.ic_arrow_down), contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                choices.forEach { (choice, choiceLabel) ->
                    DropdownMenuItem(
                        text = { Text(stringResource(choiceLabel)) },
                        onClick = {
                            onChoose(choice)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionOptions(
    action: SleepAction,
    options: SleepRuleOptions,
    canPostNotifications: Boolean,
    dndAccess: Boolean,
    onOptionsChange: (SleepRuleOptions) -> Unit,
    onOpenPermissions: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (action) {
                SleepAction.SEND_NOTIFICATION -> {
                    OutlinedTextField(
                        value = options.notificationTitle,
                        onValueChange = { onOptionsChange(options.copy(notificationTitle = it)) },
                        label = { Text(stringResource(R.string.notification_title)) },
                        placeholder = { Text(stringResource(R.string.app_name)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = options.notificationBody,
                        onValueChange = { onOptionsChange(options.copy(notificationBody = it)) },
                        label = { Text(stringResource(R.string.notification_body)) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4,
                    )
                    if (!canPostNotifications) {
                        TextButton(onClick = onOpenPermissions) {
                            Text(stringResource(R.string.rule_missing_post_notifications))
                        }
                    }
                }
                SleepAction.SET_MEDIA_VOLUME -> {
                    Text(
                        stringResource(R.string.media_volume_percent, options.mediaVolume),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Slider(
                        value = options.mediaVolume.toFloat(),
                        onValueChange = { onOptionsChange(options.copy(mediaVolume = it.roundToInt())) },
                        valueRange = 0f..100f,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                SleepAction.SET_RINGER_MODE -> {
                    RuleChoice(
                        label = R.string.action_ringer_target,
                        value = options.actionRingerMode,
                        choices = RingerMode.entries.map { it to it.label },
                        onChoose = { onOptionsChange(options.copy(actionRingerMode = it)) },
                    )
                    if (!dndAccess) {
                        TextButton(onClick = onOpenPermissions) {
                            Text(stringResource(R.string.ringer_dnd_access_hint))
                        }
                    }
                }
                SleepAction.PAUSE_MEDIA, SleepAction.LOCK_SCREEN -> Unit
            }
        }
    }
}

@Composable
private fun <T> RuleMenuHeading(
    title: Int,
    addLabel: Int,
    choices: List<Pair<T, Int>>,
    onOpen: () -> Unit,
    onAdd: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val accessibleLabel = stringResource(addLabel)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(title),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Box {
            TextButton(
                onClick = {
                    onOpen()
                    expanded = true
                },
                enabled = choices.isNotEmpty(),
                modifier = Modifier.semantics { contentDescription = accessibleLabel },
            ) {
                Text(stringResource(R.string.add_item))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                choices.forEach { (choice, label) ->
                    DropdownMenuItem(
                        text = { Text(stringResource(label)) },
                        onClick = {
                            expanded = false
                            onAdd(choice)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleMenuRow(
    label: Int,
    summary: String,
    expanded: Boolean,
    onExpand: (() -> Unit)?,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(label)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = modifier
                    .weight(1f)
                    .then(
                        if (onExpand == null) {
                            Modifier
                        } else {
                            Modifier.clickable(
                                onClickLabel = stringResource(if (expanded) R.string.collapse_item else R.string.expand_item),
                                onClick = onExpand,
                            )
                        },
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (onExpand != null) {
                    Icon(
                        painterResource(if (expanded) R.drawable.ic_arrow_up else R.drawable.ic_arrow_down),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.remove_item, title),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun NotificationTriggerOptions(
    source: String,
    sourceName: String,
    keyword: String,
    onChooseSource: () -> Unit,
    onKeywordChange: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onChooseSource),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppIconBadge(packageName = source, size = 36.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.source_app_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(sourceName, style = MaterialTheme.typography.bodyLarge)
            }
            Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
        }
    }
    OutlinedTextField(
        value = keyword,
        onValueChange = onKeywordChange,
        label = { Text(stringResource(R.string.keyword)) },
        placeholder = { Text(stringResource(R.string.keyword_example)) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        trailingIcon = {
            if (keyword.isNotEmpty()) {
                IconButton(onClick = { onKeywordChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.clear_keyword))
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsAndLogsScreen(
    openPermissions: Boolean,
    canPostNotifications: Boolean,
    dndAccess: Boolean,
    onOpenPostNotificationSettings: () -> Unit,
    onOpenDndSettings: () -> Unit,
    notificationAccess: Boolean,
    adminActive: Boolean,
    logEntries: List<String>,
    onBack: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenAdminSettings: () -> Unit,
    onTestLock: () -> Unit,
    onClearLogs: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedTab by rememberSaveable { mutableIntStateOf(if (openPermissions) 1 else 0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        WindAtmosphereBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.settings_title),
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.navigate_back),
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                // Interactive Segmented Tab Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SegmentedTabItem(
                            title = stringResource(R.string.tab_logs),
                            selected = selectedTab == 0,
                            showBadge = false,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f),
                        )
                        SegmentedTabItem(
                            title = stringResource(R.string.tab_permissions),
                            selected = selectedTab == 1,
                            showBadge = !notificationAccess || !adminActive || !canPostNotifications || !dndAccess,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn().togetherWith(fadeOut()) },
                    label = "SecondaryTabTransition",
                ) { tab ->
                    if (tab == 0) {
                        LogsTabContent(
                            logEntries = logEntries,
                            onClearLogs = onClearLogs,
                        )
                    } else {
                        PermissionsTabContent(
                            canPostNotifications = canPostNotifications,
                            dndAccess = dndAccess,
                            onOpenPostNotificationSettings = onOpenPostNotificationSettings,
                            onOpenDndSettings = onOpenDndSettings,
                            notificationAccess = notificationAccess,
                            adminActive = adminActive,
                            onOpenNotificationSettings = onOpenNotificationSettings,
                            onOpenAdminSettings = onOpenAdminSettings,
                            onTestLock = onTestLock,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedTabItem(
    title: String,
    selected: Boolean,
    showBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            if (showBadge) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun LogsTabContent(
    logEntries: List<String>,
    onClearLogs: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (logEntries.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onClearLogs) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.clear_logs))
                    }
                }
            }
        }

        if (logEntries.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_wind),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.no_logs),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.no_logs_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        } else {
            items(logEntries) { entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        val parts = entry.split(" · ", limit = 3)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (parts.size == 3) {
                                Text(parts[0], style = MaterialTheme.typography.labelSmall)
                                Text(parts[1], style = MaterialTheme.typography.titleSmall)
                                parts[2].split(" → ").forEach { result ->
                                    Text(result, style = MaterialTheme.typography.bodyMedium)
                                }
                            } else {
                                Text(entry, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsTabContent(
    canPostNotifications: Boolean,
    dndAccess: Boolean,
    onOpenPostNotificationSettings: () -> Unit,
    onOpenDndSettings: () -> Unit,
    notificationAccess: Boolean,
    adminActive: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenAdminSettings: () -> Unit,
    onTestLock: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InteractivePermissionCard(
                iconRes = R.drawable.ic_notifications,
                title = stringResource(R.string.notifications_permission_title),
                description = stringResource(R.string.notifications_permission_desc),
                granted = notificationAccess,
                onClick = onOpenNotificationSettings,
                modifier = Modifier.weight(1f),
            )
            InteractivePermissionCard(
                iconRes = R.drawable.ic_lock,
                title = stringResource(R.string.admin_permission_title),
                description = stringResource(R.string.admin_permission_desc),
                granted = adminActive,
                onClick = onOpenAdminSettings,
                modifier = Modifier.weight(1f),
            )
        }

        InteractivePermissionCard(
            iconRes = R.drawable.ic_notifications,
            title = stringResource(R.string.post_notification_permission_title),
            description = stringResource(R.string.post_notification_permission_desc),
            granted = canPostNotifications,
            onClick = onOpenPostNotificationSettings,
            modifier = Modifier.fillMaxWidth(),
        )
        InteractivePermissionCard(
            iconRes = R.drawable.ic_nightlight,
            title = stringResource(R.string.dnd_permission_title),
            description = stringResource(R.string.dnd_permission_desc),
            granted = dndAccess,
            onClick = onOpenDndSettings,
            modifier = Modifier.fillMaxWidth(),
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.test_lock),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.test_lock_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                FilledTonalButton(
                    enabled = adminActive,
                    onClick = onTestLock,
                ) {
                    Text(stringResource(R.string.test_lock))
                }
            }
        }
    }
}

@Composable
private fun InteractivePermissionCard(
    iconRes: Int,
    title: String,
    description: String,
    granted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (granted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            1.dp,
            if (granted) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            },
        ),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(22.dp),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (granted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                ) {
                    Text(
                        text = stringResource(
                            if (granted) R.string.permission_granted_badge else R.string.permission_missing_badge,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun WindAtmosphereBackground() {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.88f, h * 0.08f),
                radius = w * 0.75f,
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.88f, h * 0.08f),
        )

        val windPath1 = Path().apply {
            moveTo(-w * 0.1f, h * 0.24f)
            cubicTo(w * 0.28f, h * 0.14f, w * 0.65f, h * 0.34f, w * 1.1f, h * 0.19f)
        }
        drawPath(
            path = windPath1,
            color = primary.copy(alpha = 0.06f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )

        val windPath2 = Path().apply {
            moveTo(-w * 0.05f, h * 0.78f)
            cubicTo(w * 0.35f, h * 0.68f, w * 0.72f, h * 0.86f, w * 1.08f, h * 0.72f)
        }
        drawPath(
            path = windPath2,
            color = secondary.copy(alpha = 0.05f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun SealBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SourceAppBottomSheet(
    sourceApps: List<Pair<String, String>>,
    selectedPackage: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by rememberSaveable { mutableStateOf("") }
    val filteredApps = if (query.isBlank()) {
        sourceApps
    } else {
        sourceApps.filter { (pkg, label) ->
            label.contains(query, ignoreCase = true) || pkg.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.choose_source_app),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.source_app_search)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
            ) {
                if (query.isBlank()) {
                    item {
                        ListItem(
                            leadingContent = { AppIconBadge(packageName = "", size = 36.dp) },
                            headlineContent = { Text(stringResource(R.string.all_apps)) },
                            colors = ListItemDefaults.colors(
                                containerColor = if (selectedPackage.isEmpty()) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    Color.Transparent
                                },
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect("") },
                        )
                    }
                }
                items(filteredApps, key = { it.first }) { (packageName, label) ->
                    ListItem(
                        leadingContent = { AppIconBadge(packageName = packageName, size = 36.dp) },
                        headlineContent = { Text(label) },
                        supportingContent = {
                            Text(
                                text = packageName,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = if (selectedPackage == packageName) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                Color.Transparent
                            },
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(packageName) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppIconBadge(
    packageName: String,
    size: Dp,
) {
    val context = LocalContext.current
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = packageName) {
        value = if (packageName.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.packageManager
                        .getApplicationIcon(packageName)
                        .toBitmap(width = 96, height = 96)
                        .asImageBitmap()
                }.getOrNull()
            }
        }
    }

    val loaded = iconBitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp)),
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_notifications),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.52f),
            )
        }
    }
}

@Composable
private fun resolveAppName(
    packageName: String,
    sourceApps: List<Pair<String, String>>,
): String {
    if (packageName.isEmpty()) return stringResource(R.string.all_apps)
    return sourceApps.firstOrNull { it.first == packageName }?.second ?: packageName
}
