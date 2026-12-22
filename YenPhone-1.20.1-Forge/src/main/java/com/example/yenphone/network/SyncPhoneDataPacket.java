package com.example.yenphone.network;

import com.example.yenphone.client.ClientPhoneCache;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SyncPhoneDataPacket {
    public final String myNumber;
    public final long balance;
    public final List<String> contacts;
    public final List<String> sms;
    public final List<String> forumPosts;
    public final String note;
    public final String statusMessage;

    public SyncPhoneDataPacket(String myNumber, long balance, List<String> contacts,
                               List<String> sms, List<String> forumPosts, String note, String statusMessage) {
        this.myNumber = myNumber;
        this.balance = balance;
        this.contacts = contacts;
        this.sms = sms;
        this.forumPosts = forumPosts;
        this.note = note;
        this.statusMessage = statusMessage;
    }

    public static void encode(SyncPhoneDataPacket pkt, FriendlyByteBuf buf) {
        buf.writeUtf(pkt.myNumber);
        buf.writeLong(pkt.balance);
        writeList(buf, pkt.contacts);
        writeList(buf, pkt.sms);
        writeList(buf, pkt.forumPosts);
        buf.writeUtf(pkt.note);
        buf.writeUtf(pkt.statusMessage);
    }

    public static SyncPhoneDataPacket decode(FriendlyByteBuf buf) {
        String num = buf.readUtf();
        long bal = buf.readLong();
        List<String> c = readList(buf);
        List<String> s = readList(buf);
        List<String> f = readList(buf);
        String n = buf.readUtf();
        String st = buf.readUtf();
        return new SyncPhoneDataPacket(num, bal, c, s, f, n, st);
    }

    private static void writeList(FriendlyByteBuf buf, List<String> list) {
        buf.writeInt(list.size());
        for (String str : list) buf.writeUtf(str);
    }

    private static List<String> readList(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) list.add(buf.readUtf());
        return list;
    }

    public static void handle(SyncPhoneDataPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientPhoneCache.update(pkt));
        ctx.get().setPacketHandled(true);
    }
}
