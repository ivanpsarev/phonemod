package com.example.yenphone.network;

import com.example.yenphone.YenPhoneMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class PhoneNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(YenPhoneMod.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SyncPhoneDataPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncPhoneDataPacket::encode)
                .decoder(SyncPhoneDataPacket::decode)
                .consumerMainThread(SyncPhoneDataPacket::handle)
                .add();

        CHANNEL.messageBuilder(PhoneActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PhoneActionPacket::encode)
                .decoder(PhoneActionPacket::decode)
                .consumerMainThread(PhoneActionPacket::handle)
                .add();
    }
}
