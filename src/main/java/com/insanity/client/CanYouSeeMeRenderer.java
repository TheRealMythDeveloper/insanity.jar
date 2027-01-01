package com.insanity.client;



import com.insanity.entity.CanYouSeeMe;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CanYouSeeMeRenderer extends MobRenderer<CanYouSeeMe, HumanoidModel<CanYouSeeMe>>{ 
    private static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
    //placeholder ^
    public CanYouSeeMeRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }
    @Override
    public ResourceLocation getTextureLocation(CanYouSeeMe entity) {
        return TEXTURE;
    }
    
}
