package team.creative.enhancedvisuals.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.renderer.texture.TextureManager;
import team.creative.creativecore.common.util.mc.LanguageUtils;
import team.creative.enhancedvisuals.EnhancedVisuals;
import team.creative.enhancedvisuals.api.Visual;
import team.creative.enhancedvisuals.api.VisualCategory;
import team.creative.enhancedvisuals.api.type.VisualType;
import team.creative.enhancedvisuals.client.EVClient;
import team.creative.enhancedvisuals.client.VisualManager;

import java.util.Collection;

public class EVRenderer {

	public static boolean reloadResources = false;
	private static final Minecraft mc = Minecraft.getInstance();
	private static String lastRenderedMessage;
	private static int framebufferWidth;
	private static int framebufferHeight;

	public static void init() {
	}

	public static void renderShaders(DeltaTracker tracker) {
		float partialTicks = tracker.getGameTimeDeltaPartialTick(false);

		RenderSystem.resetTextureMatrix();

		int screenWidth = mc.getWindow().getWidth();
		int screenHeight = mc.getWindow().getHeight();
		var renderTarget = mc.getMainRenderTarget();

		RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(renderTarget.getDepthTexture(), 1.0);
		renderVisuals(
				null,
				new PoseStack(),
				VisualManager.visuals(VisualCategory.shader),
				mc.getTextureManager(),
				screenWidth,
				screenHeight,
				partialTicks
		);
	}

	public static void render(Object object) {
		GuiGraphics graphics = (GuiGraphics) object;
		if (EVClient.shouldRender()) {
			TextureManager manager = mc.getTextureManager();
			if (reloadResources) {
				for (VisualType type : VisualType.getTypes())
					type.loadResources(mc.getResourceManager());
				reloadResources = false;
			}

			if (!(mc.screen instanceof DeathScreen)) {
				float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);

				if (mc.getMainRenderTarget().width != framebufferWidth || mc.getMainRenderTarget().height != framebufferHeight) {
					for (VisualType type : VisualType.getTypes())
						type.resize(mc.getMainRenderTarget());
					framebufferWidth = mc.getMainRenderTarget().width;
					framebufferHeight = mc.getMainRenderTarget().height;
				}

				int screenWidth = mc.getWindow().getGuiScaledWidth();
				int screenHeight = mc.getWindow().getGuiScaledHeight();
				renderVisuals(
						graphics,
						graphics.pose(),
						VisualManager.visuals(VisualCategory.overlay),
						manager,
						screenWidth,
						screenHeight,
						partialTicks
				);
				renderVisuals(
						graphics,
						graphics.pose(),
						VisualManager.visuals(VisualCategory.particle),
						manager,
						screenWidth,
						screenHeight,
						partialTicks
				);

			} else {
				if (EnhancedVisuals.MESSAGES.enabled) {
					if (lastRenderedMessage == null)
						lastRenderedMessage = LanguageUtils.translate(EnhancedVisuals.MESSAGES.pickRandomDeathMessage());

					if (lastRenderedMessage != null)
						graphics.drawString(
								mc.font,
								"\"" + lastRenderedMessage + "\"",
								mc.screen.width / 2 - mc.font.width(lastRenderedMessage) / 2,
								114,
								16777215
						);
				}
			}
		}

	}

	private static void renderVisuals(GuiGraphics graphics, PoseStack stack, Collection<Visual> visuals, TextureManager manager, int screenWidth, int screenHeight, float partialTicks) {
		if (visuals == null || visuals.isEmpty())
			return;
		try {

			for (Visual visual : visuals)
				if (visual.isVisible())
					visual.render(graphics, stack, manager, screenWidth, screenHeight, partialTicks);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
