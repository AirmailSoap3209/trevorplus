package com.trevorplus.client;

import org.lwjgl.sdl.SDLMouse;

/** The physical mouse buttons, read straight from SDL3 (which replaced GLFW in 26.3). */
final class MouseState {
    private MouseState() {}

    /** Whether the left button is held. Lets a drag end even when another mod swallows the release event. */
    static boolean leftHeld() {
        try {
            return (SDLMouse.SDL_GetMouseState(null, null) & SDLMouse.SDL_BUTTON_LMASK) != 0;
        } catch (RuntimeException | LinkageError e) {
            return true;          // cannot tell: let the release event end the drag
        }
    }
}
