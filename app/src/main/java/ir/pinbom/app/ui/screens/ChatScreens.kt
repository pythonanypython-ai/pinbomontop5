package ir.pinbom.app.ui.screens

import android.Manifest
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import ir.pinbom.app.R
import ir.pinbom.app.data.SessionManager
import ir.pinbom.app.data.chat.ChatConversation
import ir.pinbom.app.data.chat.ChatMedia
import ir.pinbom.app.data.chat.ChatMessage
import ir.pinbom.app.data.remote.Pin
import ir.pinbom.app.data.remote.SearchUser
import ir.pinbom.app.ui.ChatConversationViewModel
import ir.pinbom.app.ui.ChatInboxViewModel
import ir.pinbom.app.ui.ChatPinPickerViewModel
import ir.pinbom.app.ui.components.ActionToastHost
import ir.pinbom.app.ui.components.Avatar
import ir.pinbom.app.ui.components.CHAT_BODY_LIMIT
import ir.pinbom.app.ui.components.ChatEmojiPalette
import ir.pinbom.app.ui.components.ChatEnterAction
import ir.pinbom.app.ui.components.EmptyState
import ir.pinbom.app.ui.components.IconCircleButton
import ir.pinbom.app.ui.components.PillButtonSize
import ir.pinbom.app.ui.components.PinBomBottomSheet
import ir.pinbom.app.ui.components.PinBomDialog
import ir.pinbom.app.ui.components.PinBomDialogContent
import ir.pinbom.app.ui.components.PinBomSearchBar
import ir.pinbom.app.ui.components.PinBomTextField
import ir.pinbom.app.ui.components.PinImage
import ir.pinbom.app.ui.components.PrimaryPillButton
import ir.pinbom.app.ui.components.SecondaryPillButton
import ir.pinbom.app.ui.components.SheetHeader
import ir.pinbom.app.ui.components.chatEnterAction
import ir.pinbom.app.ui.components.icons.PinBomIcons
import ir.pinbom.app.ui.components.imageUrl
import ir.pinbom.app.ui.components.rememberPinBomToastState
import ir.pinbom.app.ui.nav.Routes
import ir.pinbom.app.ui.theme.Dimens
import ir.pinbom.app.ui.theme.Localizer
import ir.pinbom.app.ui.theme.PinBomShape
import ir.pinbom.app.ui.theme.PinBomText
import ir.pinbom.app.ui.theme.PinBomTheme
import ir.pinbom.app.ui.theme.faDigits
import ir.pinbom.app.ui.theme.parseTimestamp
import ir.pinbom.app.ui.theme.pinbomClick
import ir.pinbom.app.ui.theme.reduceMotion
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.SimpleTimeZone
import java.util.TimeZone
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/* ────────────────────────────────────────────────────────────────────────────
 *  PinBom · chat
 *
 *  Two screens, one visual language: the inbox is a quiet list, the
 *  conversation is the room the user lives in. The conversation screen is laid
 *  out like a compact messaging client rather than a generic Material page —
 *
 *    • one 56dp header (the screen sits inside the app's single root Scaffold,
 *      which already clears the status bar, so nothing here pads it again),
 *    • a grouped timeline: day pills, bubbles with a 4dp "tail" corner, voice
 *      messages as a waveform, forwarded pins as a card, read ticks,
 *    • one compact composer: the text pill carries the emoji and attach
 *      buttons inside it, the round action button is the mic/send pair, and
 *      the emoji panel slides in under the row instead of over it,
 *    • nothing floats with elevation; hairlines and one grey surface do the
 *      separation, exactly like the rest of PinBom.
 *
 *  GIFs and stickers are intentionally not here: the chat API has no media
 *  route for them and the product does not ship them.
 * ──────────────────────────────────────────────────────────────────────────── */

@Composable
fun ChatInboxScreen(
    nav: NavHostController,
    session: SessionManager,
    initialUserId: Long = 0L,
    forwardedPinId: Long = 0L,
    vm: ChatInboxViewModel = hiltViewModel(),
) {
    val items by vm.items.collectAsStateWithLifecycle()
    val people by vm.people.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var searchOpen by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var searchFailed by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()


    LaunchedEffect(Unit) {
        vm.load()
        vm.startRealtime()
    }
    DisposableEffect(Unit) {
        onDispose { vm.stopRealtime() }
    }
    LaunchedEffect(search) {
        delay(320)
        if (search.isBlank()) {
            searchFailed = false
            searching = false
            return@LaunchedEffect
        }
        searching = true
        searchFailed = !vm.searchNow(search)
        searching = false
    }
    LaunchedEffect(initialUserId, forwardedPinId) {
        if (initialUserId > 0L) {
            runCatching { vm.openDirect(initialUserId) }
                .onSuccess { id ->
                    if (forwardedPinId > 0L) runCatching { vm.forward(id, forwardedPinId) }
                    nav.navigate(Routes.chat(id)) { launchSingleTop = true }
                }
        }
    }

    val openChat: (String) -> Unit = remember(nav, forwardedPinId) {
        { id ->
            if (forwardedPinId > 0L) scope.launch { runCatching { vm.forward(id, forwardedPinId) } }
            nav.navigate(Routes.chat(id)) { launchSingleTop = true }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            /* Header: back, title, search toggle. The inbox is a pushed screen
             * inside the root Scaffold, so the status bar is already clear. */
            Row(
                Modifier.fillMaxWidth().height(Dimens.topBar).padding(horizontal = Dimens.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconCircleButton(
                    icon = PinBomIcons.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    onClick = { nav.popBackStack() },
                    containerColor = PinBomTheme.colors.surfaceGrey,
                )
                Spacer(Modifier.width(Dimens.sm))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.chat_messages),
                        style = PinBomText.titleLarge,
                        color = PinBomTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.chat_subtitle),
                        style = PinBomText.caption,
                        color = PinBomTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (loading) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(Dimens.xs))
                }
                IconCircleButton(
                    icon = if (searchOpen) PinBomIcons.Close else PinBomIcons.Search,
                    contentDescription = stringResource(R.string.chat_search),
                    onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) search = ""
                    },
                    containerColor = PinBomTheme.colors.surfaceGrey,
                )
            }

            if (forwardedPinId > 0L) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.screen, vertical = Dimens.xs)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PinBomTheme.colors.primary.copy(alpha = 0.10f))
                        .padding(horizontal = Dimens.md, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(PinBomIcons.PushPin, contentDescription = null, tint = PinBomTheme.colors.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(Dimens.sm))
                    Text(
                        text = stringResource(R.string.chat_forward_picker_subtitle),
                        style = PinBomText.caption,
                        color = PinBomTheme.colors.primary,
                        maxLines = 2,
                    )
                }
            }

            AnimatedVisibility(visible = searchOpen) {
                PinBomSearchBar(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.padding(horizontal = Dimens.screen, vertical = Dimens.xs),
                    placeholder = stringResource(R.string.chat_search),
                    autoFocus = true,
                )
            }

            if (searchFailed) {
                Text(
                    text = stringResource(R.string.chat_search_failed),
                    style = PinBomText.caption,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.screen, vertical = Dimens.xs),
                )
            }
            if (error.isNotBlank() && items.isEmpty() && !loading) {
                Text(
                    text = stringResource(R.string.chat_error),
                    style = PinBomText.caption,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.screen, vertical = Dimens.xs),
                )
            }

            when {
                items.isEmpty() && loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                }

                items.isEmpty() && search.isNotBlank() && people.isEmpty() && !searching -> Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = stringResource(R.string.chat_no_people),
                        description = stringResource(R.string.chat_start_hint),
                        icon = PinBomIcons.Search,
                        compact = true,
                    )
                }

                items.isEmpty() && search.isBlank() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = stringResource(R.string.chat_no_conversations),
                        description = stringResource(R.string.chat_start_hint),
                        icon = PinBomIcons.ChatBubble,
                        actionLabel = stringResource(R.string.chat_search),
                        onAction = { searchOpen = true },
                        compact = true,
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(start = Dimens.sm, end = Dimens.sm, top = Dimens.xxs, bottom = Dimens.huge),
                    verticalArrangement = Arrangement.spacedBy(Dimens.xxs),
                ) {
                    if (search.isNotBlank()) {
                        item(key = "people-header", contentType = "header") {
                            Text(
                                text = stringResource(R.string.chat_people),
                                style = PinBomText.caption,
                                color = PinBomTheme.colors.textSecondary,
                                modifier = Modifier.padding(start = Dimens.md, top = Dimens.md, bottom = Dimens.xs),
                            )
                        }
                        if (people.isEmpty()) {
                            if (!searching) {
                                item(key = "people-empty", contentType = "header") {
                                    Text(
                                        text = stringResource(R.string.chat_no_people),
                                        style = PinBomText.caption,
                                        color = PinBomTheme.colors.textTertiary,
                                        modifier = Modifier.padding(horizontal = Dimens.md, vertical = Dimens.sm),
                                    )
                                }
                            }
                        } else {
                            items(people, key = { "person-${it.id}" }, contentType = { "person" }) { person ->
                                PersonRow(
                                    person = person,
                                    baseUrl = session.baseUrl,
                                    onClick = {
                                        scope.launch {
                                            runCatching { vm.openDirect(person.id) }
                                                .onSuccess { id -> openChat(id) }
                                                .onFailure { vm.load() }
                                        }
                                    },
                                )
                            }
                        }
                        if (items.isNotEmpty()) {
                            item(key = "conversations-header", contentType = "header") {
                                Text(
                                    text = stringResource(R.string.chat_conversations),
                                    style = PinBomText.caption,
                                    color = PinBomTheme.colors.textSecondary,
                                    modifier = Modifier.padding(start = Dimens.md, top = Dimens.lg, bottom = Dimens.xs),
                                )
                            }
                        }
                    }
                    items(items, key = { it.id }, contentType = { "conversation" }) { conversation ->
                        ConversationRow(
                            conversation = conversation,
                            baseUrl = session.baseUrl,
                            onClick = { openChat(conversation.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonRow(person: SearchUser, baseUrl: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .pinbomClick(onClick = onClick, pressedScale = 0.99f, role = Role.Button)
            .padding(horizontal = Dimens.md, vertical = Dimens.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(person.display_name.ifBlank { person.username }, url = person.avatar_url, baseUrl = baseUrl, size = 42.dp)
        Spacer(Modifier.width(Dimens.md))
        Column(Modifier.weight(1f)) {
            Text(
                text = person.display_name.ifBlank { person.username },
                style = PinBomText.pinTitle,
                color = PinBomTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "@${person.username}",
                style = PinBomText.caption,
                color = PinBomTheme.colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = stringResource(R.string.chat_send_message),
            style = PinBomText.caption,
            color = PinBomTheme.colors.primary,
        )
    }
}

@Composable
private fun ConversationRow(conversation: ChatConversation, baseUrl: String, onClick: () -> Unit) {
    val colors = PinBomTheme.colors
    val name = conversation.peer.display_name.ifBlank {
        conversation.peer.username.ifBlank { conversation.title }
    }
    val defaultName = stringResource(R.string.chat_default_name)
    val preview = conversation.last_message.ifBlank { stringResource(R.string.chat_start_conversation) }
    val unread = conversation.unread_count > 0
    val persian = Localizer.isPersian

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .pinbomClick(onClick = onClick, pressedScale = 0.99f, role = Role.Button)
            .padding(horizontal = Dimens.md, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(name, url = conversation.peer.avatar_url, baseUrl = baseUrl, size = 48.dp)
        Spacer(Modifier.width(Dimens.md))
        Column(Modifier.weight(1f)) {
            Text(
                text = name.ifBlank { defaultName },
                style = PinBomText.pinTitle,
                color = colors.textPrimary,
                fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = preview,
                style = PinBomText.bodySmall,
                color = if (unread) colors.textPrimary else colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(Dimens.sm))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = chatClockOf(conversation.last_message_at).let { clock ->
                    if (persian) faDigits(clock) else clock
                },
                style = PinBomText.micro,
                color = if (unread) colors.primary else colors.textTertiary,
            )
            Spacer(Modifier.height(Dimens.xs))
            if (unread) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(colors.primary)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = Localizer.number(conversation.unread_count.coerceAtMost(99)),
                        style = PinBomText.micro,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            } else {
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

/* ── Conversation ─────────────────────────────────────────────────────────── */

@Composable
fun ChatConversationScreen(
    nav: NavHostController,
    conversationId: String,
    session: SessionManager,
    vm: ChatConversationViewModel = hiltViewModel(),
) {
    val messages by vm.messages.collectAsStateWithLifecycle()
    val typing by vm.typing.collectAsStateWithLifecycle()
    val peerFromServer by vm.peer.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val loadingOlder by vm.loadingOlder.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val replyTarget by vm.replyTo.collectAsStateWithLifecycle()

    val colors = PinBomTheme.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val clipboard = LocalClipboardManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val toast = rememberPinBomToastState()

    var draft by remember(conversationId) { mutableStateOf("") }
    var actionTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var deleteTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var editingTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var editingText by remember { mutableStateOf("") }
    var emojiOpen by remember { mutableStateOf(false) }
    var pinPickerOpen by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var initialScrollDone by remember(conversationId) { mutableStateOf(false) }
    var initialTimelineReady by remember(conversationId) { mutableStateOf(false) }

    /* Voice capture. One flag is the source of truth — [recording] — and the
     * round button reads it to decide between start, stop and discard. */
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFile by remember { mutableStateOf<File?>(null) }
    var recordingStartedAt by remember { mutableStateOf(0L) }
    var recording by remember { mutableStateOf(false) }
    var recordElapsed by remember { mutableStateOf(0L) }

    val peer = peerFromServer ?: remember(messages, session.username) {
        messages.firstOrNull { !it.sender.username.equals(session.username, ignoreCase = true) }?.sender
    }
    val peerTitle = peer?.let { it.display_name.ifBlank { it.username } }
        .orEmpty().ifBlank { stringResource(R.string.chat_open_conversation) }
    val visibleMessages = remember(messages, searchQuery) {
        if (searchQuery.isBlank()) messages
        else messages.filter { it.body.contains(searchQuery, ignoreCase = true) }
    }
    val timeline = remember(visibleMessages) { chatTimeline(visibleMessages) }
    val isAtBottom by remember {
        derivedStateOf {
            val layout = listState.layoutInfo
            layout.totalItemsCount == 0 || layout.visibleItemsInfo.lastOrNull()?.index?.let { it >= layout.totalItemsCount - 2 } == true
        }
    }

    LaunchedEffect(conversationId) {
        vm.startRealtime(conversationId)
        vm.refresh(conversationId)
    }
    DisposableEffect(conversationId) {
        onDispose { vm.stopRealtime() }
    }
    /* Revalidate the open conversation after the app returns to foreground. This
     * also updates forwarded-pin placeholders after admin moderation. */
    DisposableEffect(lifecycleOwner, conversationId) {
        var firstResume = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (firstResume) firstResume = false else scope.launch { vm.refresh(conversationId) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(timeline.size, searchQuery) {
        if (searchQuery.isBlank() && visibleMessages.isNotEmpty()) {
            if (!initialScrollDone) {
                listState.scrollToItem(timeline.lastIndex)
                initialScrollDone = true
            } else if (isAtBottom) {
                listState.animateScrollToItem(timeline.lastIndex)
            }
            initialTimelineReady = true
        }
    }
    /* Older history loads when the reader reaches the top. The snapshot watches
     * the oldest id as well as the scroll position, so it never captures the
     * initial empty list in a stale coroutine closure. */
    LaunchedEffect(conversationId, listState) {
        snapshotFlow {
            Triple(listState.firstVisibleItemIndex, messages.firstOrNull()?.id.orEmpty(), searchQuery.isBlank() && initialTimelineReady)
        }
            .distinctUntilChanged()
            .collect { (firstIndex, anchorId, pagingEnabled) ->
                /* A top-sided press spinner already means "loading"; trusting
                 * the id alone would re-request the same cursor while it spins,
                 * because the id does not change until the page lands. */
                if (pagingEnabled && firstIndex == 0 && anchorId.isNotBlank() && !vm.loadingOlder.value) {
                    val anchorOffset = listState.firstVisibleItemScrollOffset
                    val added = vm.loadOlder(conversationId)
                    if (added > 0) {
                        val newIndex = vm.messages.value.indexOfFirst { it.id == anchorId }
                        if (newIndex >= 0) listState.scrollToItem(newIndex, anchorOffset)
                    }
                }
            }
    }

    fun startRecording() {
        runCatching {
            val file = File(context.cacheDir, "pinbom-voice-${System.currentTimeMillis()}.m4a")
            val activeRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64_000)
                setAudioSamplingRate(44_100)
                setMaxDuration(10 * 60 * 1000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = activeRecorder
            recordingFile = file
            recordingStartedAt = SystemClock.elapsedRealtime()
            recordElapsed = 0L
            recording = true
            keyboard?.hide()
        }.onFailure { recording = false }
    }

    fun releaseRecorder() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.reset() }
        runCatching { recorder?.release() }
        recorder = null
        recording = false
    }

    fun cancelRecording() {
        val file = recordingFile
        releaseRecorder()
        recordingFile = null
        recordElapsed = 0L
        file?.delete()
    }

    fun sendRecording() {
        val duration = (SystemClock.elapsedRealtime() - recordingStartedAt).toInt().coerceIn(0, 600_000)
        val file = recordingFile
        releaseRecorder()
        recordingFile = null
        recordElapsed = 0L
        if (file != null && file.exists() && file.length() > 0) {
            /* The view model owns the temp file from here: it deletes it in
             * its own finally, whether the upload succeeds or not. */
            /* The view model deletes the temp file in its own finally, on
             * success, failure and cancellation, so nothing to clean here. */
            scope.launch { vm.sendVoice(conversationId, file, duration) }
        } else {
            file?.delete()
        }
    }

    /* A 200 ms tick while recording: the banner clock, and the 10-minute
     * ceiling the recorder itself also enforces. */
    LaunchedEffect(recording) {
        if (!recording) return@LaunchedEffect
        while (true) {
            recordElapsed = SystemClock.elapsedRealtime() - recordingStartedAt
            if (recordElapsed >= 600_000) {
                sendRecording()
                break
            }
            delay(200)
        }
    }

    /* Leaving the screen mid-recording must stop the microphone. */
    DisposableEffect(Unit) {
        onDispose {
            runCatching { recorder?.reset() }
            runCatching { recorder?.release() }
            recorder = null
        }
    }

    val audioPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording()
    }

    /* Opt-in: the pin sheet's view model is only created once the attach
     * button is used, so reading a conversation never hits the feed endpoint.
     * Both sides of the `?:` must be StateFlow, otherwise the common supertype
     * is Any and collectAsStateWithLifecycle() cannot resolve. */
    val pickerVm: ChatPinPickerViewModel? = if (pinPickerOpen) hiltViewModel() else null
    val emptyPickerPins = remember { MutableStateFlow(emptyList<Pin>()) }
    val noPickerLoading = remember { MutableStateFlow(false) }
    val pickerPins by (pickerVm?.pins ?: emptyPickerPins).collectAsStateWithLifecycle()
    val pickerLoading by (pickerVm?.loading ?: noPickerLoading).collectAsStateWithLifecycle()
    LaunchedEffect(pinPickerOpen) {
        if (pinPickerOpen) pickerVm?.load()
    }

    fun sendDraft() {
        val text = draft.trim()
        if (text.isBlank() || busy) return
        scope.launch {
            val sent = vm.sendText(conversationId, text, replyTarget?.id.orEmpty(), session.username)
            if (sent) {
                draft = ""
                emojiOpen = false
            }
        }
    }

    fun sendPin(pinId: Long) {
        scope.launch {
            val sent = vm.forwardPin(conversationId, pinId)
            if (sent) pinPickerOpen = false
        }
    }

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            Column(Modifier.fillMaxWidth().background(colors.background)) {
                Box(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().height(52.dp).padding(horizontal = Dimens.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconCircleButton(
                            icon = PinBomIcons.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            onClick = { nav.popBackStack() },
                            size = Dimens.iconButton,
                            containerColor = colors.surfaceGrey,
                        )
                        Spacer(Modifier.width(Dimens.xs))

                        if (searchOpen) {
                            Row(
                                Modifier.weight(1f).height(40.dp).clip(PinBomShape.pill).background(colors.surfaceGrey).padding(horizontal = Dimens.md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(PinBomIcons.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(Dimens.sm))
                                Box(Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.chat_search_messages),
                                            style = PinBomText.bodySmall,
                                            color = colors.textTertiary,
                                            maxLines = 1,
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        textStyle = PinBomText.bodySmall.copy(color = colors.textPrimary),
                                        cursorBrush = SolidColor(colors.primary),
                                    )
                                }
                                if (searchQuery.isNotBlank()) {
                                    Text(
                                        text = Localizer.number(visibleMessages.size),
                                        style = PinBomText.micro,
                                        color = colors.textTertiary,
                                    )
                                }
                            }
                        } else {
                            Avatar(peerTitle, url = peer?.avatar_url, baseUrl = session.baseUrl, size = 34.dp)
                            Spacer(Modifier.width(Dimens.sm))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = peerTitle,
                                    style = PinBomText.title,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (typing) stringResource(R.string.chat_typing) else stringResource(R.string.chat_private_message),
                                    style = PinBomText.micro,
                                    color = if (typing) colors.primary else colors.textTertiary,
                                    maxLines = 1,
                                )
                            }
                        }

                        if (!searchOpen) {
                            IconCircleButton(
                                icon = PinBomIcons.Search,
                                contentDescription = stringResource(R.string.chat_search_messages),
                                onClick = { searchOpen = true },
                                size = Dimens.iconButtonSmall,
                                containerColor = colors.surfaceGrey,
                                iconSize = 16.dp,
                            )
                        } else {
                            IconCircleButton(
                                icon = PinBomIcons.Close,
                                contentDescription = stringResource(R.string.chat_close),
                                onClick = { searchOpen = false; searchQuery = "" },
                                size = Dimens.iconButtonSmall,
                                containerColor = colors.surfaceGrey,
                                iconSize = 16.dp,
                            )
                        }
                        Spacer(Modifier.width(Dimens.xs))
                        Box {
                            IconCircleButton(
                                icon = PinBomIcons.MoreHoriz,
                                contentDescription = stringResource(R.string.chat_more),
                                onClick = { moreMenuExpanded = true },
                                size = Dimens.iconButtonSmall,
                                containerColor = colors.surfaceGrey,
                                iconSize = 16.dp,
                            )
                            DropdownMenu(expanded = moreMenuExpanded, onDismissRequest = { moreMenuExpanded = false }) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.chat_mark_read), style = PinBomText.bodySmall) },
                                    leadingIcon = { Icon(PinBomIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { moreMenuExpanded = false; scope.launch { vm.markConversationRead(conversationId) } },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.chat_refresh), style = PinBomText.bodySmall) },
                                    leadingIcon = { Icon(PinBomIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { moreMenuExpanded = false; scope.launch { vm.refresh(conversationId) } },
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = colors.divider)
            }
        },
        bottomBar = {
            ChatComposer(
                draft = draft,
                onDraftChange = { value ->
                    draft = value.take(CHAT_BODY_LIMIT)
                    if (value.isNotBlank()) scope.launch { vm.typing(conversationId) }
                },
                onSend = { sendDraft() },
                sending = busy,
                reply = replyTarget,
                onCancelReply = { vm.clearReply() },
                emojiOpen = emojiOpen,
                onToggleEmoji = {
                    emojiOpen = !emojiOpen
                    if (emojiOpen) keyboard?.hide() else keyboard?.show()
                },
                onEmoji = { emoji -> draft = ChatEmojiPalette.append(draft, emoji) },
                onAttach = { pinPickerOpen = true },
                recording = recording,
                recordElapsedMs = recordElapsed,
                onStartRecording = {
                    if (recording) return@ChatComposer
                    audioPermission.launch(Manifest.permission.RECORD_AUDIO)
                },
                onStopRecording = { sendRecording() },
                onCancelRecording = { cancelRecording() },
                modifier = Modifier.imePadding(),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                if (error.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.chat_error),
                        style = PinBomText.micro,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.screen, vertical = Dimens.xs),
                    )
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = Dimens.sm, vertical = Dimens.sm),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    if (loadingOlder) {
                        item(key = "older-loading") {
                            Box(Modifier.fillMaxWidth().padding(Dimens.xs), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                    items(timeline, key = { it.key }, contentType = { it::class.simpleName.orEmpty() }) { row ->
                        when (row) {
                            is ChatTimelineRow.Day -> ChatDayPill(row.dayKey)
                            is ChatTimelineRow.Message -> {
                                val message = row.message
                                MessageBubble(
                                    message = message,
                                    mine = message.sender.username.isNotBlank() &&
                                        message.sender.username.equals(session.username, ignoreCase = true),
                                    baseUrl = session.baseUrl,
                                    accessToken = session.accessToken,
                                    onLongPress = { actionTarget = message },
                                    onSwipeReply = { vm.setReply(message) },
                                    onReplyPreviewClick = { replyId ->
                                        val targetIndex = timeline.indexOfFirst {
                                            it is ChatTimelineRow.Message && it.message.id == replyId
                                        }
                                        if (targetIndex >= 0) scope.launch { listState.animateScrollToItem(targetIndex) }
                                    },
                                    onPinClick = { pinId -> nav.navigate(Routes.pin(pinId)) },
                                )
                            }
                        }
                    }
                    if (visibleMessages.isEmpty() && searchQuery.isNotBlank()) {
                        item(key = "no-matches") {
                            Text(
                                text = stringResource(R.string.chat_no_search_matches),
                                style = PinBomText.bodySmall,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(Dimens.xxl),
                            )
                        }
                    }
                    if (messages.isEmpty() && !busy && searchQuery.isBlank()) {
                        item(key = "first-message") {
                            Column(
                                Modifier.fillMaxWidth().padding(top = Dimens.xxxl, start = Dimens.xxl, end = Dimens.xxl),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Avatar(peerTitle, url = peer?.avatar_url, baseUrl = session.baseUrl, size = 64.dp)
                                Spacer(Modifier.height(Dimens.md))
                                Text(
                                    text = peerTitle,
                                    style = PinBomText.title,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(Dimens.xs))
                                Text(
                                    text = stringResource(R.string.chat_first_message),
                                    style = PinBomText.bodySmall,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = !isAtBottom && visibleMessages.isNotEmpty() && searchQuery.isBlank(),
                enter = if (reduceMotion()) androidx.compose.animation.EnterTransition.None else fadeIn(tween(120)) + scaleIn(initialScale = 0.8f),
                exit = if (reduceMotion()) androidx.compose.animation.ExitTransition.None else fadeOut(tween(90)) + scaleOut(targetScale = 0.8f),
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = Dimens.md, bottom = Dimens.md),
            ) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.divider, CircleShape)
                        .pinbomClick(pressedScale = 0.9f, onClickLabel = null, role = Role.Button, onClick = {
                            scope.launch { listState.animateScrollToItem(timeline.lastIndex.coerceAtLeast(0)) }
                        }),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = PinBomIcons.ArrowDown,
                        contentDescription = stringResource(R.string.chat_new_messages),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            ActionToastHost(state = toast, modifier = Modifier.align(Alignment.BottomCenter), baseUrl = session.baseUrl)
        }
    }

    editingTarget?.let { target ->
        PinBomDialog(onDismissRequest = { editingTarget = null }) {
            Text(
                text = stringResource(R.string.chat_edit_message),
                style = PinBomText.title,
                color = PinBomTheme.colors.textPrimary,
            )
            Spacer(Modifier.height(Dimens.md))
            PinBomTextField(
                value = editingText,
                onValueChange = { editingText = it.take(CHAT_BODY_LIMIT) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                minLines = 2,
                maxLines = 6,
            )
            Spacer(Modifier.height(Dimens.lg))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.sm, Alignment.End),
            ) {
                SecondaryPillButton(text = stringResource(R.string.chat_close), onClick = { editingTarget = null }, size = PillButtonSize.Small)
                PrimaryPillButton(
                    text = stringResource(R.string.chat_save),
                    onClick = {
                        val edited = editingText.trim()
                        if (edited.isNotBlank()) scope.launch { vm.edit(conversationId, target.id, edited) }
                        editingTarget = null
                    },
                    size = PillButtonSize.Small,
                )
            }
        }
    }

    deleteTarget?.let { target ->
        PinBomDialog(onDismissRequest = { deleteTarget = null }) {
            PinBomDialogContent(
                title = stringResource(R.string.chat_delete),
                body = stringResource(R.string.chat_delete_confirm),
                confirmLabel = stringResource(R.string.chat_delete),
                onConfirm = {
                    deleteTarget = null
                    scope.launch { vm.delete(conversationId, target.id) }
                },
                onDismiss = { deleteTarget = null },
                dismissLabel = stringResource(R.string.chat_close),
                destructive = true,
            )
        }
    }

    actionTarget?.let { target ->
        val copiedLabel = stringResource(R.string.chat_copied)
        // The sheet's exit animation runs on Material's side; the target is
        // cleared immediately so a dismissed sheet never flashes empty.
        PinBomBottomSheet(onDismissRequest = { actionTarget = null }) {
            SheetHeader(title = stringResource(R.string.chat_manage_message))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = Dimens.sm),
                horizontalArrangement = Arrangement.spacedBy(Dimens.sm),
            ) {
                ChatEmojiPalette.quick.forEach { emoji ->
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PinBomTheme.colors.surfaceGrey)
                            .pinbomClick(pressedScale = 0.88f, role = Role.Button, onClick = {
                                actionTarget = null
                                scope.launch { vm.react(conversationId, target.id, emoji) }
                            }),
                        contentAlignment = Alignment.Center,
                    ) { Text(emoji, fontSize = 20.sp) }
                }
            }
            HorizontalDivider(color = PinBomTheme.colors.divider)
            Spacer(Modifier.height(Dimens.xs))
            ChatSheetAction(PinBomIcons.Reply, stringResource(R.string.chat_reply)) {
                vm.setReply(target)
                actionTarget = null
            }
            if (target.body.isNotBlank()) {
                ChatSheetAction(PinBomIcons.ContentCopy, stringResource(R.string.chat_copy)) {
                    clipboard.setText(AnnotatedString(target.body))
                    actionTarget = null
                    toast.show(copiedLabel)
                }
            }
            if (target.sender.username.equals(session.username, ignoreCase = true)) {
                if (target.body.isNotBlank()) {
                    ChatSheetAction(PinBomIcons.Edit, stringResource(R.string.chat_edit)) {
                        editingText = target.body
                        editingTarget = target
                        actionTarget = null
                    }
                }
                ChatSheetAction(
                    icon = PinBomIcons.Delete,
                    label = stringResource(R.string.chat_delete),
                    destructive = true,
                ) {
                    deleteTarget = target
                    actionTarget = null
                }
            }
        }
    }

    if (pinPickerOpen) {
        PinBomBottomSheet(onDismissRequest = { pinPickerOpen = false }) {
            SheetHeader(
                title = stringResource(R.string.chat_attach_pin),
                subtitle = stringResource(R.string.chat_attach_pin_hint),
            )
            when {
                pickerLoading && pickerPins.isEmpty() -> Box(Modifier.fillMaxWidth().padding(Dimens.xl), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }

                pickerPins.isEmpty() -> Text(
                    text = stringResource(R.string.chat_attach_pin_empty),
                    style = PinBomText.bodySmall,
                    color = PinBomTheme.colors.textSecondary,
                    modifier = Modifier.padding(vertical = Dimens.lg),
                )

                else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimens.sm)) {
                    items(pickerPins, key = { it.id }) { pin ->
                        Column(
                            Modifier
                                .width(96.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .pinbomClick(enabled = !busy, pressedScale = 0.96f, role = Role.Button, onClick = { sendPin(pin.id) })
                                .padding(Dimens.xxs),
                        ) {
                            PinImage(
                                url = imageUrl(session.baseUrl, pin.image_url),
                                seed = pin.id,
                                contentDescription = pin.title,
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                shape = PinBomShape.pin,
                            )
                            Spacer(Modifier.height(Dimens.xs))
                            Text(
                                text = pin.title,
                                style = PinBomText.micro,
                                color = PinBomTheme.colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatSheetAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = PinBomTheme.colors
    val tint = if (destructive) MaterialTheme.colorScheme.error else colors.textPrimary
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .pinbomClick(onClick = onClick, pressedScale = 0.99f, role = Role.Button)
            .padding(horizontal = Dimens.sm, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(Dimens.md))
        Text(text = label, style = PinBomText.body, color = tint)
    }
}

/* ── Message bubble ───────────────────────────────────────────────────────── */

@Composable
private fun MessageBubble(
    message: ChatMessage,
    mine: Boolean,
    baseUrl: String,
    accessToken: String?,
    onLongPress: () -> Unit,
    onSwipeReply: () -> Unit,
    onReplyPreviewClick: (String) -> Unit,
    onPinClick: (Long) -> Unit,
) {
    val colors = PinBomTheme.colors
    val density = LocalDensity.current
    val swipeThreshold = with(density) { 64.dp.toPx() }
    val maxSwipeOffset = with(density) { 96.dp.toPx() }
    var swipeOffset by remember(message.id) { mutableFloatStateOf(0f) }

    /* Quiet bubbles: the sender's own messages get a soft wash of the accent over
     * the grey surface instead of a saturated block, the other side is plain grey.
     * Text stays the normal primary colour in both, so nothing glares. */
    val bubbleColor = if (mine) {
        lerp(colors.surfaceGrey, colors.primary, if (colors.isDark) 0.26f else 0.13f)
    } else {
        colors.surfaceGrey
    }
    val textColor = colors.textPrimary
    val secondaryText = colors.textSecondary
    val quoteBackground = if (mine) colors.primary.copy(alpha = 0.10f) else colors.surface
    val chipBackground = colors.surface
    val shape = RoundedCornerShape(
        topStart = 14.dp,
        topEnd = 14.dp,
        bottomStart = if (mine) 14.dp else 4.dp,
        bottomEnd = if (mine) 4.dp else 14.dp,
    )

    /* The bubble never gets wider than ~84% of the row, so long text wraps
     * inside the frame on narrow phones instead of running off the screen. */
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
        val bubbleMax = (maxWidth * 0.84f).coerceAtMost(340.dp)
        if (abs(swipeOffset) > 10f) {
            Icon(
                imageVector = PinBomIcons.Reply,
                contentDescription = null,
                tint = colors.primary.copy(alpha = (abs(swipeOffset) / 80f).coerceIn(0.3f, 1f)),
                modifier = Modifier
                    .align(if (swipeOffset > 0) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = Dimens.md)
                    .size(18.dp),
            )
        }
        Column(
            Modifier
                .widthIn(min = 48.dp, max = bubbleMax)
                .graphicsLayer { translationX = swipeOffset }
                /* Long press opens the actions; a horizontal drag quotes the
                 * message. The drag detector consumes its moves, so a swipe
                 * never also fires the long press. */
                .pointerInput(message.id) { detectTapGestures(onLongPress = { onLongPress() }) }
                .pointerInput(message.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            swipeOffset = (swipeOffset + dragAmount).coerceIn(-maxSwipeOffset, maxSwipeOffset)
                            change.consume()
                        },
                        onDragEnd = {
                            if (abs(swipeOffset) >= swipeThreshold) onSwipeReply()
                            swipeOffset = 0f
                        },
                        onDragCancel = { swipeOffset = 0f },
                    )
                }
                .clip(shape)
                .background(bubbleColor)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            message.forwarded_pin?.let { pin ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface)
                        .pinbomClick(pressedScale = 0.98f, role = Role.Button, onClick = { onPinClick(pin.id) })
                        .padding(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = PinBomIcons.PushPin,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.chat_pin_forwarded),
                            style = PinBomText.micro,
                            color = colors.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    if (pin.image_url.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        PinImage(
                            url = imageUrl(baseUrl, pin.image_url),
                            seed = pin.id,
                            contentDescription = pin.title,
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            shape = RoundedCornerShape(8.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = pin.title,
                        style = PinBomText.pinTitle,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "@${pin.author_username}",
                        style = PinBomText.micro,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (message.body.isNotBlank()) Spacer(Modifier.height(Dimens.sm))
            }
            if (message.forwarded_pin_removed) {
                Text(
                    text = stringResource(R.string.chat_deleted_pin),
                    style = PinBomText.caption,
                    color = secondaryText,
                )
            }
            message.reply_preview?.let { preview ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(quoteBackground)
                        .pinbomClick(pressedScale = 0.99f, onClick = { onReplyPreviewClick(preview.id) })
                        .padding(horizontal = Dimens.xs, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                    Spacer(Modifier.width(Dimens.sm))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = preview.sender_name,
                            style = PinBomText.micro,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = preview.body.ifBlank { stringResource(R.string.chat_reply_preview) },
                            style = PinBomText.caption,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            message.media.forEach { media ->
                if (media.type == "voice") {
                    VoiceMessage(media = media, baseUrl = baseUrl, accessToken = accessToken, mine = mine)
                }
            }
            if (message.body.isNotBlank()) {
                Text(
                    text = message.body,
                    style = PinBomText.bodySmall,
                    color = textColor,
                    textAlign = TextAlign.Start,
                )
            }
            if (message.reactions.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.xs),
                    modifier = Modifier.padding(top = 5.dp),
                ) {
                    message.reactions.take(4).forEach { reaction ->
                        Surface(shape = CircleShape, color = chipBackground) {
                            Text(
                                text = "${reaction.emoji} ${reaction.count}",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                style = PinBomText.micro,
                                color = if (reaction.mine) colors.primary else colors.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.align(Alignment.End).padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (message.edited_at.isNotBlank()) {
                    Text(stringResource(R.string.chat_edited), style = PinBomText.micro, color = secondaryText)
                    Spacer(Modifier.width(Dimens.xs))
                }
                Text(
                    text = chatClockLabel(message.created_at),
                    style = PinBomText.micro,
                    color = colors.textTertiary,
                    maxLines = 1,
                )
                if (mine) {
                    Spacer(Modifier.width(3.dp))
                    Icon(
                        imageVector = if (message.read_by_peer) PinBomIcons.DoneAll else PinBomIcons.Check,
                        contentDescription = if (message.read_by_peer) stringResource(R.string.chat_read) else stringResource(R.string.chat_sent),
                        tint = if (message.read_by_peer) colors.primary else colors.textTertiary,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

/* ── Voice message ────────────────────────────────────────────────────────── */

@Composable
private fun VoiceMessage(media: ChatMedia, baseUrl: String, accessToken: String?, mine: Boolean) {
    val context = LocalContext.current
    val colors = PinBomTheme.colors
    val tint = colors.primary
    val idleTint = tint.copy(alpha = 0.38f)
    val bars = remember(media.url) { chatWaveform(media.url) }

    var player by remember(media.url) { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember(media.url) { mutableStateOf(false) }
    var preparing by remember(media.url) { mutableStateOf(false) }
    var positionMs by remember(media.url) { mutableIntStateOf(0) }
    var durationMs by remember(media.url) { mutableIntStateOf(media.duration_ms.coerceAtLeast(0)) }
    var failed by remember(media.url) { mutableStateOf(false) }

    DisposableEffect(media.url) {
        onDispose {
            runCatching { player?.release() }
            player = null
        }
    }
    LaunchedEffect(playing) {
        while (playing) {
            positionMs = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)
            delay(120)
        }
    }

    val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val shownTime = if (playing || positionMs > 0) positionMs else durationMs

    Row(
        modifier = Modifier.widthIn(min = 190.dp, max = 260.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f))
                .pinbomClick(enabled = media.url.isNotBlank(), pressedScale = 0.88f, role = Role.Button, onClick = {
                    if (playing) {
                        runCatching { player?.pause() }
                        playing = false
                    } else {
                        /* A paused or finished player is resumed in place: a
                         * plain start keeps the position, while a fresh
                         * prepareAsync would jump back to the beginning. */
                        val existing = player
                        val resumed = existing != null && runCatching { existing.start() }.isSuccess
                        if (resumed) {
                            playing = true
                        } else {
                            runCatching { existing?.release() }
                            player = null
                            preparing = true
                            failed = false
                            runCatching {
                                val next = MediaPlayer()
                                val headers = accessToken?.takeIf { it.isNotBlank() }
                                    ?.let { mapOf("Authorization" to "Bearer $it") }
                                    ?: emptyMap()
                                next.setDataSource(context, Uri.parse(imageUrl(baseUrl, media.url)), headers)
                                next.setOnPreparedListener { mp ->
                                    preparing = false
                                    val realDuration = mp.duration
                                    if (realDuration > 0) durationMs = realDuration
                                    mp.start()
                                    playing = true
                                }
                                next.setOnCompletionListener { mp ->
                                    playing = false
                                    positionMs = 0
                                    runCatching { mp.seekTo(0) }
                                }
                                next.setOnErrorListener { _, _, _ ->
                                    preparing = false
                                    playing = false
                                    failed = true
                                    true
                                }
                                next.prepareAsync()
                                player = next
                            }.onFailure {
                                preparing = false
                                failed = true
                            }
                        }
                    }
                }),
            contentAlignment = Alignment.Center,
        ) {
            when {
                preparing -> CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp, color = tint)
                failed -> Icon(PinBomIcons.Refresh, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                playing -> Icon(PinBomIcons.Pause, contentDescription = stringResource(R.string.chat_playing), tint = tint, modifier = Modifier.size(16.dp))
                else -> Icon(PinBomIcons.Play, contentDescription = stringResource(R.string.chat_voice_playback), tint = tint, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.width(Dimens.sm))
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            bars.forEachIndexed { index, fraction ->
                val played = bars.isNotEmpty() && index.toFloat() / bars.size <= progress
                Box(
                    Modifier
                        .width(2.5.dp)
                        .height((4 + fraction * 16).dp)
                        .clip(PinBomShape.pill)
                        .background(if (played) tint else idleTint),
                )
            }
        }
        Spacer(Modifier.width(Dimens.sm))
        Text(
            text = formatDuration(shownTime),
            style = PinBomText.micro,
            color = tint,
        )
    }
}

/* ── Composer ─────────────────────────────────────────────────────────────── */

@Composable
private fun ChatComposer(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    sending: Boolean,
    reply: ChatMessage?,
    onCancelReply: () -> Unit,
    emojiOpen: Boolean,
    onToggleEmoji: () -> Unit,
    onEmoji: (String) -> Unit,
    onAttach: () -> Unit,
    recording: Boolean,
    recordElapsedMs: Long,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PinBomTheme.colors
    val reduce = reduceMotion()
    val composing = draft.isNotBlank() || reply != null

    Surface(color = colors.background, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            HorizontalDivider(color = colors.divider)

            AnimatedVisibility(visible = reply != null, enter = fadeIn(tween(120)), exit = fadeOut(tween(90))) {
                reply?.let { target ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.sm, vertical = Dimens.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.width(3.dp).height(30.dp).clip(CircleShape).background(colors.primary))
                        Spacer(Modifier.width(Dimens.sm))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = target.sender.display_name.ifBlank { target.sender.username },
                                style = PinBomText.micro,
                                color = colors.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = target.body.ifBlank { stringResource(R.string.chat_reply_preview) },
                                style = PinBomText.caption,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box(
                            Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .pinbomClick(pressedScale = 0.9f, role = Role.Button, onClick = { onCancelReply() }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = PinBomIcons.Close,
                                contentDescription = stringResource(R.string.chat_reply_cancel),
                                tint = colors.textSecondary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = recording, enter = fadeIn(tween(120)), exit = fadeOut(tween(90))) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = Dimens.md, end = Dimens.sm, top = Dimens.xs, bottom = Dimens.xxs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error),
                    )
                    Spacer(Modifier.width(Dimens.sm))
                    Text(
                        text = formatDuration(recordElapsedMs.toInt()),
                        style = PinBomText.caption,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(Dimens.sm))
                    Text(
                        text = stringResource(R.string.chat_recording),
                        style = PinBomText.caption,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceGrey)
                            .pinbomClick(pressedScale = 0.88f, role = Role.Button, onClick = { onCancelRecording() }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = PinBomIcons.Close,
                            contentDescription = stringResource(R.string.chat_cancel_recording),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Spacer(Modifier.width(Dimens.xs))
                    PrimaryPillButton(
                        text = stringResource(R.string.chat_send_voice),
                        onClick = onStopRecording,
                        size = PillButtonSize.Small,
                    )
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = Dimens.sm, end = Dimens.sm, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                /* The pill: emoji, the field and the attach button live inside it,
                 * so the bar keeps one silhouette however tall the draft grows. */
                Row(
                    Modifier
                        .weight(1f)
                        .clip(PinBomShape.pill)
                        .background(colors.surface)
                        .border(1.dp, colors.divider, PinBomShape.pill)
                        .heightIn(min = 40.dp, max = 140.dp)
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    ComposerIconButton(
                        icon = if (emojiOpen) PinBomIcons.Keyboard else PinBomIcons.Emoji,
                        contentDescription = if (emojiOpen) stringResource(R.string.chat_emoji_close) else stringResource(R.string.chat_emoji_open),
                        onClick = onToggleEmoji,
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp, vertical = 10.dp)
                            /* A hardware keyboard's Enter sends when there is
                             * text, exactly like the round button; Shift+Enter
                             * and an empty field keep the newline. The handler
                             * sits on the ancestor because BasicTextField has no
                             * key-event parameter, and the preview pass runs
                             * parent -> child, so this sees Enter first. */
                            .onPreviewKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown || event.key != Key.Enter) {
                                    return@onPreviewKeyEvent false
                                }
                                if (chatEnterAction(event.isShiftPressed, draft.isNotBlank()) == ChatEnterAction.Send) {
                                    onSend()
                                    true
                                } else {
                                    false
                                }
                            },
                    ) {
                        if (draft.isEmpty()) {
                            Text(
                                text = stringResource(R.string.chat_composer_hint),
                                style = PinBomText.bodySmall,
                                color = colors.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = onDraftChange,
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = PinBomText.bodySmall.copy(color = colors.textPrimary, textAlign = TextAlign.Start),
                            cursorBrush = SolidColor(colors.primary),
                            maxLines = 5,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Default),
                        )
                    }
                    ComposerIconButton(
                        icon = PinBomIcons.Image,
                        contentDescription = stringResource(R.string.chat_attach_pin),
                        onClick = onAttach,
                    )
                }

                Spacer(Modifier.width(Dimens.sm))

                Box(
                    Modifier.size(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Crossfade(
                        targetState = composing,
                        animationSpec = if (reduce) androidx.compose.animation.core.snap() else tween(120),
                        label = "chatSendMorph",
                    ) { showSend ->
                        if (showSend) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(colors.primary)
                                    .pinbomClick(enabled = !sending, pressedScale = 0.9f, role = Role.Button, onClick = onSend),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (sending) {
                                    CircularProgressIndicator(
                                        Modifier.size(17.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                } else {
                                    Icon(
                                        imageVector = PinBomIcons.Send,
                                        contentDescription = stringResource(R.string.chat_send),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        } else {
                            RecordingButton(
                                recording = recording,
                                enabled = !sending,
                                onStart = onStartRecording,
                                onSend = onStopRecording,
                                onCancel = onCancelRecording,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = emojiOpen,
                enter = fadeIn(tween(120)) + androidx.compose.animation.expandVertically(),
                exit = fadeOut(tween(90)) + androidx.compose.animation.shrinkVertically(),
            ) {
                EmojiPanel(onEmoji = onEmoji, onClose = onToggleEmoji)
            }
        }
    }
}

/**
 * The round mic. A quick tap latches the recording (the bar above shows it and
 * the button becomes a stop); while recording, a tap sends and dragging up
 * cancels. A single, stable pointer handler owns all of it, so the recorder is
 * started on the main thread inside the handler and never restarts mid-gesture
 * when [recording] flips.
 */
@Composable
private fun RecordingButton(
    recording: Boolean,
    enabled: Boolean,
    onStart: () -> Unit,
    onSend: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = PinBomTheme.colors
    val startNow by rememberUpdatedState(onStart)
    val sendNow by rememberUpdatedState(onSend)
    val cancelNow by rememberUpdatedState(onCancel)
    val enabledNow by rememberUpdatedState(enabled)
    val recordingNow by rememberUpdatedState(recording)
    val label = stringResource(if (recording) R.string.chat_record_stop else R.string.chat_record_start)

    Box(
        Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(if (recording) MaterialTheme.colorScheme.error else colors.primary)
            .pointerInput(Unit) {
                val cancelSlop = 56.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (!enabledNow) return@awaitEachGesture
                    val wasRecording = recordingNow
                    if (!wasRecording) startNow()
                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        /* Dragging up past the slop throws the recording away,
                         * the same gesture every messenger teaches. */
                        if (down.position.y - change.position.y > cancelSlop) cancelled = true
                        if (!change.pressed) {
                            break
                        }
                        change.consume()
                    }
                    when {
                        cancelled -> cancelNow()
                        wasRecording -> sendNow()
                    }
                }
            }
            .semantics {
                contentDescription = label
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (recording) PinBomIcons.Stop else PinBomIcons.Mic,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ComposerIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = PinBomTheme.colors
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .pinbomClick(pressedScale = 0.9f, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun EmojiPanel(onEmoji: (String) -> Unit, onClose: () -> Unit) {
    val colors = PinBomTheme.colors
    var category by remember { mutableStateOf(ChatEmojiPalette.categories.first().id) }
    val active = ChatEmojiPalette.categories.firstOrNull { it.id == category } ?: ChatEmojiPalette.categories.first()
    val labels = mapOf(
        "smileys" to stringResource(R.string.chat_emoji_cat_smileys),
        "gestures" to stringResource(R.string.chat_emoji_cat_gestures),
        "hearts" to stringResource(R.string.chat_emoji_cat_hearts),
        "objects" to stringResource(R.string.chat_emoji_cat_objects),
    )

    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(top = Dimens.xs, bottom = Dimens.xs),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Dimens.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.xxs),
        ) {
            ChatEmojiPalette.categories.forEach { item ->
                val selected = item.id == active.id
                Text(
                    text = labels[item.id].orEmpty(),
                    style = PinBomText.caption,
                    color = if (selected) colors.primary else colors.textSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(PinBomShape.pill)
                        .background(if (selected) colors.primary.copy(alpha = 0.10f) else androidx.compose.ui.graphics.Color.Transparent)
                        .pinbomClick(pressedScale = 0.95f, role = Role.Button, onClick = { category = item.id })
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            Spacer(Modifier.width(Dimens.xs))
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .pinbomClick(pressedScale = 0.9f, role = Role.Button, onClick = { onClose() }),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = PinBomIcons.Keyboard,
                    contentDescription = stringResource(R.string.chat_emoji_close),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        Spacer(Modifier.height(Dimens.xxs))
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 224.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.sm, vertical = Dimens.xxs),
        ) {
            active.emojis.chunked(8).forEach { rowEmojis ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    rowEmojis.forEach { emoji ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(40.dp)
                                .pinbomClick(pressedScale = 0.85f, role = Role.Button, onClick = { onEmoji(emoji) }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                    repeat(8 - rowEmojis.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/* ── Chat timeline & formatting (pure, unit-tested) ───────────────────────── */

internal sealed interface ChatTimelineRow {
    val key: String

    data class Day(val dayKey: String) : ChatTimelineRow {
        override val key: String get() = "day:$dayKey"
    }

    data class Message(val message: ChatMessage) : ChatTimelineRow {
        override val key: String get() = "msg:${message.id}"
    }
}

/** Inserts one day pill wherever the local calendar day changes. */
internal fun chatTimeline(messages: List<ChatMessage>): List<ChatTimelineRow> {
    val out = ArrayList<ChatTimelineRow>(messages.size + 4)
    var lastDay: String? = null
    messages.forEach { message ->
        val day = chatDayKey(message.created_at)
        if (day.isNotBlank() && day != lastDay) {
            out += ChatTimelineRow.Day(day)
            lastDay = day
        }
        out += ChatTimelineRow.Message(message)
    }
    return out
}

/** The local calendar day ("2026-11-30") of an API timestamp, or "" if unknown. */
internal fun chatDayKey(value: String, zone: TimeZone = TimeZone.getDefault()): String {
    val instant = parseChatInstant(value, zone) ?: return ""
    return SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { timeZone = zone }.format(instant)
}

/** "10:04" in the given zone, or "" when the timestamp is not parseable. */
internal fun chatClockOf(value: String, zone: TimeZone = TimeZone.getDefault()): String {
    val instant = parseChatInstant(value, zone) ?: return legacyClock(value)
    return SimpleDateFormat("HH:mm", Locale.ROOT).apply { timeZone = zone }.format(instant)
}

/** Time label for a bubble, with the app's digits. */
@Composable
private fun chatClockLabel(value: String): String {
    val clock = remember(value) { chatClockOf(value) }
    val persian = Localizer.isPersian
    return if (clock.isBlank()) stringResource(R.string.chat_now) else if (persian) faDigits(clock) else clock
}

/**
 * Day pill wording: «امروز», «دیروز», then the calendar date. The date is
 * localised with ICU when the platform has the locale (Persian gets the
 * Jalali date and Persian digits — `SimpleDateFormat` never would), and falls
 * back to the ISO day when it does not.
 */
@Composable
private fun ChatDayPill(dayKey: String) {
    /* Recomputed on every recomposition the list asks for, never cached: a
     * conversation left open across midnight must move "today" with the clock,
     * and `chatDayKey` is cheap (one regex over a 24-char instant). */
    val todayKey = remember { chatDayKey(java.time.Instant.now().toString()) }
    val daysAgo = remember(dayKey, todayKey) { chatDaysBetween(dayKey, todayKey) }
    val label = when (daysAgo) {
        0 -> stringResource(R.string.chat_day_today)
        1 -> stringResource(R.string.time_yesterday)
        else -> chatDayDateLabel(dayKey)
    }
    Row(Modifier.fillMaxWidth().padding(vertical = Dimens.xs), horizontalArrangement = Arrangement.Center) {
        Text(
            text = label,
            style = PinBomText.micro,
            color = PinBomTheme.colors.textSecondary,
            modifier = Modifier
                .clip(PinBomShape.pill)
                .background(PinBomTheme.colors.surfaceGrey)
                .padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

/** «۲۰ آبان ۱۴۰۵» / “30 Nov 2026”; the ISO day if the platform cannot format it. */
@Composable
private fun chatDayDateLabel(dayKey: String): String {
    val persian = Localizer.isPersian
    val locale = remember(persian) { if (persian) Locale("fa", "IR") else Locale.ENGLISH }
    return remember(dayKey, locale) { chatDayDate(dayKey, locale) }
}

internal fun chatDayDate(dayKey: String, locale: Locale): String {
    val parts = chatDateParts(dayKey) ?: return dayKey
    val date = GregorianCalendar(parts[0], parts[1] - 1, parts[2], 12, 0, 0).time
    val formatted = formatChatDay(date, locale) ?: return dayKey
    return if (locale.language == "fa") faDigits(formatted) else formatted
}

/** ICU first (fa-IR gives the Persian calendar), java.text only as a fallback. */
private fun formatChatDay(date: Date, locale: Locale): String? = runCatching {
    if (android.os.Build.VERSION.SDK_INT >= 26) {
        android.icu.text.SimpleDateFormat("d MMM yyyy", android.icu.util.ULocale.forLocale(locale)).apply {
            timeZone = android.icu.util.TimeZone.getDefault()
        }.format(date)
    } else {
        SimpleDateFormat("d MMM yyyy", locale).format(date)
    }
}.getOrNull()

/**
 * Whole days from [dayKey] to [todayKey]; null when either is not a day.
 * Counted on the decoded calendar — difference between the two local
 * midnights — so a DST switch inside the span cannot turn 1 day into 0.
 */
internal fun chatDaysBetween(dayKey: String, todayKey: String): Int? {
    val from = chatDateParts(dayKey) ?: return null
    val to = chatDateParts(todayKey) ?: return null
    val zone = TimeZone.getDefault()
    fun midnight(parts: IntArray): Long =
        GregorianCalendar(zone).apply {
            clear()
            set(parts[0], parts[1] - 1, parts[2], 0, 0, 0)
        }.timeInMillis
    return Math.round((midnight(to) - midnight(from)) / 86_400_000.0).toInt()
}

/** "2026-11-30" → [2026, 11, 30]; null for anything else. */
internal fun chatDateParts(dayKey: String): IntArray? {
    val match = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").matchEntire(dayKey.trim()) ?: return null
    val (year, month, day) = match.destructured
    return intArrayOf(year.toInt(), month.toInt(), day.toInt())
}

/** Stable waveform for a voice note: 26 bars, 0.25…1.0, derived from the URL. */
internal fun chatWaveform(seed: String, bars: Int = 26): List<Float> {
    var state = seed.fold(7L) { acc, char -> acc * 31 + char.code }
    if (state == 0L) state = 11L
    return List(bars) {
        state = state * 6364136223846793005L + 1442695040888963407L
        val unit = ((state ushr 33).toInt() and 0x7FFF).toFloat() / 0x7FFF.toFloat()
        (0.25f + unit * 0.75f)
    }
}

private val CHAT_INSTANT = Regex(
    "^(\\d{4})-(\\d{1,2})-(\\d{1,2})(?:[T ](\\d{1,2}):(\\d{2})(?::(\\d{2}))?(?:[.,](\\d{1,9}))?)?\\s*(Z|[+-]\\d{2}(?::?\\d{2})?)?$",
    RegexOption.IGNORE_CASE,
)

/**
 * Parses the API's timestamps and returns the real instant.
 *
 * Accepted: `2026-11-30T10:04:05Z`, the same with `+03:30`, `+0330` or `+03`,
 * with 0-9 fractional digits (Go's RFC3339Nano and `Instant.toString()` both
 * print more than three), and the bare `2026-11-30 09:05:07` / `2026-11-30`.
 *
 * A timestamp with no offset is UTC. That is what the server's database writes
 * and what the rest of the app assumes (see `parseTimestamp`); reading it in the
 * phone's zone shifted every clock by the zone offset. Anything unparseable by
 * the strict regex falls back to the app-wide [parseTimestamp] instead of
 * showing raw text from the string.
 */
private fun parseChatInstant(value: String, @Suppress("UNUSED_PARAMETER") zone: TimeZone): Date? {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return null
    val match = CHAT_INSTANT.matchEntire(trimmed)
        ?: return parseTimestamp(trimmed)?.let { Date(it) }
    val g = match.groupValues
    val offset = g[8]
    val parsedZone: TimeZone = when {
        offset.isBlank() || offset.equals("Z", ignoreCase = true) -> TimeZone.getTimeZone("UTC")
        else -> {
            /* A fixed-offset zone is built from the digits themselves: a lookup
             * by id would silently fall back to GMT. */
            val digits = offset.drop(1).replace(":", "")
            val minutes = digits.take(2).toInt() * 60 + digits.drop(2).take(2).ifBlank { "0" }.toInt()
            val sign = if (offset.startsWith("-")) -1 else 1
            SimpleTimeZone(sign * minutes * 60_000, "chat-offset")
        }
    }
    val calendar = GregorianCalendar(parsedZone)
    calendar.isLenient = false
    calendar.clear()
    calendar.set(
        g[1].toInt(), g[2].toInt() - 1, g[3].toInt(),
        g[4].ifBlank { "0" }.toInt(),
        g[5].ifBlank { "0" }.toInt(),
        g[6].ifBlank { "0" }.toInt(),
    )
    if (g[7].isNotBlank()) calendar.set(Calendar.MILLISECOND, g[7].take(3).padEnd(3, '0').toInt())
    return runCatching { calendar.time }.getOrNull()
}

/** A bare "HH:mm" (very old servers) has no date to convert, so it is shown as sent. */
private fun legacyClock(value: String): String {
    val bare = value.trim()
    return if (Regex("^\\d{1,2}:\\d{2}$").matches(bare)) bare else ""
}

private fun formatDuration(durationMs: Int): String {
    val totalSeconds = (durationMs / 1000).coerceAtLeast(0)
    return String.format(Locale.ROOT, "%d:%02d", totalSeconds / 60, totalSeconds % 60)
}
