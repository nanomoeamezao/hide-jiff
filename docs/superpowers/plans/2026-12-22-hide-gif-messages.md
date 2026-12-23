# Hide GIF messages implementation plan

> **For agentic workers:** Use superpowers:executing-plans or superpowers:subagent-driven-development. Track each step below.

**Goal** Hide complete GIF messages from desktop Discord chats in the current Vencord install.

**Architecture** Load one local stylesheet through QuickCSS. Match a chat row with `:has()` when its own message content or media supplies evidence of a GIF.

**Tech stack** Vencord QuickCSS, Chromium, PowerShell.

**Spec** [Approved design](../specs/2026-12-22-hide-gif-messages-design.md)

## Global constraints

Only change chat visibility. Keep notifications, unread badges and existing styles intact. No client rebuild or Git operations.

## Review focus

- Uppercase extensions with query strings still match.
- A GIF picker post rendered as a video still matches.
- An animated avatar, emoji, sticker or reaction does not hide a message.
- A reply quoting a GIF stays visible.
- An ordinary video or an unrelated link on a provider site stays visible.

---

### Task 1. Test, style and apply

Create `tests/filter.html` and `hide-gifs.css`. The test loads the stylesheet, renders synthetic Discord rows and checks computed display. Install the tested CSS in `%APPDATA%\Vencord\settings\quickCss.css`.

- [x] Check the review cases, captioned uploads, direct links, Klipy, Tenor, GIPHY and a row updated after initial render. Assert `getComputedStyle(row).display === "none"` for matches and the inverse for controls.
- [x] Run Chrome with `--headless --dump-dom` on the test file. Expect failures for GIF rows before adding CSS.
- [x] Implement scoped CSS using link targets, media URLs and GIF player markup in `hide-gifs.css`.
- [x] Repeat the browser run. Require zero failures.
- [x] Recheck existing QuickCSS, append the tested rules only once, then verify the saved content and QuickCSS setting.
