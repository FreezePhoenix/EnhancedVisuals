package team.creative.enhancedvisuals.api.type;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.imageio.ImageIO;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.creative.creativecore.client.render.GuiRenderHelper;
import team.creative.creativecore.common.config.api.CreativeConfig;
import team.creative.creativecore.common.util.mc.ColorUtils;
import team.creative.enhancedvisuals.EnhancedVisuals;
import team.creative.enhancedvisuals.api.Visual;
import team.creative.enhancedvisuals.api.VisualCategory;
import team.creative.enhancedvisuals.api.VisualHandler;
import team.creative.enhancedvisuals.client.render.TextureCache;
import team.creative.enhancedvisuals.mixin.GuiGraphicsInvoker;

public abstract class VisualTypeTexture extends VisualType {
    
    private static final float DEFAULT_PARTICLE_SIZE = 0.15F;
    
    @CreativeConfig
    public int animationSpeed;
    public String domain;
    
    public VisualTypeTexture(VisualCategory category, String name, String domain, int animationSpeed) {
        super(name, category);
        this.domain = domain;
        this.animationSpeed = animationSpeed;
    }
    
    public VisualTypeTexture(VisualCategory category, String name, int animationSpeed) {
        this(category, name, null, animationSpeed);
    }
    
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public TextureCache[] resources;
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public Dimension dimension;
    @OnlyIn(Dist.CLIENT)
    public float ratio;
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public void loadResources(ResourceManager manager) {
        String baseLocation = "visuals/" + cat.name() + "/" + name + "/" + name;
        
        List<TextureCache> caches = new ArrayList<>();
        int i = 0;
        TextureCache resource = null;
        String domain = this.domain == null ? EnhancedVisuals.MODID : this.domain;
        try {
            while ((resource = TextureCache.parse(manager, domain, baseLocation + i)) != null) {
                if (i == 0) {
                    Optional<Resource> re = manager.getResource(resource.getFirst());
                    if (re.isPresent()) {
                        InputStream input = re.orElseThrow().open();
                        try {
                            BufferedImage image = ImageIO.read(input);
                            dimension = new Dimension(image.getWidth(), image.getHeight());
                            ratio = dimension.width / (float) dimension.height;
                        } finally {
                            input.close();
                        }
                    }
                }
                caches.add(resource);
                i++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        resources = caches.toArray(new TextureCache[0]);
        if (resources.length == 0)
            EnhancedVisuals.LOGGER.warn("Could not find any resources for '" + name + "'!");
        
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public int getVariantAmount() {
        return resources.length;
    }
    
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public ResourceLocation getResource(Visual visual) {
        if (animationSpeed > 0) {
            long time = Math.abs(System.nanoTime() / 3000000 / animationSpeed);
            return resources[(int) (time % resources.length)].getResource();
        }
        return resources[visual.variant].getResource();
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    @OnlyIn(Dist.CLIENT)
    public void render(GuiGraphics graphics, PoseStack pose, VisualHandler handler, Visual visual, TextureManager manager, int screenWidth, int screenHeight, float partialTicks) {
        int red = visual.color != null ? visual.color.getRed() : 255;
        int green = visual.color != null ? visual.color.getGreen() : 255;
        int blue = visual.color != null ? visual.color.getBlue() : 255;

        int width = visual.getWidth(screenWidth);
        int height = visual.getHeight(screenHeight);

        float opacity = visual.getOpacity();

        int color = ColorUtils.rgba(red, green, blue, (int) (opacity * 255));
        ((GuiGraphicsInvoker) graphics).invokeInnerBlit(RenderType::guiTextured, getResource(visual), 0, width, 0, height, 0, 1, 0, 1, color);
    }
    
    @Override
    public int getWidth(int screenWidth, int screenHeight) {
        return (int) (screenHeight * DEFAULT_PARTICLE_SIZE * ratio);
    }
    
    @Override
    public int getHeight(int screenWidth, int screenHeight) {
        return (int) (screenHeight * DEFAULT_PARTICLE_SIZE);
    }
}
