package dev.tauri.jsgtransporters.client.renderer.blockentity.rings;

import dev.tauri.jsgcore.client.renderer.PoseUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import dev.tauri.jsgcore.mapping.client.ClientMapping;
import dev.tauri.jsgcore.client.renderer.shader.RenderTypes;
import dev.tauri.jsgcore.client.renderer.SubmitBufferSource;
import dev.tauri.jsgcore.client.renderer.IBufferSource;
import com.mojang.math.Axis;
import dev.tauri.jsgcore.client.renderer.LinkableRenderer;
import dev.tauri.jsgcore.common.util.math.MathFunctionImpl;
import dev.tauri.jsgcore.common.util.vectors.Vector2f;
import dev.tauri.jsgtransporters.common.blockentity.rings.RingsAbstractBE;
import dev.tauri.jsgtransporters.common.state.renderer.RingsRendererState;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static dev.tauri.jsgtransporters.common.blockentity.rings.RingsAbstractBE.RING_ANIMATION_LENGTH;

public abstract class RingsAbstractRenderer<S extends RingsRendererState, T extends RingsAbstractBE> implements BlockEntityRenderer<T, RingsAbstractRenderer.RenderState>, LinkableRenderer {
    public RingsAbstractRenderer(BlockEntityRendererProvider.Context ignored) {
    }

    public T tileEntity;
    public PoseStack stack;
    public IBufferSource source;
    public int combinedLight;
    public Level level;
    public float partialTicks;
    public S rendererState;

    @Override
    @ParametersAreNonnullByDefault
    @Nonnull
    public AABB getRenderBoundingBox(T blockEntity) {
        return AABB.INFINITE;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64 * 3;
    }

    public int getCombinedLight(int yOffset) {
        int count = 0;
        int count2 = 0;
        long blockSum = 0;
        long skySum = 0;
        for (var x = -2; x <= 2; x++) {
            for (var z = -2; z <= 2; z += (x == -2 || x == 2 ? 1 : 4)) {
                var pos = tileEntity.getBlockPos().offset(x, yOffset, z);
                count++;
                count2 += 2;
                int light = ClientMapping.getLightCoords(level, pos);
                blockSum += (LightCoordsUtil.block(light) * 2L);
                skySum += LightCoordsUtil.sky(light);
            }
        }
        if (count == 0) return LightCoordsUtil.FULL_BRIGHT;
        return LightCoordsUtil.pack((int) (blockSum / count2), (int) (skySum / count));
    }

    private final MathFunctionImpl START_FUNC = new MathFunctionImpl((x) -> {
        var sin = Math.sin(x * Math.PI);
        var c = 25f;
        return (float) ((-Math.cos(x * Math.PI) + ((sin * sin) / (1.035f * (1 + (Math.abs(getStartingOffset() - 1f) / c)))) + Math.sin(x * Math.PI * 2) / (5f * (1 + (Math.abs(getStartingOffset() - 1f) / c) * 5f)) + 1f) / 2f);
    });
    private static final MathFunctionImpl END_FUNC = new MathFunctionImpl((x) -> (float) ((-Math.cos((x + 1) * Math.PI) + 1f) / 2f));

    /**
     * Rings animation function <br>
     * float x- current progress 0 - 1 <br>
     * int index - index of the ring to handle animation for
     */
    public final BiFunction<Float, Integer, Float> RING_ANIMATION = (x, index) -> {
        x = x * 6;
        if (getStartingOffset() < 0) index = getRingsCount() - index - 1;

        var startX = 0.25f * index;
        var endX = 5f - (0.25f * index);

        if (x < startX || x > (endX + 1f)) return 0f;
        if (x <= (startX + 1)) return START_FUNC.apply(x - startX);
        if (x >= endX) return END_FUNC.apply(x - endX);
        return 1f;
    };

    @Override
    public @NonNull RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    @ParametersAreNonnullByDefault
    public void extractRenderState(T be, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.be = be;
        state.partialTick = partialTick;
    }

    @Override
    @ParametersAreNonnullByDefault
    @SuppressWarnings("unchecked")
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        var buffer = new SubmitBufferSource(collector);
        render((T) state.be, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.flush(poseStack);
    }

    @ParametersAreNonnullByDefault
    @SuppressWarnings("unchecked")
    public void render(T pBlockEntity, float pPartialTick, PoseStack pPoseStack, IBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        tileEntity = pBlockEntity;
        if (tileEntity.getRendererStateClient() == null) return;
        rendererState = (S) pBlockEntity.getRendererStateClient();
        this.stack = pPoseStack;
        this.partialTicks = pPartialTick;
        this.source = pBuffer;
        level = tileEntity.getLevel();
        if (level == null) return;
        this.combinedLight = getCombinedLight(0);

        renderLink(tileEntity.getBlockPos(), tileEntity, pPoseStack, pBuffer);

        stack.pushPose();
        stack.translate(0.5, 0.5, 0.5);
        stack.pushPose();

        // init topY and bottomY coordinate of each ring - used to calculate the white flash light effect
        var ringsPoints = new HashMap<Integer, Pair<Double, Double>>();
        for (var i = 0; i < getRingsCount(); i++) {
            var y = getYOffset(i);
            if (y == 0 && i != (getStartingOffset() >= 0 ? (getRingsCount() - 1) : 0)) continue;
            ringsPoints.put(i, getRingCorners(i));
        }

        // render white flash
        var whiteFlashY = renderWhiteFlash();
        if (whiteFlashY != null) {
            var diameter = getRingDiameter();
            for (var i = 0; i < (getRingsCount() - 1); i++) {
                var current = ringsPoints.get(i);
                var next = ringsPoints.get(i + 1);

                var top = new Vector2f(diameter / 2f, current.right().floatValue());
                var bottom = new Vector2f(diameter / 2f, next.left().floatValue());

                drawWhiteFlashOutstandingQuad(whiteFlashY, top, bottom);
            }
        }

        // render rings
        for (var i = 0; i < getRingsCount(); i++) {
            var y = getYOffset(i);
            if (y == 0 && i != (getStartingOffset() >= 0 ? (getRingsCount() - 1) : 0)) continue;
            stack.pushPose();
            stack.translate(0, y, 0);
            renderRing(i, getCombinedLight((int) Math.ceil(y)));
            stack.popPose();
        }

        stack.popPose();
        stack.popPose();
    }


    /**
     * Renders ring. All translations to current y offset pos has already been done in parent method
     *
     * @param index index of the ring to render
     */
    public abstract void renderRing(int index, int combinedLight);

    /**
     * @return number of rings that should spawn when teleporting player
     */
    public int getRingsCount() {
        return 5;
    }

    /**
     * @return diameter of rings (in blocks)
     */
    public float getRingDiameter() {
        return 4.6f;
    }

    /**
     *
     * @param index the ring's index
     * @return current y offset for the specified ring
     */
    public double getYOffset(int index) {
        var time = rendererState.getAnimationTick(level.getGameTime(), partialTicks);
        var coef = (float) (time / (double) RING_ANIMATION_LENGTH);
        var value = getAnimation().apply(coef, index);
        return value * ((getStartingOffset() - 1f) + (3f - ((3f / getRingsCount()) * index) + 0.25f));
    }

    /**
     *
     * @return animation function for the rings
     */
    public BiFunction<Float, Integer, Float> getAnimation() {
        return RING_ANIMATION;
    }

    /**
     *
     * @param index the ring's index
     * @return top and bottom y coordinate of the specified ring
     */
    public Pair<Double, Double> getRingCorners(int index) {
        var middle = ((getStartingOffset() - 1f) + (3f - ((3f / getRingsCount()) * index) + 0.25f));
        var bottom = middle - (getRingHeight() / 2f);
        var top = middle + (getRingHeight() / 2f);
        return Pair.of(top, bottom);
    }

    /**
     * @return height of one ring (in blocks)
     */
    public float getRingHeight() {
        return 0.25f;
    }

    // should be ranged (>= 1 || <= -4) -> if not rings will overlap in the animation
    public double getStartingOffset() {
        return tileEntity.getVerticalOffset();
    }

    /**
     * Calculates and renders the white flash circle inside the rings
     *
     * @return current y offset of the white ring flash effect
     */
    @Nullable
    public Double renderWhiteFlash() {
        var time = (rendererState.getAnimationTick(level.getGameTime(), partialTicks) - ((3.834 - 1.674) * 20));
        if (time < 0) return null;
        var coef = (float) (time / ((4.96 - 4.0) * 20));
        if (coef > 1.1f) return null;
        var y = getStartingOffset() + (getStartingOffset() < 0 ? (coef * 3f) : (3f - (coef * 3f))) - 1f;


        List<Pair<Double, Pair<Vector2f, Vector2f>>> mapped = new ArrayList<>();
        if (Minecraft.getInstance().player == null) return null;
        var pPos = Minecraft.getInstance().player.position();
        for (var v : WHITE_FLASH_VERTEXES) {
            var pos = Vec3.atCenterOf(tileEntity.getBlockPos()).add(v.first().getX(), 0, v.first().getY());
            var dist = pPos.distanceTo(pos);
            mapped.add(Pair.of(dist, v));
        }
        var sorted = mapped.stream().sorted((e1, e2) -> e2.first().compareTo(e1.first())).collect(Collectors.toCollection(LinkedHashSet::new));

        stack.pushPose();
        stack.translate(0, y - 0.25f, 0);
        stack.scale(1.65f, 1.5f, 1.65f);

        for (var quad : sorted) {
            drawWhiteFlashQuad(quad.second().first(), quad.second().second());
        }


        stack.popPose();
        return y - 0.5;
    }

    private static final LinkedList<Pair<Vector2f, Vector2f>> WHITE_FLASH_VERTEXES = new LinkedList<>();

    static {
        var step = (360f / 36f);
        Vector2f lastVec = null;
        for (var i = 0f; i <= 360f; i += step) {
            var angle = Math.toRadians(i);
            var x = (float) Math.cos(angle);
            var z = (float) Math.sin(angle);
            if (lastVec != null)
                WHITE_FLASH_VERTEXES.addLast(Pair.of(lastVec, new Vector2f(x, z)));
            lastVec = new Vector2f(x, z);
        }
    }

    /**
     * Renders white circle inside the rings - teleport effect
     */
    private void drawWhiteFlashQuad(Vector2f start, Vector2f end) {
        SubmitBufferSource.draw(source, stack, RenderTypes.COLOR, (matrix, b) -> {
        // bottom
        b.addVertex(matrix, start.x, -0.75f, start.y).setColor(1f, 1f, 1f, 0f);
        b.addVertex(matrix, end.x, -0.75f, end.y).setColor(1f, 1f, 1f, 0f);
        b.addVertex(matrix, end.x, 1 / 3f - 0.5f, end.y).setColor(1f, 1f, 1f, 1f);
        b.addVertex(matrix, start.x, 1 / 3f - 0.5f, start.y).setColor(1f, 1f, 1f, 1f);

        // middle
        b.addVertex(matrix, start.x, 1 / 3f - 0.5f, start.y).setColor(1f, 1f, 1f, 1f);
        b.addVertex(matrix, end.x, 1 / 3f - 0.5f, end.y).setColor(1f, 1f, 1f, 1f);
        b.addVertex(matrix, end.x, 2 / 3f - 0.5f, end.y).setColor(1f, 1f, 1f, 1f);
        b.addVertex(matrix, start.x, 2 / 3f - 0.5f, start.y).setColor(1f, 1f, 1f, 1f);

        // top
        b.addVertex(matrix, start.x, 2 / 3f - 0.5f, start.y).setColor(1f, 1f, 1f, 1f);
        b.addVertex(matrix, end.x, 2 / 3f - 0.5f, end.y).setColor(1f, 1f, 1f, 1f);
        b.addVertex(matrix, end.x, 0.75f, end.y).setColor(1f, 1f, 1f, 0f);
        b.addVertex(matrix, start.x, 0.75f, start.y).setColor(1f, 1f, 1f, 0f);
        });
    }

    /**
     * Renders white flashes that go outside the rings between them - the light shine effect
     */
    private void drawWhiteFlashOutstandingQuad(double y, Vector2f ringPointTop, Vector2f ringPointBottom) {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        var coef = 1f - (float) (Math.abs(ringPointBottom.getY() - y) / ringPointBottom.getX()) / 2f;
        if (coef < 0.5f) return;
        var length = 2f * coef;

        stack.pushPose();
        var playerRot = p.getViewYRot(partialTicks);
        PoseUtil.rotate(stack, Axis.YN.rotationDegrees(playerRot));
        for (int i = 0; i < 2; i++) {
            stack.pushPose();
            if (i == 1)
                PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
            SubmitBufferSource.draw(source, stack, RenderTypes.COLOR, (matrix, b) -> {
            // between rings
            b.addVertex(matrix, ringPointBottom.getX() - 1f, ringPointBottom.getY(), 0).setColor(1f, 1f, 1f, 1f);
            b.addVertex(matrix, ringPointTop.getX() - 1f, ringPointTop.getY(), 0).setColor(1f, 1f, 1f, 1f);
            b.addVertex(matrix, ringPointTop.getX() - (1 - Math.min(1, coef * 1.5f)), ringPointTop.getY(), 0).setColor(1f, 1f, 1f, Math.min(1, coef * 1.5f));
            b.addVertex(matrix, ringPointBottom.getX() - (1 - Math.min(1, coef * 1.5f)), ringPointBottom.getY(), 0).setColor(1f, 1f, 1f, Math.min(1, coef * 1.5f));

            // closer to center
            b.addVertex(matrix, ringPointBottom.getX(), ringPointBottom.getY(), 0).setColor(1f, 1f, 1f, 1f);
            b.addVertex(matrix, ringPointTop.getX(), ringPointTop.getY(), 0).setColor(1f, 1f, 1f, 1f);

            // outshining
            var ringPointBottomExt = new Vector2f(ringPointBottom.getX() * length, (float) (ringPointBottom.getY() + (ringPointBottom.getY() - y) * (coef * 1.5f - 0.5f)));
            var ringPointTopExt = new Vector2f(ringPointTop.getX() * length, (float) (ringPointTop.getY() + (ringPointTop.getY() - y) * (coef * 1.5f - 0.5f)));
            b.addVertex(matrix, ringPointTopExt.getX(), ringPointTopExt.getY(), 0).setColor(1f, 1f, 1f, 0f);
            b.addVertex(matrix, ringPointBottomExt.getX(), ringPointBottomExt.getY(), 0).setColor(1f, 1f, 1f, 0f);
            });
            stack.popPose();
        }
        stack.popPose();
    }

    public static class RenderState extends BlockEntityRenderState {
        protected RingsAbstractBE be;
        protected float partialTick;
    }
}
