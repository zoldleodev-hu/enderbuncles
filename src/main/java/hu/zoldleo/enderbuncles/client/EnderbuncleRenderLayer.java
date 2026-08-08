package hu.zoldleo.enderbuncles.client;

import codechicken.enderstorage.api.Frequency;
import codechicken.enderstorage.client.model.ButtonModelLibrary;
import codechicken.enderstorage.client.render.RenderCustomEndPortal;
import codechicken.lib.colour.EnumColour;
import codechicken.lib.render.CCModel;
import codechicken.lib.render.CCModelLibrary;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.RenderUtils;
import codechicken.lib.util.ClientUtils;
import codechicken.lib.vec.Matrix4;
import codechicken.lib.vec.Rotation;
import codechicken.lib.vec.Scale;
import codechicken.lib.vec.Transformation;
import codechicken.lib.vec.Translation;
import codechicken.lib.vec.Vector3;
import codechicken.lib.vec.Vertex5;
import codechicken.lib.vec.uv.UVTranslation;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import hu.zoldleo.enderbuncles.Enderbuncles;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class EnderbuncleRenderLayer extends GeoRenderLayer<Starbuncle> {
    private static final RenderType pearlType = CCModelLibrary.getIcos4RenderType(ResourceLocation.fromNamespaceAndPath("enderstorage", "textures/hedronmap.png"));
    private static final ResourceLocation buttonTexture = ResourceLocation.fromNamespaceAndPath("enderstorage", "textures/buttons.png");
    private static final ResourceLocation noseTexture = ResourceLocation.fromNamespaceAndPath(Enderbuncles.MODID, "textures/nose.png");

    private static final CCModel[] buttons = new CCModel[3];
    private static final CCModel nose = CCModel.quadModel(20);
    private static final RenderCustomEndPortal renderEndPortal = new RenderCustomEndPortal(9.5/16., -2./16., 2./16., 2./16., 6./16.);

    public EnderbuncleRenderLayer(GeoRenderer<Starbuncle> entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    public void renderForBone(PoseStack poseStack, Starbuncle animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (bone.getName().equals("head"))
            renderHead(poseStack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
        else if (bone.getName().equals("basket"))
            renderTail(poseStack, animatable, bufferSource, packedLight, packedOverlay);
    }

    private void renderHead(PoseStack poseStack, Starbuncle animatable, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
        Frequency frequency = animatable.getExistingDataOrNull(Enderbuncles.ENDERBUNCLE_ATTACHMENT);
        if (frequency == null)
            return;
        CCRenderState ccrs = CCRenderState.instance();
        ccrs.brightness = packedLight;
        ccrs.overlay = packedOverlay;
        ccrs.bind(renderer.getRenderType(animatable, buttonTexture, bufferSource, partialTick), bufferSource);
        EnumColour[] colours = frequency.toArray();
        Matrix4 mat = new Matrix4(poseStack);

        for (int i = 0; i < 3; i++)
            buttons[i].render(ccrs, mat, new UVTranslation(0.25 * (double)(colours[i].getWoolMeta() % 4), 0.25 * (double)(colours[i].getWoolMeta() / 4)));

        if (frequency.hasOwner()) {
            ccrs.bind(renderer.getRenderType(animatable, noseTexture, bufferSource, partialTick), bufferSource);
            nose.render(ccrs, mat);
        }

        ccrs.reset();
    }

    private void renderTail(PoseStack poseStack, Starbuncle animatable, MultiBufferSource bufferSource,int packedLight, int packedOverlay) {
        if (!animatable.hasData(Enderbuncles.ENDERBUNCLE_ATTACHMENT))
            return;
        CCRenderState ccrs = CCRenderState.instance();
        ccrs.brightness = packedLight;
        ccrs.overlay = packedOverlay;

        renderEndPortal.render(poseStack, bufferSource);

        double time = ClientUtils.getRenderTime() + (((double)animatable.getUUID().getMostSignificantBits() / (double) animatable.getUUID().getLeastSignificantBits()) % 1);
        Matrix4 pearlMat = RenderUtils.getMatrix(new Matrix4(poseStack), new Vector3(0.0, 0.7 + RenderUtils.getPearlBob(time) * 0.5, 0.25), new Rotation(time / 3.0, Vector3.Y_POS), 0.02);
        ccrs.brightness = 15728880;
        ccrs.bind(pearlType, bufferSource);
        CCModelLibrary.icosahedron4.render(ccrs, pearlMat);

        ccrs.reset();
    }

    static {
        for (int i = 0; i < 3; i++)
            buttons[i] = ButtonModelLibrary.button.copy().apply(new Scale(0.5).with(new Translation(0.1 - i * 0.1, 0.375, -4.5/16.)));

        Vector3 min = new Vector3(-0.03125, -0.03125, -0.03125);
        Vector3 max = new Vector3(0.03125, 0.03125, 0);
        Transformation t = new Scale(1.01).with(new Translation(0, 3.5/16., -6.5/16.));
        min.apply(t);
        max.apply(t);
        Vector3[] corners = new Vector3[]{new Vector3(min.x, min.y, min.z), new Vector3(max.x, min.y, min.z), new Vector3(max.x, max.y, min.z), new Vector3(min.x, max.y, min.z), new Vector3(min.x, min.y, max.z), new Vector3(max.x, min.y, max.z), new Vector3(max.x, max.y, max.z), new Vector3(min.x, max.y, max.z)};
        Vertex5[] verts = nose.verts;
        // up
        verts[ 0] = new Vertex5(corners[7], 0, 0);
        verts[ 1] = new Vertex5(corners[6], 1, 0);
        verts[ 2] = new Vertex5(corners[2], 1, 1);
        verts[ 3] = new Vertex5(corners[3], 0, 1);
        // down
        verts[ 4] = new Vertex5(corners[4], 0, 0);
        verts[ 5] = new Vertex5(corners[0], 0, 1);
        verts[ 6] = new Vertex5(corners[1], 1, 1);
        verts[ 7] = new Vertex5(corners[5], 1, 0);
        // front
        verts[ 8] = new Vertex5(corners[0], 0, 0);
        verts[ 9] = new Vertex5(corners[3], 1, 0);
        verts[10] = new Vertex5(corners[2], 1, 1);
        verts[11] = new Vertex5(corners[1], 0, 1);
        // left
        verts[12] = new Vertex5(corners[6], 0, 0);
        verts[13] = new Vertex5(corners[5], 1, 0);
        verts[14] = new Vertex5(corners[1], 1, 1);
        verts[15] = new Vertex5(corners[2], 0, 1);
        // right
        verts[16] = new Vertex5(corners[7], 1, 0);
        verts[17] = new Vertex5(corners[3], 1, 1);
        verts[18] = new Vertex5(corners[0], 0, 1);
        verts[19] = new Vertex5(corners[4], 0, 0);
        nose.computeNormals();
    }
}