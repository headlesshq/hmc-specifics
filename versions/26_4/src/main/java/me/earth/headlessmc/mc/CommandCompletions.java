package me.earth.headlessmc.mc;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Computes chat and command completions for a line, like {@code net.minecraft.client.gui.components.CommandSuggestions}.
 * Since 26.4 the client parses commands through a {@link SuggestionBox} instead of a {@code CommandDispatcher},
 * so the version independent {@code BrigadierWrapper} cannot be used anymore.
 */
public final class CommandCompletions {
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("(\\s+)");

    private CommandCompletions() {
        throw new AssertionError();
    }

    /**
     * Computes the completions for the given line.
     *
     * @param connection the connection of the player.
     * @param line the line to complete, commands start with a '/'.
     * @return a list of completions, the keys are the suggestions, the values are always {@code null}.
     */
    public static List<Map.Entry<String, String>> getCompletions(ClientPacketListener connection, String line) {
        List<Map.Entry<String, String>> result = new ArrayList<>();
        try {
            SuggestionContext context = connection.getSuggestionsProvider();
            StringReader reader = new StringReader(line);
            CompletableFuture<Suggestions> future;
            if (reader.canRead() && reader.peek() == '/') {
                reader.skip();
                SuggestionBox suggestionBox = connection.commandSuggestions();
                if (suggestionBox == null) {
                    return result;
                }

                future = suggestionBox.parse(reader, context).computeSuggestions(line.length());
            } else {
                future = SuggestionContext.suggest(context.customTabSuggestions(), new SuggestionsBuilder(line, getLastWordIndex(line)));
            }

            Suggestions suggestions = future.get(1, TimeUnit.SECONDS);
            for (Suggestion suggestion : sortSuggestions(line, suggestions)) {
                result.add(new AbstractMap.SimpleEntry<>(suggestion.getText(), null));
            }
        } catch (Throwable throwable) {
            throwable.printStackTrace(System.err);
        }

        return result;
    }

    private static List<Suggestion> sortSuggestions(String line, Suggestions suggestions) {
        String lastWord = line.substring(getLastWordIndex(line)).toLowerCase(Locale.ROOT);
        List<Suggestion> result = new ArrayList<>();
        List<Suggestion> mcSuggestions = new ArrayList<>();
        for (Suggestion suggestion : suggestions.getList()) {
            if (!suggestion.getText().startsWith(lastWord) && !suggestion.getText().startsWith("minecraft:" + lastWord)) {
                mcSuggestions.add(suggestion);
            } else {
                result.add(suggestion);
            }
        }

        result.addAll(mcSuggestions);
        return result;
    }

    private static int getLastWordIndex(String string) {
        int i = 0;
        Matcher matcher = WHITESPACE_PATTERN.matcher(string);
        while (matcher.find()) {
            i = matcher.end();
        }

        return i;
    }

}
