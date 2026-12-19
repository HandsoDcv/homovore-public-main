package dev.leonetic.features.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.leonetic.event.impl.input.KeyInputEvent;
import dev.leonetic.event.impl.input.MouseInputEvent;
import dev.leonetic.event.system.Subscribe;
import dev.leonetic.features.commands.Command;
import dev.leonetic.features.modules.Module;
import dev.leonetic.features.settings.Bind;
import dev.leonetic.manager.CommandManager;
import dev.leonetic.util.KeyboardUtil;

import java.util.Locale;

import static dev.leonetic.features.commands.argument.ModuleArgumentType.getModule;
import static dev.leonetic.features.commands.argument.ModuleArgumentType.module;

public class BindCommand extends Command {
    private Module module;

    public BindCommand() {
        super("bind", "setbind");
        setDescription("Sets a key bind for a module");
        EVENT_BUS.register(this);
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.then(argument("module", module(true))
                .executes((ctx) -> {
                    module = getModule(ctx, "module");
                    return success("Press any key...");
                })
                .then(argument("key", StringArgumentType.greedyString())
                        .executes(ctx -> setBind(
                                getModule(ctx, "module"),
                                StringArgumentType.getString(ctx, "key")))));
    }

    private int setBind(Module target, String keyName) {
        Bind bind = parseBind(keyName);
        if (bind == null) {
            return fail("Unknown key: %s", keyName);
        }

        module = null;
        target.bind.setValue(bind);
        return success("Bind for {green} %s {} set to {green} %s",
                target.getName(), bind.toString());
    }

    private Bind parseBind(String keyName) {
        String normalized = keyName.trim().toLowerCase(Locale.ROOT)
                .replace(" ", "")
                .replace("_", "")
                .replace("-", "");

        if (normalized.equals("none")) {
            return Bind.none();
        }

        if (normalized.matches("m[1-8]")) {
            return Bind.fromMouseButton(normalized.charAt(1) - '1');
        }

        if (normalized.startsWith("mouse") && normalized.substring(5).matches("[1-8]")) {
            return Bind.fromMouseButton(normalized.charAt(5) - '1');
        }

        String keyPath = switch (normalized) {
            case "rshift", "rightshift" -> "key.keyboard.right.shift";
            case "lshift", "leftshift" -> "key.keyboard.left.shift";
            case "rctrl", "rightctrl", "rightcontrol" -> "key.keyboard.right.control";
            case "lctrl", "leftctrl", "leftcontrol" -> "key.keyboard.left.control";
            case "ralt", "rightalt" -> "key.keyboard.right.alt";
            case "lalt", "leftalt" -> "key.keyboard.left.alt";
            case "esc" -> "key.keyboard.escape";
            case "return" -> "key.keyboard.enter";
            default -> "key.keyboard." + normalized;
        };

        int key = InputConstants.getKey(keyPath).getValue();
        return key == 0 ? null : new Bind(key);
    }

    @Subscribe
    public void onKey(final KeyInputEvent event) {
        if (nullCheck() || module == null || event.getKey() == -1 || event.getAction() != 1) {
            return;
        }

        if (event.getKey() == InputConstants.KEY_ESCAPE) {
            module = null;
            sendMessage("Operation canceled.");
            return;
        }

        sendMessage("Bind for {green} %s {} set to {green} %s",
                module.getName(),
                KeyboardUtil.getKeyName(event.getKey()));
        module.bind.setValue(new Bind(event.getKey()));
        module = null;
    }

    @Subscribe
    public void onMouse(final MouseInputEvent event) {
        if (nullCheck() || module == null || event.getAction() != 1) {
            return;
        }

        Bind bind = Bind.fromMouseButton(event.getButton());
        sendMessage("Bind for {green} %s {} set to {green} %s",
                module.getName(),
                bind.toString());
        module.bind.setValue(bind);
        module = null;
    }
}
