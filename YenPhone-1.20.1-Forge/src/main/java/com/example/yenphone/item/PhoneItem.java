package com.example.yenphone.item;

import com.example.yenphone.client.PhoneScreen;
import com.example.yenphone.data.PhoneSavedData;
import com.example.yenphone.network.PhoneNetwork;
import com.example.yenphone.network.SyncPhoneDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.PacketDistributor;

public class PhoneItem extends Item {
    public PhoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            PhoneSavedData data = PhoneSavedData.get((ServerLevel) level);
            SyncPhoneDataPacket pkt = data.createSyncPacket(serverPlayer.getUUID());
            PhoneNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), pkt);
        } else if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    Minecraft.getInstance().setScreen(new PhoneScreen()));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
