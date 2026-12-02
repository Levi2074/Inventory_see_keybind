package de.invseekey;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class InvseeConfigScreen extends Screen {

    private final Screen parent;
    private ButtonWidget keyButton;
    private boolean waitingForKey = false;

    public InvseeConfigScreen(Screen parent) {
        super(Text.translatable("config.invseekey.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        waitingForKey = false;

        int w = 220;
        int x = this.width / 2 - w / 2;
        int y = this.height / 4;

        // 1) Block-Distanz
        this.addDrawableChild(new DistanceSlider(x, y, w, 20));

        // 2) Toggle: nur beim Anschauen
        this.addDrawableChild(ButtonWidget.builder(lookText(), button -> {
            InvseeConfig cfg = InvseeConfig.get();
            cfg.requireLookAt = !cfg.requireLookAt;
            button.setMessage(lookText());
        }).dimensions(x, y + 24, w, 20).build());

        // 3) Keybind direkt hier ändern: klicken, dann Taste drücken (ESC = Taste entfernen)
        keyButton = this.addDrawableChild(ButtonWidget.builder(keyText(), button -> {
            waitingForKey = true;
            button.setMessage(keyText());
        }).dimensions(x, y + 48, w, 20).build());

        // 4) Fertig
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> this.close())
                .dimensions(x, y + 84, w, 20).build());
    }

    private Text keyText() {
        if (waitingForKey) {
            return Text.translatable("config.invseekey.keybind_wait");
        }
        KeyBinding kb = InvseeKeyClient.getKeyBinding();
        return Text.translatable("config.invseekey.keybind", kb.getBoundKeyLocalizedText());
    }

    private static Text lookText() {
        boolean on = InvseeConfig.get().requireLookAt;
        return Text.translatable("config.invseekey.look",
                Text.translatable(on ? "options.on" : "options.off"));
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (waitingForKey) {
            KeyBinding kb = InvseeKeyClient.getKeyBinding();
            InputUtil.Key key = input.key() == GLFW.GLFW_KEY_ESCAPE
                    ? InputUtil.UNKNOWN_KEY
                    : InputUtil.Type.KEYSYM.createFromCode(input.key());
            kb.setBoundKey(key);
            KeyBinding.updateKeysByCode();
            this.client.options.write();
            waitingForKey = false;
            keyButton.setMessage(keyText());
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        InvseeConfig.save();
        this.client.setScreen(parent);
    }

    private static class DistanceSlider extends SliderWidget {
        DistanceSlider(int x, int y, int width, int height) {
            super(x, y, width, height, Text.empty(),
                    (InvseeConfig.get().maxDistance - InvseeConfig.MIN_DISTANCE)
                            / (InvseeConfig.MAX_DISTANCE_LIMIT - InvseeConfig.MIN_DISTANCE));
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Text.translatable("config.invseekey.distance",
                    String.format("%.0f", InvseeConfig.get().maxDistance)));
        }

        @Override
        protected void applyValue() {
            double raw = InvseeConfig.MIN_DISTANCE
                    + this.value * (InvseeConfig.MAX_DISTANCE_LIMIT - InvseeConfig.MIN_DISTANCE);
            InvseeConfig.get().maxDistance = Math.round(raw); // ganze Blöcke
        }
    }
}
