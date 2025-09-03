package team.creative.enhancedvisuals.api.type;

import com.mojang.blaze3d.systems.RenderPass;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.creative.enhancedvisuals.EnhancedVisuals;

public class VisualTypeFocus extends VisualTypeShader {
	public static final ResourceLocation FOCUS_SHADER = ResourceLocation.tryBuild(EnhancedVisuals.MODID, "blobs2");

	public VisualTypeFocus(String name) {
		super(name, FOCUS_SHADER);
	}

	@Override
	@Environment(EnvType.CLIENT)
	@OnlyIn(Dist.CLIENT)
	public void changeProperties(RenderPass pass, float intensity) {
		pass.setUniform("Radius", intensity);
	}
}
