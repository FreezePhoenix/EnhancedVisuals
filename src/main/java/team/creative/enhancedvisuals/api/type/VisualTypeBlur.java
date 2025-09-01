package team.creative.enhancedvisuals.api.type;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.PostChainConfig;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.creative.enhancedvisuals.mixin.PostChainAccessor;
import team.creative.enhancedvisuals.mixin.PostPassAccessor;

import java.util.List;

public class VisualTypeBlur extends VisualTypeShader {
    
    public static final ResourceLocation BLUR_SHADER = ResourceLocation.withDefaultNamespace("blur");
    
    public VisualTypeBlur(String name) {
        super(name, BLUR_SHADER);
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public void changeProperties(float intensity) {
        for (PostPass pass : ((PostChainAccessor) postChain).getPasses()) {
            List<PostChainConfig.Uniform> uniforms = ((PostPassAccessor) pass).getUniforms();
            for(PostChainConfig.Uniform uniform : uniforms) {
                if(uniform.name().equals("Radius") && uniform.values().isPresent()) {
                    uniform.values().get().set(0, Math.max(1, (float) Math.floor(intensity)));
                }
            }
        }
    }
    
}
