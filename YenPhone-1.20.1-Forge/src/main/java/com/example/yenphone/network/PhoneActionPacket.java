package com.example.yenphone.network;

import com.example.yenphone.data.PhoneSavedData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class PhoneActionPacket {
    public final String action;
    public final String arg1;
    public final String arg2;

    public PhoneActionPacket(String action, String arg1, String arg2) {
        this.action = action;
        this.arg1 = arg1;
        this.arg2 = arg2;
    }

    public static void encode(PhoneActionPacket pkt, FriendlyByteBuf buf) {
        buf.writeUtf(pkt.action);
        buf.writeUtf(pkt.arg1);
        buf.writeUtf(pkt.arg2);
    }

    public static PhoneActionPacket decode(FriendlyByteBuf buf) {
        return new PhoneActionPacket(buf.readUtf(), buf.readUtf(), buf.readUtf());
    }

    public static void handle(PhoneActionPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            PhoneSavedData data = PhoneSavedData.get((ServerLevel) player.level());
            String status = "Готово";

            switch (pkt.action) {
                case "TRANSFER" -> {
                    try {
                        long amt = Long.parseLong(pkt.arg2.trim());
                        status = data.transferYenByNumber(player.getUUID(), pkt.arg1, amt);
                    } catch (NumberFormatException e) {
                        status = "Неверная сумма!";
                    }
                }
                case "ADD_CONTACT" -> {
                    if (!pkt.arg1.isBlank()) {
                        data.addContact(player.getUUID(), pkt.arg1.trim() + " : " + pkt.arg2.trim());
                        status = "Контакт сохранён";
                    }
                }
                case "SEND_SMS" -> {
                    if (!pkt.arg1.isBlank() && !pkt.arg2.isBlank()) {
                        status = data.sendSms(player.getUUID(), player.getName().getString(), pkt.arg1, pkt.arg2);
                    }
                }
                case "FORUM_POST" -> {
                    if (!pkt.arg1.isBlank()) {
                        data.addForumPost(player.getName().getString(), pkt.arg1.trim());
                        status = "Пост опубликован";
                    }
                }
                case "SAVE_NOTE" -> {
                    data.setNote(player.getUUID(), pkt.arg1);
                    status = "Заметка сохранена";
                }
            }

            SyncPhoneDataPacket base = data.createSyncPacket(player.getUUID());
            SyncPhoneDataPacket reply = new SyncPhoneDataPacket(
                    base.myNumber, base.balance, base.contacts, base.sms, base.forumPosts, base.note, status
            );
            PhoneNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), reply);
        });
        ctx.get().setPacketHandled(true);
    }
}
