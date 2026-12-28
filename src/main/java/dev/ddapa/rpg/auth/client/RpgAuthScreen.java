package dev.ddapa.rpg.auth.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ddapa.rpg.auth.network.AuthNetwork;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public final class RpgAuthScreen extends Screen {
    private static final int PANEL_WIDTH = 260;
    private static final int PANEL_HEIGHT = 190;

    private final String minecraftName;
    private final boolean registration;
    private EditBox loginField;
    private EditBox passwordField;
    private EditBox confirmPasswordField;
    private TextComponent status = new TextComponent("");
    private boolean statusSuccess;

    public RpgAuthScreen(String minecraftName, boolean registration) {
        super(new TextComponent(registration ? "Регистрация RPG" : "Вход в RPG"));
        this.minecraftName = minecraftName == null ? "" : minecraftName;
        this.registration = registration;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int fieldX = left + 18;
        int fieldWidth = PANEL_WIDTH - 36;

        this.loginField = new EditBox(this.font, fieldX, top + 55, fieldWidth, 18, new TextComponent("Логин"));
        this.loginField.setMaxLength(24);
        this.loginField.setSuggestion("Введите логин");
        this.addRenderableWidget(this.loginField);

        this.passwordField = new EditBox(this.font, fieldX, top + 91, fieldWidth, 18, new TextComponent("Пароль"));
        this.passwordField.setMaxLength(128);
        this.passwordField.setSuggestion("Введите пароль");
        this.passwordField.setFormatter((index, value) ->
                FormattedCharSequence.forward("*".repeat(value.length()), Style.EMPTY));
        this.addRenderableWidget(this.passwordField);

        if (this.registration) {
            this.confirmPasswordField = new EditBox(this.font, fieldX, top + 127, fieldWidth, 18,
                    new TextComponent("Повторите пароль"));
            this.confirmPasswordField.setMaxLength(128);
            this.confirmPasswordField.setSuggestion("Повторите пароль");
            this.confirmPasswordField.setFormatter((index, value) ->
                    FormattedCharSequence.forward("*".repeat(value.length()), Style.EMPTY));
            this.addRenderableWidget(this.confirmPasswordField);
        }

        this.addRenderableWidget(new Button(left + 18, top + 158, fieldWidth, 20,
                new TextComponent(this.registration ? "Зарегистрироваться" : "Войти"),
                button -> submit()));
        this.setInitialFocus(this.loginField);
    }

    private void submit() {
        String login = this.loginField.getValue().trim();
        String password = this.passwordField.getValue();
        if (login.length() < 3) {
            setServerMessage("Логин должен содержать минимум 3 символа.", false);
            return;
        }
        if (password.length() < 8) {
            setServerMessage("Пароль должен содержать минимум 8 символов.", false);
            return;
        }
        if (this.registration && !password.equals(this.confirmPasswordField.getValue())) {
            setServerMessage("Пароли не совпадают.", false);
            return;
        }
        AuthNetwork.CHANNEL.sendToServer(new AuthNetwork.SubmitAuthC2S(login, password, this.registration));
        this.passwordField.setValue("");
        if (this.confirmPasswordField != null) this.confirmPasswordField.setValue("");
        setServerMessage("Проверяем данные...", true);
    }

    public void setServerMessage(String message, boolean success) {
        this.status = new TextComponent(message);
        this.statusSuccess = success;
    }

    public void closeAfterSuccess() {
        this.loginField.setEditable(false);
        this.passwordField.setEditable(false);
        if (this.confirmPasswordField != null) this.confirmPasswordField.setEditable(false);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        fill(poseStack, left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xD91B1B1B);
        fill(poseStack, left, top, left + PANEL_WIDTH, top + 2, 0xFF6B8EAA);

        drawCenteredString(poseStack, this.font, this.title, this.width / 2, top + 12, 0xFFFFFF);
        drawCenteredString(poseStack, this.font, new TextComponent("Minecraft: " + this.minecraftName),
                this.width / 2, top + 31, 0xBFCBD6);
        drawString(poseStack, this.font, "Логин", left + 18, top + 44, 0xD8D8D8);
        drawString(poseStack, this.font, "Пароль", left + 18, top + 80, 0xD8D8D8);
        if (this.registration) drawString(poseStack, this.font, "Повтор пароля", left + 18, top + 116, 0xD8D8D8);

        super.render(poseStack, mouseX, mouseY, partialTick);
        if (!this.status.getString().isEmpty()) {
            int color = this.statusSuccess ? 0xFFB7E3B7 : 0xFFFF9999;
            drawCenteredString(poseStack, this.font, this.status, this.width / 2,
                    Mth.clamp(top + PANEL_HEIGHT + 8, 0, this.height - 10), color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}