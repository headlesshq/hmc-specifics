package me.earth.headlessmc.mc.mixins;

import com.mojang.renderpearl.backend.opengl.GlBackend;
import me.earth.headlessmc.mc.screenshot.Screenshots;
import org.lwjgl.sdl.SDLVideo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.nio.ByteBuffer;

/**
 * Since 26.4 the OpenGL backend loads the library with {@code SDL_GL_LoadLibrary(ByteBuffer)}.
 * HeadlessMc 3.0.0-RC9 only redirects the {@code CharSequence} overload, the {@code ByteBuffer} overload returns
 * {@code false} in headless mode and the game fails with "No supported graphics backend was found".
 */
@Mixin(GlBackend.class)
public abstract class MixinGlBackend {
    @Redirect(
        method = "loadLibrary",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_GL_LoadLibrary(Ljava/nio/ByteBuffer;)Z", remap = false),
        remap = false)
    private boolean loadLibraryHook(ByteBuffer path) {
        return SDLVideo.SDL_GL_LoadLibrary(path) || Screenshots.isHeadless();
    }

}
