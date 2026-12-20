package com.goaty1208.victoriacraft;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

public class DebugStatsRenderer<T extends BlockEntity & DebugStatsProvider> implements BlockEntityRenderer<T> {
    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
            int packedLight, int packedOverlay) {
        if (!DebugStats.enabled) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        poseStack.pushPose();
        poseStack.translate(0.5D, 3.25D, 0.5D);
        poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(0.025F, -0.025F, 0.025F);

        List<String> lines = blockEntity.getDebugStats();
        for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
            Component text = Component.literal(lines.get(lineIndex));
            float xPosition = -font.width(text) / 2.0F;
            font.drawInBatch(
                    text,
                    xPosition,
                    lineIndex * 10.0F,
                    -1,
                    true,
                    poseStack.last().pose(),
                    buffers,
                    Font.DisplayMode.POLYGON_OFFSET,
                    0,
                    15728880);
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRender(T blockEntity, net.minecraft.world.phys.Vec3 cameraPosition) {
        BlockPos pos = blockEntity.getBlockPos();
        return pos.distToCenterSqr(cameraPosition) <= 48.0D * 48.0D;
    }
}
