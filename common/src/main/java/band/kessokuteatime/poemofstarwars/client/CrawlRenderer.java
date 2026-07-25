package band.kessokuteatime.poemofstarwars.client;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;

public final class CrawlRenderer extends PictureInPictureRenderer<CrawlRenderState> {
	private static final float FIELD_OF_VIEW = 55.0F;
	private static final float NEAR_DEPTH_FACTOR = 0.8F;
	private static final float FAR_DEPTH_FACTOR = 2.8F;
	private static final float NEAR_SCREEN_Y = 0.95F;
	private static final float FAR_SCREEN_Y = 0.15F;
	private static final float NEAR_WIDTH_SCALE = 1.3F;
	private static final float LINE_HEIGHT = 12.0F;

	private final Projection projection = new Projection();
	private final ProjectionMatrixBuffer projectionMatrixBuffer =
			new ProjectionMatrixBuffer("Poem of Star Wars crawl");

	public CrawlRenderer(MultiBufferSource.BufferSource bufferSource) {
		super(bufferSource);
	}

	@Override
	public Class<CrawlRenderState> getRenderStateClass() {
		return CrawlRenderState.class;
	}

	@Override
	protected void renderToTexture(CrawlRenderState state, PoseStack ignoredPose) {
		int guiScale = Minecraft.getInstance().getWindow().getGuiScale();
		float viewportHeight = state.viewportHeight();
		float textureWidth = state.viewportWidth() * guiScale;
		float textureHeight = viewportHeight * guiScale;
		float nearDepth = viewportHeight * NEAR_DEPTH_FACTOR;
		float farDepth = viewportHeight * FAR_DEPTH_FACTOR;
		float tangent = (float) Math.tan(Math.toRadians(FIELD_OF_VIEW * 0.5F));
		float nearY = normalizedDeviceY(NEAR_SCREEN_Y) * nearDepth * tangent;
		float farY = normalizedDeviceY(FAR_SCREEN_Y) * farDepth * tangent;
		float deltaY = farY - nearY;
		float deltaDepth = farDepth - nearDepth;
		float planeLength = Mth.sqrt(deltaY * deltaY + deltaDepth * deltaDepth);
		float planeAngle = (float) Math.toDegrees(Math.atan2(deltaDepth, -deltaY));
		float planeScale = planeLength / viewportHeight;
		float widthScale = NEAR_WIDTH_SCALE * 2.0F * nearDepth * tangent / viewportHeight;

		this.projection.setupPerspective(
				0.05F * guiScale,
				(farDepth + viewportHeight) * guiScale,
				FIELD_OF_VIEW,
				textureWidth,
				textureHeight
		);
		RenderSystem.setProjectionMatrix(
				this.projectionMatrixBuffer.getBuffer(this.projection),
				ProjectionType.PERSPECTIVE
		);

		PoseStack crawlPose = new PoseStack();
		crawlPose.scale(guiScale, guiScale, guiScale);
		crawlPose.translate(0.0F, nearY, -nearDepth);
		crawlPose.mulPose(Axis.XP.rotationDegrees(planeAngle));
		crawlPose.scale(widthScale, planeScale, 1.0F);

		for (int index = 0; index < state.lines().size(); index++) {
			float rawScreenY = state.firstLineY() + index * LINE_HEIGHT;
			if (rawScreenY + 20.0F <= 0.0F || rawScreenY >= viewportHeight) {
				continue;
			}
			float screenY = index == state.lines().size() - 1
					? Math.max(rawScreenY, viewportHeight * 0.5F - 6.0F)
					: rawScreenY;

			CrawlLine line = state.lines().get(index);
			float x = line.centered() ? -line.width() * 0.5F : -128.0F;
			float fade = Mth.clamp(2.0F * screenY / viewportHeight, 0.0F, 1.0F);
			int alpha = Math.round(255.0F * fade * fade);
			if (alpha == 0) {
				continue;
			}

			Minecraft.getInstance().font.drawInBatch(
					line.text(),
					x,
					screenY - viewportHeight,
					alpha << 24 | 0xFFFFFF,
					true,
					crawlPose.last().pose(),
					this.bufferSource,
					Font.DisplayMode.NORMAL,
					0,
					LightCoordsUtil.FULL_BRIGHT
			);
		}
		this.bufferSource.endBatch();
	}

	private static float normalizedDeviceY(float screenY) {
		return 1.0F - 2.0F * screenY;
	}

	@Override
	protected String getTextureLabel() {
		return "Poem of Star Wars crawl";
	}

	@Override
	public void close() {
		super.close();
		this.projectionMatrixBuffer.close();
	}
}
