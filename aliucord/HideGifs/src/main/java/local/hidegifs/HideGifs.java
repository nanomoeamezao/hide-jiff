package local.hidegifs;

import android.content.Context;
import com.aliucord.annotations.AliucordPlugin;
import com.aliucord.entities.Plugin;
import com.aliucord.patcher.Hook;
import com.aliucord.wrappers.embeds.MessageEmbedWrapper;
import com.aliucord.wrappers.messages.AttachmentWrapper;
import com.discord.api.message.embed.EmbedType;
import com.discord.models.message.Message;
import com.discord.widgets.chat.list.model.WidgetChatListModelMessages;
import de.robv.android.xposed.XC_MethodHook.MethodHookParam;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@AliucordPlugin
public final class HideGifs extends Plugin {
    private static final Pattern LINKS = Pattern.compile(
        "```[\\s\\S]*?```|`[^`\\n]*`|(https?://[^\\s<>`]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern GIF_FILE = Pattern.compile("\\.gifv?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern GIF_URL = Pattern.compile(
        "https?://(?:[^/?#]+/[^?#]*\\.gifv?"
        + "|(?:www\\.)?tenor\\.com/(?:[a-z]{2}(?:-[a-z]{2})?/)?view/[^/?#]+"
        + "|(?:www\\.)?klipy\\.com/gifs/[^/?#]+"
        + "|(?:www\\.)?giphy\\.com/(?:gifs|embed)/[^/?#]+"
        + "|(?:media\\.tenor\\.com/|media\\d*\\.giphy\\.com/media/)[^?#]+\\.mp4)"
        + "/?[.,!;:)}\\]|*_~]*(?:[?#].*)?", Pattern.CASE_INSENSITIVE);

    @Override
    public void start(Context context) throws NoSuchMethodException {
        for (Method method : WidgetChatListModelMessages.Companion.class.getDeclaredMethods()) {
            if (!method.getName().equals("getMessageItems")) continue;
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 21 && params[6] == Message.class) {
                patcher.patch(method, new Hook(HideGifs::filter));
                return;
            }
        }
        throw new NoSuchMethodException("Unsupported Discord version: getMessageItems");
    }

    static void filter(MethodHookParam call) {
        if (call.getResult() instanceof List && containsGif((Message) call.args[6])) {
            call.setResult(new ArrayList<>());
        }
    }

    private static boolean containsGif(Message message) {
        if (message.getAttachments() != null) {
            for (var file : message.getAttachments()) {
                if (isGifFile(AttachmentWrapper.getFilename(file))) return true;
                if (isGifUrl(AttachmentWrapper.getUrl(file))) return true;
            }
        }
        if (message.getLocalAttachments() != null) {
            for (var pending : message.getLocalAttachments()) {
                if (isGifFile(pending.a())) return true;
            }
        }
        if (message.getEmbeds() != null) {
            for (var embed : message.getEmbeds()) {
                if (MessageEmbedWrapper.getType(embed) == EmbedType.GIFV) return true;
                if (isGifUrl(MessageEmbedWrapper.getUrl(embed))) return true;
                var image = MessageEmbedWrapper.getImage(embed);
                if (image != null && isGifUrl(image.getUrl())) return true;
            }
        }
        String text = message.getContent();
        if (text == null || !text.contains("://")) return false;
        var links = LINKS.matcher(text);
        while (links.find()) {
            if (isGifUrl(links.group(1))) return true;
        }
        return false;
    }

    private static boolean isGifFile(String name) {
        return name != null && GIF_FILE.matcher(name).find();
    }

    private static boolean isGifUrl(String url) {
        return url != null && GIF_URL.matcher(url).matches();
    }

    @Override
    public void stop(Context context) {
        patcher.unpatchAll();
    }
}
