# Hide GIF messages in Vencord

Remove GIF clutter locally from server chats and DMs. Hide the whole message row, including any caption, without leaving a placeholder. Leave Discord notifications, unread badges and other people's views unchanged.

## Approaches

- **QuickCSS** is the user's choice. It is already enabled, works with the installed Vencord build and is easy to undo. It can only use information Discord renders on screen or puts in the page markup.
- **A custom plugin** could inspect attachment types and embed data directly. It requires building and maintaining a separate copy of Vencord.

## Behavior

Match uploaded GIFs, GIF picker posts, direct `.gif` links and GIF post links, including links without previews. Cover Klipy, Tenor and GIPHY. Keep ordinary videos, images, stickers and animated emoji. Ignore avatars, reactions and quoted reply previews when deciding whether to hide a row.

## Implementation and checks

Use one stylesheet scoped to chat rows and their own content and media. Prefer stable identifiers and URL patterns. Keep existing QuickCSS intact and make the filter removable. Check positive and negative examples in a browser and verify the installed file. A GIF rendered as generic video with no identifying markup, or a URL displayed only as raw text, may slip through.
