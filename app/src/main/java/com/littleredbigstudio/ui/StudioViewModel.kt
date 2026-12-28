package com.littleredbigstudio.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.littleredbigstudio.StudioApplication
import com.littleredbigstudio.model.BuddyCatalog
import com.littleredbigstudio.model.BuddyMessage
import com.littleredbigstudio.model.BuddyStatus
import com.littleredbigstudio.model.BuddyTask
import com.littleredbigstudio.model.BuddyVoiceProfile
import com.littleredbigstudio.model.ChatAttachment
import com.littleredbigstudio.model.CreatorProfile
import com.littleredbigstudio.model.EntitlementState
import com.littleredbigstudio.model.QRangeSettings
import com.littleredbigstudio.model.StationItem
import com.littleredbigstudio.model.StemLevels
import com.littleredbigstudio.model.StudioArtifact
import com.littleredbigstudio.model.StudioMediaItem
import com.littleredbigstudio.model.StudioPersistedState
import com.littleredbigstudio.model.StudioTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

data class StudioUiState(
    val loaded: Boolean = false,
    val activeTab: StudioTab = StudioTab.HOME,
    val studio: StudioPersistedState = StudioPersistedState(),
    val buddyStatus: BuddyStatus = BuddyStatus.IDLE,
    val buddyMessage: String = BuddyCatalog.lineFor(BuddyStatus.IDLE),
    val chatStatus: String = "Buddy is ready.",
    val chatBusy: Boolean = false,
    val muted: Boolean = false,
    val pendingAttachments: List<ChatAttachment> = emptyList(),
    val createStatus: String = "Buddy will choose a compatible free route and verify the returned result.",
    val createBusy: Boolean = false,
    val qRangeApplied: Boolean = false,
    val authBusy: Boolean = false,
    val authFeedback: String? = null,
    val stationError: String? = null,
    val openPanelRequest: String? = null,
    val lastTranscript: String = "",
    val publicStationLoading: Boolean = false,
    val publicStationProfile: CreatorProfile? = null,
    val publicStationItems: List<StationItem> = emptyList(),
)

class StudioViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {
    private val app = application as StudioApplication
    private val repo = app.studioRepository
    private val supabase = app.supabaseRepository

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    val isSupabaseConfigured: Boolean
        get() = supabase.isConfigured

    init {
        tts = TextToSpeech(application, this)
        viewModelScope.launch {
            repo.stateFlow.collect { saved ->
                _uiState.update { current ->
                    current.copy(loaded = true, studio = saved)
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            ttsReady = true
        }
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }

    private fun updateStudio(transform: (StudioPersistedState) -> StudioPersistedState) {
        val next = transform(_uiState.value.studio)
        _uiState.update { it.copy(studio = next) }
        viewModelScope.launch { repo.save(next) }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun chooseBuddyTask(task: BuddyTask) {
        _uiState.update {
            it.copy(
                activeTab = task.targetTab,
                buddyStatus = BuddyStatus.THINKING,
                buddyMessage = "Opening ${task.title} — ${BuddyCatalog.lineFor(BuddyStatus.THINKING, 0)}",
            )
        }
    }

    fun jumpToPanel(panelId: String) {
        val targetTab = when (panelId) {
            "audio-voice-file-uploads", "red-qrange", "stem-studio" -> StudioTab.MIX
            "automated-storyboarding", "full-music-video" -> StudioTab.VIDEO
            else -> StudioTab.CREATE
        }
        _uiState.update { it.copy(activeTab = targetTab, openPanelRequest = panelId) }
    }

    fun clearOpenPanelRequest() {
        _uiState.update { it.copy(openPanelRequest = null) }
    }

    fun toggleMute() {
        val nowMuted = !_uiState.value.muted
        if (nowMuted) tts?.stop()
        _uiState.update { it.copy(muted = nowMuted) }
    }

    fun addAttachment(attachment: ChatAttachment) {
        _uiState.update { current ->
            current.copy(
                pendingAttachments = (current.pendingAttachments + attachment).takeLast(6),
                chatStatus = "Attached ${attachment.name}. Ask Buddy about it.",
            )
        }
    }

    fun removeAttachment(id: String) {
        _uiState.update { current ->
            current.copy(pendingAttachments = current.pendingAttachments.filterNot { it.id == id })
        }
    }

    fun setBuddyListening(listening: Boolean, statusMessage: String? = null) {
        _uiState.update {
            it.copy(
                buddyStatus = if (listening) BuddyStatus.LISTENING else BuddyStatus.IDLE,
                buddyMessage = statusMessage ?: BuddyCatalog.lineFor(if (listening) BuddyStatus.LISTENING else BuddyStatus.IDLE),
                chatStatus = statusMessage ?: if (listening) "Listening… speak to Buddy." else "Buddy is ready.",
            )
        }
    }

    fun setTranscript(text: String) {
        _uiState.update { it.copy(lastTranscript = text) }
    }

    fun sendChatMessage(rawText: String, fromSpeech: Boolean = false) {
        val clean = rawText.trim()
        if (clean.isEmpty() || _uiState.value.chatBusy) return
        val attachments = _uiState.value.pendingAttachments
        val userMsg = BuddyMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            content = clean,
            createdAt = System.currentTimeMillis(),
            attachments = attachments,
        )
        _uiState.update {
            it.copy(
                chatBusy = true,
                buddyStatus = BuddyStatus.THINKING,
                buddyMessage = BuddyCatalog.lineFor(BuddyStatus.THINKING, 0),
                chatStatus = if (fromSpeech) "Buddy heard you — thinking…" else "Buddy is thinking…",
                pendingAttachments = emptyList(),
            )
        }
        updateStudio { it.copy(chatMessages = (it.chatMessages + userMsg).takeLast(60)) }

        viewModelScope.launch {
            val chatState = _uiState.value.studio
            val useLiveAi = supabase.isConfigured && !chatState.accessToken.isNullOrBlank()
            val result = if (useLiveAi) {
                supabase.chatWithBuddy(
                    messages = chatState.chatMessages.takeLast(20),
                    accessToken = chatState.accessToken.orEmpty(),
                )
            } else {
                delay(320)
                Result.success(BuddyCatalog.composeLocalReply(clean, attachments.size, chatState))
            }

            result.onSuccess { reply ->
                val assistantMsg = BuddyMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    content = reply,
                    createdAt = System.currentTimeMillis(),
                )
                updateStudio { it.copy(chatMessages = (it.chatMessages + assistantMsg).takeLast(60)) }
                _uiState.update {
                    it.copy(
                        chatBusy = false,
                        buddyStatus = BuddyStatus.SUCCESS,
                        buddyMessage = BuddyCatalog.lineFor(BuddyStatus.SUCCESS, 0),
                        chatStatus = when {
                            useLiveAi -> if (it.muted) "Gemini replied." else "Gemini replied with voice."
                            !supabase.isConfigured -> "Offline reply — live AI isn't configured in this build."
                            else -> "Offline reply — sign in to use live AI."
                        },
                    )
                }
                if (!_uiState.value.muted) speakText(reply.take(400))
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        chatBusy = false,
                        buddyStatus = BuddyStatus.ERROR,
                        buddyMessage = BuddyCatalog.lineFor(BuddyStatus.ERROR, 0),
                        chatStatus = error.message ?: "Live AI request failed. Check your connection and try again.",
                    )
                }
            }
        }
    }

    fun clearChatHistory() {
        updateStudio { it.copy(chatMessages = emptyList()) }
        _uiState.update { it.copy(lastTranscript = "", chatStatus = "Chat history cleared.") }
    }

    fun speakText(text: String) {
        if (!ttsReady) return
        val voice = _uiState.value.studio.voiceProfile
        val locale = when (voice.language) {
            "Spanish" -> Locale("es", "ES")
            "French" -> Locale.FRANCE
            "German" -> Locale.GERMANY
            "Italian" -> Locale.ITALY
            "Portuguese" -> Locale("pt", "BR")
            "Chinese" -> Locale.CHINESE
            "Japanese" -> Locale.JAPANESE
            "Korean" -> Locale.KOREAN
            "Russian" -> Locale("ru", "RU")
            else -> Locale.US
        }
        tts?.language = locale
        val pitch = when (voice.speakerId) {
            "Uncle_Fu" -> 0.80f
            "Ryan" -> 0.90f
            "Aiden", "Dylan" -> 1.05f
            "Vivian", "Ono_Anna" -> 1.15f
            "Serena", "Sohee" -> 1.08f
            "Eric" -> 0.96f
            else -> 1.0f
        }
        val rate = when (voice.mood) {
            "calm", "reassuring", "serious" -> 0.92f
            "energetic", "excited", "playful" -> 1.08f
            else -> 1.0f
        }
        tts?.setPitch(pitch)
        tts?.setSpeechRate(rate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "buddy_${System.currentTimeMillis()}")
    }

    fun previewBuddyVoice() {
        val sample = "Hi, I'm Buddy from Little Red's Big Studio. Let's make something brilliant."
        speakText(sample)
        val label = BuddyCatalog.VOICE_PRESETS.find { it.id == _uiState.value.studio.voiceProfile.speakerId }?.label ?: "Red"
        _uiState.update { it.copy(chatStatus = "Playing device voice preview tuned for $label.") }
    }

    fun updateVoiceProfile(transform: (BuddyVoiceProfile) -> BuddyVoiceProfile) {
        updateStudio { it.copy(voiceProfile = transform(it.voiceProfile)) }
    }

    fun clearVoiceClone() {
        updateStudio { state ->
            state.copy(
                voiceProfile = state.voiceProfile.copy(
                    mode = "preset",
                    speakerId = state.voiceProfile.speakerId.ifBlank { "Red" },
                    referenceName = null,
                    referenceUri = null,
                    referenceTranscript = "",
                    cloneVerified = false,
                ),
            )
        }
    }

    fun updateBrief(brief: String) = updateStudio { it.copy(brief = brief) }
    fun updateLyrics(lyrics: String) = updateStudio { it.copy(lyrics = lyrics) }
    fun updateTitle(title: String) = updateStudio { it.copy(title = title) }
    fun updateDirection(direction: String) = updateStudio { it.copy(direction = direction) }
    fun updateSceneCount(count: Int) = updateStudio { it.copy(sceneCount = count.coerceIn(3, 24)) }

    fun setSourceAudio(name: String, uriString: String) {
        updateStudio { it.copy(sourceAudioName = name, sourceAudioUri = uriString) }
        _uiState.update { it.copy(createStatus = "Source audio ready: $name") }
    }

    fun setRefVoice(name: String, uriString: String) {
        updateStudio { it.copy(refVoiceName = name, refVoiceUri = uriString) }
        _uiState.update { it.copy(createStatus = "Reference voice ready: $name") }
    }

    fun draftLyricsLocally() {
        val brief = _uiState.value.studio.brief
        val draft = BuddyCatalog.buildLyricsTemplate(brief)
        val artifact = StudioArtifact(
            id = UUID.randomUUID().toString(),
            title = _uiState.value.studio.title.ifBlank { "Original Lyrics Draft" },
            kind = "lyrics",
            provider = "Little Red's Big Studio — Local Writer",
            contentText = draft,
        )
        updateStudio { state ->
            state.copy(
                lyrics = draft,
                artifacts = (listOf(artifact) + state.artifacts).take(20),
            )
        }
        _uiState.update {
            it.copy(
                createStatus = "Lyrics drafted locally and saved to your session. Tweak freely or launch Qwen3 Free Chat.",
                buddyStatus = BuddyStatus.SUCCESS,
                buddyMessage = BuddyCatalog.lineFor(BuddyStatus.SUCCESS, 1),
            )
        }
    }

    fun removeArtifact(id: String) {
        updateStudio { state -> state.copy(artifacts = state.artifacts.filterNot { it.id == id }) }
    }

    fun setCreateStatus(message: String) {
        _uiState.update { it.copy(createStatus = message) }
    }

    fun addUploadedFile(item: StudioMediaItem) {
        updateStudio { state ->
            val updatedFiles = (listOf(item) + state.uploadedFiles).take(24)
            when (item.kind) {
                "audio" -> state.copy(
                    uploadedFiles = updatedFiles,
                    audioName = item.name,
                    audioUri = item.uriString,
                )
                "image" -> state.copy(
                    uploadedFiles = updatedFiles,
                    referenceImageName = item.name,
                    referenceImageUri = item.uriString,
                )
                else -> state.copy(uploadedFiles = updatedFiles)
            }
        }
    }

    fun removeUploadedFile(id: String) {
        updateStudio { state -> state.copy(uploadedFiles = state.uploadedFiles.filterNot { it.id == id }) }
    }

    fun updateQRange(transform: (QRangeSettings) -> QRangeSettings) {
        updateStudio { it.copy(qRange = transform(it.qRange)) }
    }

    fun applyQRange() {
        _uiState.update { it.copy(qRangeApplied = true) }
        viewModelScope.launch {
            delay(1600)
            _uiState.update { it.copy(qRangeApplied = false) }
        }
    }

    fun updateStemLevels(transform: (StemLevels) -> StemLevels) {
        updateStudio { it.copy(stemLevels = transform(it.stemLevels)) }
    }

    fun buildStoryboard() {
        val studio = _uiState.value.studio
        val baseDir = studio.direction.trim().ifBlank { "cinematic performance with evolving visual motifs" }
        val result = BuddyCatalog.buildLocalStoryboard(baseDir, studio.sceneCount, studio.title)
        val artifact = StudioArtifact(
            id = UUID.randomUUID().toString(),
            title = "${studio.title.ifBlank { "Untitled Track" }} Storyboard (${studio.sceneCount} scenes)",
            kind = "storyboard",
            provider = "Local Storyboard Builder",
            contentText = result,
        )
        updateStudio {
            it.copy(
                direction = baseDir,
                storyboard = result,
                artifacts = (listOf(artifact) + it.artifacts).take(20),
            )
        }
    }

    fun updateProfile(displayName: String, handle: String, stationName: String, bio: String, website: String) {
        val cleanHandle = handle.lowercase().replace(Regex("[^a-z0-9_-]"), "")
        updateStudio { state ->
            state.copy(
                profile = state.profile.copy(
                    displayName = displayName.trim().ifBlank { "Creator" },
                    handle = cleanHandle.ifBlank { "creator" },
                    stationName = stationName.trim().ifBlank { "Official Station" },
                    bio = bio.trim(),
                    websiteUrl = website.trim(),
                ),
            )
        }
        _uiState.update { it.copy(stationError = null) }
    }

    fun publishStationItem(kind: String, title: String, assetUrl: String, description: String) {
        val cleanTitle = title.trim()
        val cleanUrl = assetUrl.trim()
        if (cleanTitle.isEmpty()) {
            _uiState.update { it.copy(stationError = "Enter a release or project title.") }
            return
        }
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://") && !cleanUrl.startsWith("content://")) {
            _uiState.update {
                it.copy(stationError = "Publishing requires a valid playable/viewable URL (https://, http://, or local content URI). Placeholder IDs are rejected.")
            }
            return
        }
        val item = StationItem(
            id = UUID.randomUUID().toString(),
            kind = kind,
            title = cleanTitle,
            description = description.trim(),
            assetUrl = cleanUrl,
            visibility = "public",
        )
        updateStudio { it.copy(stationItems = listOf(item) + it.stationItems) }
        _uiState.update { it.copy(stationError = null) }
    }

    fun deleteStationItem(id: String) {
        updateStudio { state -> state.copy(stationItems = state.stationItems.filterNot { it.id == id }) }
    }

    fun loadPublicStation(handle: String) {
        val clean = handle.trim().lowercase()
        val local = _uiState.value.studio
        if (clean == local.profile.handle.lowercase()) {
            _uiState.update {
                it.copy(
                    publicStationLoading = false,
                    publicStationProfile = local.profile,
                    publicStationItems = local.stationItems,
                )
            }
            return
        }
        _uiState.update { it.copy(publicStationLoading = true) }
        viewModelScope.launch {
            val result = supabase.fetchPublicStation(clean)
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        publicStationLoading = false,
                        publicStationProfile = data?.profile,
                        publicStationItems = data?.items.orEmpty(),
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        publicStationLoading = false,
                        publicStationProfile = null,
                        publicStationItems = emptyList(),
                    )
                }
            }
        }
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.length < 8) {
            _uiState.update { it.copy(authFeedback = "Enter a valid email and an 8+ character password.") }
            return
        }
        _uiState.update { it.copy(authBusy = true, authFeedback = null) }
        viewModelScope.launch {
            val res = supabase.signIn(email.trim(), password)
            res.onSuccess { auth ->
                updateStudio { state ->
                    state.copy(
                        accessToken = auth.accessToken,
                        refreshToken = auth.refreshToken,
                        userId = auth.userId,
                        profile = state.profile.copy(displayName = auth.displayName),
                        entitlement = EntitlementState(
                            signedIn = true,
                            email = auth.email,
                            trialActive = true,
                            modeLabel = "Cloud account",
                        ),
                    )
                }
                _uiState.update { it.copy(authBusy = false, authFeedback = "Signed in as ${auth.email}.") }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(authBusy = false, authFeedback = err.message ?: "Sign in failed.") }
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.length < 8) {
            _uiState.update { it.copy(authFeedback = "Enter a valid email and an 8+ character password.") }
            return
        }
        _uiState.update { it.copy(authBusy = true, authFeedback = null) }
        viewModelScope.launch {
            val res = supabase.signUp(email.trim(), password, displayName.ifBlank { "Creator" })
            res.onSuccess { auth ->
                updateStudio { state ->
                    state.copy(
                        accessToken = auth.accessToken,
                        refreshToken = auth.refreshToken,
                        userId = auth.userId,
                        profile = state.profile.copy(displayName = auth.displayName),
                        entitlement = EntitlementState(
                            signedIn = true,
                            email = auth.email,
                            trialActive = true,
                            modeLabel = "Cloud account",
                        ),
                    )
                }
                _uiState.update { it.copy(authBusy = false, authFeedback = "Welcome to the Studio, ${auth.displayName}!") }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(authBusy = false, authFeedback = err.message ?: "Could not create account.") }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(authFeedback = "Enter your account email first.") }
            return
        }
        _uiState.update { it.copy(authBusy = true, authFeedback = null) }
        viewModelScope.launch {
            val res = supabase.sendPasswordReset(email.trim())
            res.onSuccess {
                _uiState.update { it.copy(authBusy = false, authFeedback = "Password reset email sent.") }
            }.onFailure { err ->
                _uiState.update { it.copy(authBusy = false, authFeedback = err.message ?: "Reset request failed.") }
            }
        }
    }

    fun signOut() {
        updateStudio { state ->
            state.copy(
                accessToken = null,
                refreshToken = null,
                userId = null,
                entitlement = EntitlementState(),
            )
        }
        _uiState.update { it.copy(authFeedback = "Signed out. Local studio projects remain on this device.") }
    }

    fun clearAuthFeedback() {
        _uiState.update { it.copy(authFeedback = null) }
    }

    fun openExternalUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(intent)
        }
    }

    fun shareText(title: String, text: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(intent, "Share from Little Red's Big Studio").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(chooser)
        }
    }
}
