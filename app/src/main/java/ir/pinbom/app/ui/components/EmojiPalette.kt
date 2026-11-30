package ir.pinbom.app.ui.components

/* ────────────────────────────────────────────────────────────────────────────
 *  PinBom · emoji palette
 *
 *  The emoji pickup in the composer. Pure data and one pure rule, so the panel
 *  can be tested without a device: no resources, no composables. The grid the
 *  panel draws is built from [ChatEmojiPalette.categories] by
 *  [ChatEmojiGrid]; the reaction strip names its favourites
 *  ([ChatEmojiPalette.quick]) instead of repeating literals in the screen.
 *
 *  Only the emoji set lives here — GIFs and stickers are out of scope.
 * ──────────────────────────────────────────────────────────────────────────── */

/** One tab of the emoji panel. [id] is stable and is what the tab row holds. */
internal data class EmojiCategory(
    val id: String,
    val emojis: List<String>,
)

/** How many characters a message may carry. The composer clips to this. */
internal const val CHAT_BODY_LIMIT = 4_000

/**
 * What Enter does in the composer.
 *
 * The composer has no free standing Enter action on phones (the keyboard's
 * Enter inserts a newline, the round button sends); this only decides what a
 * hardware/desktop keyboard's Enter key does while the field is focused — the
 * same rule Telegram applies. It is a pure function so the rule is testable.
 */
internal enum class ChatEnterAction { Send, NewLine }

internal fun chatEnterAction(shiftPressed: Boolean, hasText: Boolean): ChatEnterAction =
    if (!shiftPressed && hasText) ChatEnterAction.Send else ChatEnterAction.NewLine

internal object ChatEmojiPalette {
    /** The short strip the message options show for quick reactions. */
    val quick: List<String> = listOf("❤️", "😂", "🔥", "😍", "👏", "👍", "🎉", "🙏")

    /**
     * The panel, most-used first. The faces come first because that is where
     * nine out of ten picks are; gestures, hearts and the small set of hand
     * objects follow. Every entry is a single grapheme cluster.
     */
    val categories: List<EmojiCategory> = listOf(
        EmojiCategory(
            id = "smileys",
            emojis = listOf(
                "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣",
                "😊", "😇", "🙂", "🙃", "😉", "😌", "😍", "🥰",
                "😘", "😗", "😙", "😚", "😋", "😛", "😝", "😜",
                "🤪", "🤨", "🧐", "🤓", "😎", "🥳", "🤩", "😏",
                "😒", "😞", "😔", "😟", "😕", "🙁", "😣", "😖",
                "😫", "😩", "🥺", "😢", "😭", "😤", "😠", "😡",
                "🤬", "🤯", "😳", "🥵", "🥶", "😱", "😨", "😰",
                "😥", "😓", "🤗", "🤔", "🤭", "🤫", "🤥", "😶",
                "😐", "😑", "😬", "🙄", "😯", "😦", "😧", "😮",
                "😲", "🥱", "😴", "🤤", "😪", "😵", "🤐", "🥴",
                "🤢", "🤮", "🤧", "😷", "🤒", "🤕", "🤑", "🤠",
                "😈", "👿", "👹", "👺", "🤡", "💩", "👻", "💀",
            ),
        ),
        EmojiCategory(
            id = "gestures",
            emojis = listOf(
                "👍", "👎", "👌", "🤌", "🤏", "✌️", "🤞", "🫰",
                "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "☝️",
                "👋", "🤚", "🖐️", "✋", "🖖", "👏", "🙌", "🫶",
                "🤝", "🙏", "✍️", "💅", "🤳", "💪", "🦾", "🫵",
            ),
        ),
        EmojiCategory(
            id = "hearts",
            emojis = listOf(
                "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
                "🤎", "💔", "❣️", "💕", "💞", "💓", "💗", "💖",
                "💘", "💝", "💟", "♥️", "💯", "💢", "💥", "💫",
                "⭐", "🌟", "✨", "⚡", "🔥", "💧", "🎉", "🎊",
            ),
        ),
        EmojiCategory(
            id = "objects",
            emojis = listOf(
                "🌹", "🌸", "🌺", "🌻", "🌼", "🌷", "🍀", "🌿",
                "🍕", "🍔", "🍟", "🍿", "☕", "🍵", "🎂", "🍩",
                "⚽", "🏀", "🎯", "🎮", "🎧", "🎵", "🎬", "📌",
                "📷", "📱", "💻", "⌚", "🎁", "🏆", "🥇", "💡",
            ),
        ),
    )

    /** Capped append used by the panel and the field so both stop at the limit. */
    fun append(body: String, emoji: String, limit: Int = CHAT_BODY_LIMIT): String =
        (body + emoji).take(limit)
}
