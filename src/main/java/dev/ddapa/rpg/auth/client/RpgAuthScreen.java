package dev.ddapa.rpg.auth.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Classic RPG account registration screen.
 *
 * The world is intentionally not dimmed: render() does not call
 * Screen.renderBackground(), so the player keeps seeing the game world.
 */
public final class RpgAuthScreen extends Screen {
    private static final int PANEL_WIDTH = 260;
    private static final int PANEL_HEIGHT = 190;

    private final String minecraftName;
    private EditBox loginField;
    private EditBox passwordField;
    private EditBox confirmPasswordField;
    private Component status = Component.empty();

    public RpgAuthScreen(String minecraftName) {
        super(Component.literal("Регистрация RPG"));
        this.minecraftName = minecraftName == null ? "" : minecraftName;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int fieldX = left + 18;
        int fieldWidth = PANEL_WIDTH - 36;

        this.loginField = new EditBox(this.font, fieldX, top + 55, fieldWidth, 18,
                Component.literal("Логин"));
        this.loginField.setMaxLength(24);
        this.loginField.setHint(Component.literal("Введите логин"));
        this.addRenderableWidget(this.loginField);

        this.passwordField = new EditBox(this.font, fieldX, top + 91, fieldWidth, 18,
                Component.literal("Пароль"));
        this.passwordField.setMaxLength(128);
        this.passwordField.setHint(Component.literal("Введите пароль"));
        this.passwordField.setPassword karakter();
        this.addRenderableWidget(this.passwordField);

        this.confirmPasswordField = new EditBox(this.font, fieldX, top + 127, fieldWidth, 18,
                Component.literal("Повторите пароль"));
        this.confirmPasswordField.setMaxLength(128);
        this.confirmPasswordField.setHint(Component.literal("Повторите пароль"));
        this.confirmPasswordField.setPassword karakter();
        this.addRenderableWidget(this.confirmPasswordField);

        this.addRenderableWidget(new Button(left + 18, top + 158, fieldWidth, 20,
                Component.literal("Зарегистрироваться"), button -> validateForm()));
        this.setInitialFocus(this.loginField);
    }

    private char karakter() {
        return '*';
    }

    private void validateForm() {
        String login = this.loginField.getValue().trim();
        String password = this.passwordField.getValue();
        String confirmation = this.confirmPasswordField.getValue();

        if (login.length() < 3) {
            this.status = Component.literal("Логин должен содержать минимум 3 символа.");
        } else if (password.length() < 8) {
            this.status = Component.literal("Пароль должен содержать минимум 8 символов.");
        } else if (!password.equals(confirmation)) {
            this.status = Component.literal("Пароли не совпадают.");
        } else {
            // Network registration is intentionally not faked here.
            this.status = Component.literal("Форма заполнена. Ожидается подключение серверной регистрации.");
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        // Only the panel is drawn; the game world behind it remains visible.
        fill(poseStack, left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xD91B1B1B);
        fill(poseStack, left, top, left + PANEL_WIDTH, top + 2, 0xFF6B8EAA);

        drawCenteredString(poseStack, this.font, this.title, this.width / 2, top + 12, 0xFFFFFF);
        drawCenteredString(poseStack, this.font,
                Component.literal("Minecraft: " + this.minecraftName),
                this.width / 2, top + 31, 0xBFCBD6);

        drawString(poseStack, this.font, "Логин", left + 18, top + 44, 0xD8D8D8);
        drawString(poseStack, this.font, "Пароль", left + 18, top + 80, 0xD8D8D8);
        drawString(poseStack, this.font, "Повтор пароля", left + 18, top + 116, 0xD8D8D8);

        super.render(poseStack, mouseX, mouseY, partialTick);

        if (!this.status.getString().isEmpty()) {
            int color = this.status.getString().startsWith("Форма") ? 0xFFB7E3B7 : 0xFFFF9999;
            drawCenteredString(poseStack, this.font, this.status, this.width / 2,
                    Mth.clamp(top + PANEL_HEIGHT + 8, 0, this.height - 10), color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
