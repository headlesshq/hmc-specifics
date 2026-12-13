package me.earth.headlessmc.mc;

import com.mojang.blaze3d.platform.InputConstants;
import me.earth.headlessmc.mc.keyboard.AbstractKeyboard;
import me.earth.headlessmc.mc.keyboard.Key;
import me.earth.headlessmc.mc.keyboard.Keyboard;
import me.earth.headlessmc.mc.mixins.IInputConstantsKey;
import me.earth.headlessmc.mc.mixins.IKeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

public class KeyboardImpl extends AbstractKeyboard implements Keyboard {
    private final Minecraft mc;

    public KeyboardImpl(Minecraft mc) {
        this.mc = mc;
    }

    @Override
    public void performKeyPress(Key key) {
        ((IKeyboardHandler) mc.keyboardHandler).invokeKeyPress(
                mc.getWindow().handle(),
                InputConstants.PRESS,
                new KeyEvent(key.getId(), key.getScanCode(), 0, false)
        );
    }

    @Override
    public void performKeyRelease(Key key) {
        ((IKeyboardHandler) mc.keyboardHandler).invokeKeyPress(
                mc.getWindow().handle(),
                InputConstants.RELEASE,
                new KeyEvent(key.getId(), key.getScanCode(), 0, false)
        );
    }

    @Override
    public @NotNull Iterator<Key> iterator() {
        return IInputConstantsKey
                .getNAME_MAP()
                .values()
                .stream()
                .map(k -> Key.createFromMinecraftName(k.getName(), k.getValue(), -1))
                .sorted()
                .toList()
                .iterator();
    }

}
