package team.creative.enhancedvisuals.api.type;

import com.mojang.blaze3d.systems.RenderPass;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class VisualTypeBlur extends VisualTypeShader {
    
    public static final ResourceLocation BLUR_SHADER = ResourceLocation.withDefaultNamespace("blur");
    
    public VisualTypeBlur(String name) {
        super(name, BLUR_SHADER);
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public void changeProperties(RenderPass pass, float intensity) {
        pass.setUniform("Radius", Math.max(1, (float) Math.floor(intensity)));
    }
}
