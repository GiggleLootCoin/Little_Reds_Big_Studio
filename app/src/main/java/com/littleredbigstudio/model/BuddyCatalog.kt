package com.littleredbigstudio.model

data class BuddyVoicePreset(
    val id: String,
    val label: String,
    val note: String,
    val nativeLanguage: String,
    val character: String,
)

data class BuddyStyleOption(
    val id: String,
    val label: String,
    val note: String,
)

/** Ported from src/lib/buddy-voice.ts and src/lib/buddy-personality.ts */
object BuddyCatalog {
    const val CLONE_REFERENCE_SENTENCE =
        "Hello. This is your cloned voice sample. Would you like to use this voice for Buddy now, or would you like to record again?"

    val VOICE_PRESETS: List<BuddyVoicePreset> = listOf(
        BuddyVoicePreset("Red", "Red", "Official preset voice for Buddy", "English", "Little Red's own voice — the flagship Buddy voice."),
        BuddyVoicePreset("Ryan", "Rook", "Low-mid, rhythmic, effortlessly assured", "English", "Dry wit, street-smart warmth, never in a rush."),
        BuddyVoicePreset("Aiden", "Sunny Vale", "Clear, bright, open and naturally upbeat", "English", "Makes a complicated thing suddenly feel doable."),
        BuddyVoicePreset("Vivian", "Velvet Circuit", "Bright edge with a polished lift", "Chinese", "Quick-minded, expressive and slightly mischievous."),
        BuddyVoicePreset("Serena", "Honey Static", "Gentle warmth with a close presence", "Chinese", "Soft around the edges, observant, reassuring."),
        BuddyVoicePreset("Uncle_Fu", "Night Train", "Deep, mellow and grounded", "Chinese", "Steady storyteller energy with quiet authority."),
        BuddyVoicePreset("Dylan", "Sidewinder", "Youthful, clear and naturally punchy", "Chinese (Beijing)", "Fast on the comeback, playful."),
        BuddyVoicePreset("Eric", "Afterglow", "Husky brightness with lively motion", "Chinese (Sichuan)", "Big personality, cinematic when the moment earns it."),
        BuddyVoicePreset("Ono_Anna", "Moonwire", "Light, nimble and playful", "Japanese", "Curious, clever and quietly sparkling."),
        BuddyVoicePreset("Sohee", "Emberline", "Warm emotional colour, rich centre", "Korean", "Tender when needed, grounded when it matters."),
    )

    val LANGUAGES: List<String> = listOf(
        "English", "Spanish", "French", "German", "Italian", "Portuguese",
        "Chinese", "Japanese", "Korean", "Russian",
    )

    val MOODS: List<BuddyStyleOption> = listOf(
        BuddyStyleOption("natural", "Natural", "Human, relaxed, unforced"),
        BuddyStyleOption("warm", "Warm", "Closer, softer, more personable"),
        BuddyStyleOption("calm", "Calm", "Steady, slow, soothing"),
        BuddyStyleOption("playful", "Playful", "Bouncy, cheeky, mischievous"),
        BuddyStyleOption("energetic", "Energetic", "Brighter pace and punch"),
        BuddyStyleOption("reassuring", "Reassuring", "Patient, gentle, grounded"),
        BuddyStyleOption("excited", "Excited", "Big energy without shouting"),
        BuddyStyleOption("cinematic", "Cinematic", "Expressive, dramatic, vivid"),
        BuddyStyleOption("serious", "Serious", "Focused, restrained, deliberate"),
    )

    val TONES: List<BuddyStyleOption> = listOf(
        BuddyStyleOption("conversational", "Conversational", "Natural back-and-forth"),
        BuddyStyleOption("friendly", "Friendly", "Open and approachable"),
        BuddyStyleOption("confident", "Confident", "Clear and assured"),
        BuddyStyleOption("empathetic", "Empathetic", "Attentive and understanding"),
        BuddyStyleOption("witty", "Witty", "Dry humour when it fits"),
        BuddyStyleOption("direct", "Direct", "Straight to the useful bit"),
        BuddyStyleOption("gentle", "Gentle", "Soft and considerate"),
        BuddyStyleOption("professional", "Professional", "Polished and precise"),
    )

    private val STATUS_LINES: Map<BuddyStatus, List<String>> = mapOf(
        BuddyStatus.IDLE to listOf(
            "I'm ready whenever you are. I've got nowhere else to be.",
            "All systems standing by. Looking unnecessarily competent.",
            "Take your time. Brilliant ideas rarely arrive wearing a timetable.",
        ),
        BuddyStatus.LISTENING to listOf(
            "I'm listening. Properly listening. Go on.",
            "Got you. Keep talking; I'll keep the machinery backstage.",
        ),
        BuddyStatus.THINKING to listOf(
            "Thinking. This is the bit where I look intelligent.",
            "Hang on. My imaginary brain has opened a spreadsheet.",
            "I've got a plan. Slightly concerning news: I made it myself.",
        ),
        BuddyStatus.WORKING to listOf(
            "Right. I'm on it. Nobody touch anything.",
            "Working now. You may admire my completely unnecessary confidence.",
            "Backstage machinery engaged. Glamorous stuff, obviously.",
        ),
        BuddyStatus.SUCCESS to listOf(
            "Done. And I would like the record to show that I absolutely meant to do that.",
            "Sorted. Look at us, pretending that was difficult.",
            "There we are. One less thing trying to ruin our afternoon.",
        ),
        BuddyStatus.ERROR to listOf(
            "Well. That was spectacularly unhelpful. Let's have another go.",
            "That went sideways. No drama. We know where the door is.",
            "Something's being difficult. Naturally, it has chosen today.",
        ),
    )

    fun lineFor(status: BuddyStatus, index: Int = 0): String {
        val options = STATUS_LINES[status].orEmpty()
        if (options.isEmpty()) return "Ready."
        return options[index.mod(options.size)]
    }

    /** Parses phrases like "2 minutes" or "90 seconds" just like FreeCreatePanel.tsx. */
    fun parseExplicitDurationSeconds(brief: String): Int? {
        val regex = Regex(
            """(?:about|around|roughly|exactly|for|of)?\s*(\d+(?:\.\d+)?)\s*(seconds?|secs?|minutes?|mins?)""",
            RegexOption.IGNORE_CASE,
        )
        val match = regex.find(brief) ?: return null
        val amount = match.groupValues[1].toDoubleOrNull() ?: return null
        if (!amount.isFinite() || amount <= 0.0) return null
        val unit = match.groupValues[2].lowercase()
        return if (unit.startsWith("min")) (amount * 60.0).toInt() else amount.toInt()
    }

    /** Builds a structured local storyboard matching sections-create.tsx. */
    fun buildLocalStoryboard(direction: String, scenes: Int, trackTitle: String): String {
        val base = direction.trim().ifBlank { "cinematic performance with evolving visual motifs" }
        val heading = trackTitle.trim().takeIf { it.isNotBlank() }?.let { "Track: $it\n\n" } ?: ""
        val body = (0 until scenes).joinToString("\n\n") { i ->
            val shot = if (i % 2 == 1) "moving medium shot" else "wide establishing shot"
            buildString {
                append("### Scene ${i + 1}\n")
                append("Time: ${i * 10}s\n")
                append("Shot: $shot\n")
                append("Action: $base\n")
                append("Lighting: cinematic crimson highlights\n")
                append("Video prompt: $base; coherent continuity; polished music-video cinematography.")
            }
        }
        return heading + body
    }

    /** Generates a concise, honest Buddy companion response grounded in Studio state and free routes. */
    fun composeLocalReply(
        prompt: String,
        attachmentCount: Int,
        state: StudioPersistedState,
    ): String {
        val lower = prompt.lowercase()
        val attachmentNote = if (attachmentCount > 0) {
            "I see $attachmentCount attachment${if (attachmentCount == 1) "" else "s"} ready with your message. "
        } else {
            ""
        }
        return when {
            lower.contains("lyric") || lower.contains("verse") || lower.contains("chorus") || lower.contains("write") -> {
                val seed = state.brief.ifBlank { prompt }.trim()
                "${attachmentNote}Here's a structured draft to start from based on \"$seed\":\n\n" +
                    buildLyricsTemplate(seed) +
                    "\n\nOpen the Create tab to tweak it or launch Qwen3 Free Chat for extended iterations."
            }
            lower.contains("stem") || lower.contains("vocal") || lower.contains("separate") || lower.contains("demucs") -> {
                "${attachmentNote}For clean vocal and instrumental separation, head to the Mix tab and open Red'sLab Stem Studio. You can balance Vocals, Drums, Bass, and Other locally, or launch Demucs Stem Separation directly."
            }
            lower.contains("cover") || lower.contains("rvc") || lower.contains("voice swap") -> {
                "${attachmentNote}Red Cover runs in two clean stages: isolate vocals with Demucs, then convert them with Applio RVC/SVC or Seed-VC. Head to Create to load your source song and launch the free pipeline."
            }
            lower.contains("video") || lower.contains("storyboard") || lower.contains("scene") -> {
                "${attachmentNote}Jump into the Video tab and run Automated Storyboarding to lock your shot list (${state.sceneCount} scenes ready to generate), then open Wan 2.2 Fast Preview to animate key scenes."
            }
            lower.contains("mix") || lower.contains("master") || lower.contains("qrange") -> {
                "${attachmentNote}Current Red's QRange settings: Q range ${state.qRange.range.toInt()}, Warmth ${state.qRange.warmth.toInt()}, Bus glue ${state.qRange.glue.toInt()}, Ceiling ${"%.1f".format(state.qRange.ceilingDb)} dB. Adjust them live in the Mix tab."
            }
            lower.contains("critique") || lower.contains("feedback") || lower.contains("upgrade") -> {
                "${attachmentNote}Quick studio checklist:\n" +
                    "• Track loaded: ${state.audioName ?: "Not yet — upload in Mix"}\n" +
                    "• Lyrics drafted: ${if (state.lyrics.isNotBlank()) "Yes (${state.lyrics.lines().size} lines)" else "Not yet — draft in Create"}\n" +
                    "• Storyboard mapped: ${if (state.storyboard.isNotBlank()) "Yes" else "Not yet — build in Video"}\n" +
                    "Lock your vocal pocket around -1 dB peak with ceiling at ${"%.1f".format(state.qRange.ceilingDb)} dB before exporting."
            }
            lower.contains("station") || lower.contains("publish") || lower.contains("profile") -> {
                "${attachmentNote}Your Official Station is \"${state.profile.stationName}\" (@${state.profile.handle}) with ${state.stationItems.size} release(s). Open the Artists tab to edit your bio, publish verified artifact URLs, or preview your public station page."
            }
            else -> {
                val activeVoice = VOICE_PRESETS.find { it.id == state.voiceProfile.speakerId }?.label ?: "Red"
                "${attachmentNote}Got you. I'm tuned to $activeVoice (${state.voiceProfile.mood}, ${state.voiceProfile.tone}). " +
                    "Here are your fastest next moves in Little Red's Big Studio:\n" +
                    "• Create: draft lyrics, pick audio, launch MiniMax Music 3 or Z-Image Turbo.\n" +
                    "• Mix: load tracks, tune Red's QRange, balance stems, open Demucs.\n" +
                    "• Video: build a shot-by-shot storyboard locally and launch Wan 2.2.\n" +
                    "Tell me what you're building next and I'll point you right to it."
            }
        }
    }

    fun buildLyricsTemplate(brief: String): String {
        val theme = brief.trim().ifBlank { "crimson midnight skies" }.take(60)
        return """
            [Verse 1]
            Shadows humming softly in the velvet glow
            Chasing echoes through the static down below
            Every spark we carried through the quiet night
            Turns the story golden in the crimson light

            [Chorus]
            This is $theme, louder than the rain
            Hold the rhythm steady, call it by its name
            Heartbeats in the speakers, rising through the haze
            Nothing ever fades when we set the dark ablaze

            [Verse 2]
            Dial back the silence, let the bassline breathe
            Every melody a promise we refuse to leave
            Through the turning skyline and the ember tide
            Everything we dreamed is burning bright inside

            [Bridge]
            Pause for a second — hear the room unwind
            Every note a doorway we can leave behind

            [Chorus]
            This is $theme, louder than the rain
            Hold the rhythm steady, call it by its name
            Heartbeats in the speakers, rising through the haze
            Nothing ever fades when we set the dark ablaze
        """.trimIndent()
    }
}
