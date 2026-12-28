package com.littleredbigstudio.model

import kotlinx.serialization.Serializable

@Serializable
enum class StudioTab(val label: String) {
    HOME("Home"),
    CREATE("Create"),
    MIX("Mix"),
    VIDEO("Video"),
    ARTISTS("Artists"),
}

@Serializable
enum class BuddyStatus(val label: String) {
    IDLE("Ready"),
    LISTENING("Listening"),
    THINKING("Thinking"),
    WORKING("Working"),
    SUCCESS("Sorted"),
    ERROR("Needs another go"),
}

@Serializable
enum class BuddyTask(val title: String, val copy: String, val targetTab: StudioTab, val capability: String) {
    MUSIC("Make music", "Turn an idea, lyric or reference into music.", StudioTab.CREATE, "music"),
    VOICE("Work on vocals", "Transform, polish or develop a vocal.", StudioTab.MIX, "tts"),
    STEMS("Clean the track", "Separate and prepare the parts of your song.", StudioTab.MIX, "stems"),
    ARTWORK("Create artwork", "Build a visual world around your music.", StudioTab.VIDEO, "image"),
    VIDEO("Make a music video", "Turn your track and visuals into a story.", StudioTab.VIDEO, "video"),
    WRITING("Write with Buddy", "Draft, refine and sharpen your words.", StudioTab.CREATE, "chat"),
}

@Serializable
data class QRangeSettings(
    val range: Float = 64f,
    val warmth: Float = 58f,
    val glue: Float = 72f,
    val ceilingDb: Float = -0.3f,
)

@Serializable
data class StemLevels(
    val vocals: Float = 82f,
    val drums: Float = 76f,
    val bass: Float = 71f,
    val other: Float = 68f,
)

@Serializable
data class ChatAttachment(
    val id: String,
    val name: String,
    val mimeType: String,
    val uriString: String,
)

@Serializable
data class BuddyMessage(
    val id: String,
    val isUser: Boolean,
    val content: String,
    val createdAt: Long,
    val attachments: List<ChatAttachment> = emptyList(),
)

@Serializable
data class BuddyVoiceProfile(
    val mode: String = "preset", // "preset" or "clone"
    val speakerId: String = "Red",
    val language: String = "English",
    val mood: String = "natural",
    val tone: String = "conversational",
    val referenceName: String? = null,
    val referenceUri: String? = null,
    val referenceTranscript: String = "",
    val cloneVerified: Boolean = false,
)

@Serializable
data class StudioMediaItem(
    val id: String,
    val name: String,
    val uriString: String,
    val kind: String, // "audio", "image", "text"
)

@Serializable
data class StudioArtifact(
    val id: String,
    val title: String,
    val kind: String, // "audio", "image", "video", "lyrics", "storyboard"
    val provider: String,
    val contentText: String? = null,
    val uriString: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class CreatorProfile(
    val id: String = "local-creator",
    val displayName: String = "Little Red",
    val handle: String = "littlered",
    val stationName: String = "Little Red's Official Station",
    val bio: String = "Independent music, vocals, artwork, and visual worlds crafted in Little Red's Big Studio.",
    val websiteUrl: String = DEFAULT_WEBSITE_URL,
    val isPublic: Boolean = true,
) {
    companion object {
        const val DEFAULT_WEBSITE_URL = "https://youtube.com/@little-red-big-smile?si=U1pBT09zB91GBrW3"
    }
}

@Serializable
data class StationItem(
    val id: String,
    val kind: String, // "music", "video", "artwork", "beat", "other"
    val title: String,
    val description: String = "",
    val assetUrl: String,
    val visibility: String = "public",
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class EntitlementState(
    val signedIn: Boolean = false,
    val email: String? = null,
    val trialActive: Boolean = false,
    val trialEndsAt: String? = null,
    val unlimited: Boolean = false,
    val buddyUnleashed: Boolean = false,
    val modeLabel: String = "Local-first",
)

@Serializable
data class StudioPersistedState(
    val title: String = "",
    val brief: String = "",
    val direction: String = "",
    val lyrics: String = "",
    val storyboard: String = "",
    val sceneCount: Int = 10,
    val bpm: Int = 120,
    val audioName: String? = null,
    val audioUri: String? = null,
    val referenceImageName: String? = null,
    val referenceImageUri: String? = null,
    val sourceAudioName: String? = null,
    val sourceAudioUri: String? = null,
    val refVoiceName: String? = null,
    val refVoiceUri: String? = null,
    val qRange: QRangeSettings = QRangeSettings(),
    val stemLevels: StemLevels = StemLevels(),
    val voiceProfile: BuddyVoiceProfile = BuddyVoiceProfile(),
    val chatMessages: List<BuddyMessage> = emptyList(),
    val artifacts: List<StudioArtifact> = emptyList(),
    val uploadedFiles: List<StudioMediaItem> = emptyList(),
    val profile: CreatorProfile = CreatorProfile(),
    val stationItems: List<StationItem> = emptyList(),
    val entitlement: EntitlementState = EntitlementState(),
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: String? = null,
)
