package ru.kelcu.clovrer.server.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.network.chat.Component;
import ru.kelcu.clovrer.common.components.UserWaypoint;
import ru.kelcu.clovrer.server.ClovrerBuild;

import java.util.concurrent.CompletableFuture;


public class WaypointsArgumentType implements ArgumentType<String> {
//    public final String nameArgument;
    private final StringArgumentType.StringType type;
    public WaypointsArgumentType() {
        this.type = StringArgumentType.StringType.QUOTABLE_PHRASE;
    }

    public StringArgumentType.StringType getType() {
        return type;
    }

    public static UserWaypoint getUserWaypoint(final CommandContext<?> context, final String name) {
        String wname = context.getArgument(name, String.class);
        JsonArray jsonArray = ClovrerBuild.config.getJsonArray("waypoints", new JsonArray());
        for(JsonElement je : jsonArray){
            JsonObject j = (JsonObject) je;
            if(j.get("name").getAsString().equals(wname)) return UserWaypoint.of(j.toString());
        }
        return null;
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        return reader.readString();
    }

    @Override
    public String toString() {
        return "string()";
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        for(String world : ClovrerBuild.getWaypointsName()) builder.suggest(world);
        return builder.buildFuture();
    }
}
