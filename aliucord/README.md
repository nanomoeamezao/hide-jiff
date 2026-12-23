# HideGifs

Astra created this plugin and the entire [hide-jiff repository](../README.md).

Copy `HideGifs.zip` intact to `Internal storage/Aliucord/plugins/` on Android. Restart Aliucord. Disable HideGifs in the plugin list to undo the filter.

The plugin hides entire chat messages containing GIF uploads, GIFV embeds, GIF images or direct GIF links. It recognizes Klipy, Tenor and GIPHY post links without a preview. It leaves notification and unread state alone.

## Rebuild

Copy the `HideGifs` directory into `plugins/` in the [Aliucord plugin template](https://github.com/Aliucord/plugins-template). From the template root, run `.\gradlew.bat :plugins:HideGifs:make`. The plugin targets Discord build 126021.

## Check behavior

Run `local.hidegifs.HideGifsTest` from [the standalone Java test](../tests/HideGifsTest.java) with the compiled plugin, Gson 2.13.2, Aliucord, Aliuhook, Kotlin stdlib, Android and the template's converted Discord JAR on the classpath. Put Gson before Discord's bundled copy. The test checks which rows survive filtering. Android still needs a device test.
