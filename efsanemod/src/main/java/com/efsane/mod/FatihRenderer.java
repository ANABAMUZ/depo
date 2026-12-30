package com.efsane.mod;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

public class FatihRenderer extends BipedEntityRenderer<FatihEntity, PlayerEntityModel<FatihEntity>> {
    public FatihRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    public Identifier getTexture(FatihEntity entity) {
        return EfsaneMod.id("textures/entity/fatih.png");
    }
}
