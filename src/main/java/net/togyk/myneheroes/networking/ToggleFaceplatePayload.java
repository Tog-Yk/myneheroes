package net.togyk.myneheroes.networking;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record ToggleFaceplatePayload() implements CustomPayload {
    public static final Id<ToggleFaceplatePayload> ID = new Id<>(ModMessages.TOGGLE_FACEPLATE_PACKET_ID);
    public static final PacketCodec<RegistryByteBuf, ToggleFaceplatePayload> CODEC = PacketCodec.unit(new ToggleFaceplatePayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
