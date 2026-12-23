package local.hidegifs;

import com.discord.models.message.Message;
import com.google.gson.Gson;
import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import java.util.List;
import java.util.Map;

public class HideGifsTest {
    private static final Gson gson = new Gson();
    private static int checks;

    static void check(boolean hide, String json) {
        MethodHookParam call = new MethodHookParam();
        call.args = new Object[21];
        call.args[6] = gson.fromJson(json, Message.class);
        List<String> rows = List.of("caption", "media", "reactions");
        call.setResult(rows);
        HideGifs.filter(call);
        if (!(hide ? List.of() : rows).equals(call.getResult())) throw new AssertionError(json);
        checks++;
    }

    public static void main(String[] args) {
        for (String text : List.of(
                "caption https://example.org/cat.GIF?width=123", "||https://example.org/cat.gif||",
                "**https://example.org/cat.gif**", "https://example.org/cat.gif\nmore text",
                "https://i.imgur.com/cat.gifv#start", "<https://cat.test/a.gif>",
                "[cat](https://cat.test/a.gif)", "https://example.org/photo.png https://example.org/a.gif.",
                "https://klipy.com/gifs/cat-123", "https://www.tenor.com/ru/view/cat-gif-123?ref=share",
                "https://tenor.com/view/cat", "https://giphy.com/gifs/cat-123", "https://giphy.com/embed/abc",
                "https://media.tenor.com/abc/cat.mp4", "https://media2.giphy.com/media/abc/giphy.mp4")) {
            check(true, gson.toJson(Map.of("content", text)));
        }
        for (String text : List.of(
                "hello", "cat.gif", "https://example.org/cat.gif.png", "https://example.org/cat.mp4",
                "https://example.org/search?q=cat.gif", "https://example.org/?ref=https://klipy.com/gifs/cat",
                "https://tenor.com/search/cats?next=/view/foo", "https://notgiphy.com/gifs/cat",
                "https://klipy.com/stickers/cat", "https://giphy.com/clips/cat", "<a:wave:123456>",
                "`https://example.org/cat.gif`", "```txt\nhttps://example.org/cat.gif\n```")) {
            check(false, gson.toJson(Map.of("content", text)));
        }
        check(true, """
            {"content":"hi","attachments":[{"filename":"cat.png"},{"filename":"SPOILER_dog.GIF"}]}
            """);
        check(true, """
            {"localAttachments":[{"displayName":"pending.gif"}]}
            """);
        check(false, """
            {"localAttachments":[{"displayName":"pending.png"}]}
            """);
        check(true, """
            {"attachments":[{"filename":"file","url":"https://cdn.discordapp.com/attachments/1/2/cat.gif?ex=3"}]}
            """);
        check(true, """
            {"embeds":[{"type":"GIFV","url":"https://example.org/cat.mp4"}]}
            """);
        check(true, """
            {"embeds":[{"type":"RICH","image":{"url":"https://example.org/cat.gif"}}]}
            """);
        check(true, """
            {"embeds":[{"type":"IMAGE","url":"https://example.org/cat.gif"}]}
            """);
        check(false, """
            {"attachments":[{"filename":"cat.mp4"}],"embeds":[{"type":"VIDEO","url":"https://example.org/cat.mp4"}]}
            """);
        check(false, """
            {"content":"reply","referencedMessage":{"content":"https://example.org/cat.gif"}}
            """);
        check(false, """
            {"content":"hello","stickerItems":[{"name":"cat.gif"}],"reactions":[{"emoji":{"animated":true}}]}
            """);
        check(false, "{}");
        System.out.println(checks + " checks passed");
    }
}
