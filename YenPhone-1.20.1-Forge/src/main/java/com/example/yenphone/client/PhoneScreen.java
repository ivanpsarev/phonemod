package com.example.yenphone.client;

import com.example.yenphone.network.PhoneActionPacket;
import com.example.yenphone.network.PhoneNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PhoneScreen extends Screen {
    private String currentApp = "HOME";
    private EditBox input1;
    private EditBox input2;

    public PhoneScreen() {
        super(Component.literal("YenPhone"));
    }

    private void switchApp(String app) {
        this.currentApp = app;
        ClientPhoneCache.statusMessage = "";
        this.rebuildWidgets();
    }

    @Override
    protected void init() {
        int phoneW = 190;
        int phoneH = 240;
        int left = (this.width - phoneW) / 2;
        int top = (this.height - phoneH) / 2;

        if (currentApp.equals("HOME")) {
            addRenderableWidget(Button.builder(Component.literal("Банк (¥)"), b -> switchApp("BANK"))
                    .bounds(left + 15, top + 45, 75, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Контакты"), b -> switchApp("CONTACTS"))
                    .bounds(left + 100, top + 45, 75, 22).build());
            addRenderableWidget(Button.builder(Component.literal("СМС"), b -> switchApp("SMS"))
                    .bounds(left + 15, top + 75, 75, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Форум"), b -> switchApp("FORUM"))
                    .bounds(left + 100, top + 75, 75, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Камера"), b -> takePhoto())
                    .bounds(left + 15, top + 105, 75, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Заметки"), b -> switchApp("NOTES"))
                    .bounds(left + 100, top + 105, 75, 22).build());
        } else if (currentApp.equals("BANK")) {
            input1 = new EditBox(this.font, left + 15, top + 70, 160, 18, Component.literal("Номер (+23...)"));
            input1.setHint(Component.literal("+23 xxx xxx xx xx"));
            addRenderableWidget(input1);

            input2 = new EditBox(this.font, left + 15, top + 95, 160, 18, Component.literal("Сумма ¥"));
            input2.setHint(Component.literal("Сумма в йенах"));
            addRenderableWidget(input2);

            addRenderableWidget(Button.builder(Component.literal("Перевести ¥"), b ->
                    PhoneNetwork.CHANNEL.sendToServer(new PhoneActionPacket("TRANSFER", input1.getValue(), input2.getValue())))
                    .bounds(left + 15, top + 120, 160, 20).build());
        } else if (currentApp.equals("CONTACTS")) {
            input1 = new EditBox(this.font, left + 15, top + 55, 75, 18, Component.literal("Имя"));
            input1.setHint(Component.literal("Имя"));
            addRenderableWidget(input1);

            input2 = new EditBox(this.font, left + 95, top + 55, 80, 18, Component.literal("Номер"));
            input2.setHint(Component.literal("+23..."));
            addRenderableWidget(input2);

            addRenderableWidget(Button.builder(Component.literal("Добавить контакт"), b ->
                    PhoneNetwork.CHANNEL.sendToServer(new PhoneActionPacket("ADD_CONTACT", input1.getValue(), input2.getValue())))
                    .bounds(left + 15, top + 78, 160, 18).build());
        } else if (currentApp.equals("SMS")) {
            input1 = new EditBox(this.font, left + 15, top + 40, 160, 18, Component.literal("Номер"));
            input1.setHint(Component.literal("+23 xxx xxx xx xx"));
            addRenderableWidget(input1);

            input2 = new EditBox(this.font, left + 15, top + 62, 160, 18, Component.literal("Текст"));
            input2.setHint(Component.literal("Сообщение..."));
            addRenderableWidget(input2);

            addRenderableWidget(Button.builder(Component.literal("Отправить СМС"), b ->
                    PhoneNetwork.CHANNEL.sendToServer(new PhoneActionPacket("SEND_SMS", input1.getValue(), input2.getValue())))
                    .bounds(left + 15, top + 84, 160, 18).build());
        } else if (currentApp.equals("FORUM")) {
            input1 = new EditBox(this.font, left + 15, top + 40, 160, 18, Component.literal("Пост"));
            input1.setHint(Component.literal("Написать на форум..."));
            addRenderableWidget(input1);

            addRenderableWidget(Button.builder(Component.literal("Опубликовать"), b -> {
                PhoneNetwork.CHANNEL.sendToServer(new PhoneActionPacket("FORUM_POST", input1.getValue(), ""));
                input1.setValue("");
            }).bounds(left + 15, top + 62, 160, 18).build());
        } else if (currentApp.equals("NOTES")) {
            input1 = new EditBox(this.font, left + 15, top + 50, 160, 18, Component.literal("Заметка"));
            input1.setValue(ClientPhoneCache.note);
            addRenderableWidget(input1);

            addRenderableWidget(Button.builder(Component.literal("Сохранить"), b ->
                    PhoneNetwork.CHANNEL.sendToServer(new PhoneActionPacket("SAVE_NOTE", input1.getValue(), "")))
                    .bounds(left + 15, top + 75, 160, 20).build());
        }

        // Home button
        addRenderableWidget(Button.builder(Component.literal("● Домой"), b -> switchApp("HOME"))
                .bounds(left + 60, top + phoneH - 24, 70, 18).build());
    }

    private void takePhoto() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(null);
        Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(), msg -> {
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.literal("[YenPhone] Фото сохранено в галерею (screenshots)!"), false);
            }
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int phoneW = 190;
        int phoneH = 240;
        int left = (this.width - phoneW) / 2;
        int top = (this.height - phoneH) / 2;

        // Корпус и экран
        g.fill(left, top, left + phoneW, top + phoneH, 0xFF1A1A2E);
        g.fill(left + 6, top + 10, left + phoneW - 6, top + phoneH - 28, 0xFF16213E);

        // Шапка
        g.drawCenteredString(this.font, "YenPhone - " + currentApp, left + phoneW / 2, top + 16, 0xFFFFFF);
        g.drawCenteredString(this.font, ClientPhoneCache.myNumber, left + phoneW / 2, top + 28, 0x64DFDF);

        if (currentApp.equals("BANK")) {
            g.drawString(this.font, "Баланс: " + ClientPhoneCache.balance + " ¥", left + 15, top + 50, 0x55FF55);
        } else if (currentApp.equals("CONTACTS")) {
            renderList(g, ClientPhoneCache.contacts, left + 15, top + 105, 8);
        } else if (currentApp.equals("SMS")) {
            renderList(g, ClientPhoneCache.sms, left + 15, top + 110, 7);
        } else if (currentApp.equals("FORUM")) {
            renderList(g, ClientPhoneCache.forumPosts, left + 15, top + 88, 9);
        }

        if (!ClientPhoneCache.statusMessage.isEmpty()) {
            g.drawCenteredString(this.font, ClientPhoneCache.statusMessage, left + phoneW / 2, top + phoneH - 40, 0xFFD166);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderList(GuiGraphics g, List<String> items, int x, int y, int maxLines) {
        int start = Math.max(0, items.size() - maxLines);
        int row = 0;
        for (int i = start; i < items.size(); i++) {
            String line = items.get(i);
            if (line.length() > 28) line = line.substring(0, 28) + "...";
            g.drawString(this.font, line, x, y + row * 11, 0xE0E0E0);
            row++;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
