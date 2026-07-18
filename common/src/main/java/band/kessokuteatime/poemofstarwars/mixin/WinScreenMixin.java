package band.kessokuteatime.poemofstarwars.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WinScreen.class)
public abstract class WinScreenMixin {
	@Unique
	private static final float CAMERA_DEPTH = 300.0F;
	@Unique
	private static final float FURTHEST_DEPTH = 1080.0F;
	@Unique
	private static final float HORIZON_HEIGHT = 0.15F;
	@Unique
	private static final float MAXIMUM_WIDTH_SCALE = 1.3F;
	@Unique
	private static final float VERTICAL_RANGE =
			(1.0F - HORIZON_HEIGHT) * FURTHEST_DEPTH / CAMERA_DEPTH;

	@Shadow
	private float scroll;
	@Shadow
	@Final
	private float unmodifiedScrollSpeed;

	@Redirect(
			method = "extractRenderState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/components/LogoRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V"
			)
	)
	private void poemOfStarWars$renderStaticLogo(
			LogoRenderer logoRenderer,
			GuiGraphicsExtractor graphics,
			int width,
			float originalOpacity,
			int originalY
	) {
		float elapsedTicks = scroll / unmodifiedScrollSpeed;
		float opacity = Mth.clamp(
				Math.min(elapsedTicks * 0.02F, 1.0F - (elapsedTicks - 100.0F) * 0.02F),
				0.0F,
				1.0F
		);
		float scale = 1.5F * Math.max(0.0F, 1.0F - elapsedTicks * 0.004F);
		if (opacity <= 0.0F || scale <= 0.0F) {
			return;
		}

		int height = graphics.guiHeight();
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translateLocal(0.0F, scroll);
		pose.translate(width / 2.0F, height / 2.0F);
		pose.scale(scale, scale);
		pose.translate(-width / 2.0F, -height / 2.0F);
		logoRenderer.extractRenderState(graphics, width, opacity, height / 2 - 16);
		pose.popMatrix();
	}

	@Redirect(
			method = "extractRenderState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;centeredText(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)V"
			)
	)
	private void poemOfStarWars$drawCenteredText(
			GuiGraphicsExtractor graphics,
			Font font,
			FormattedCharSequence text,
			int x,
			int y,
			int color
	) {
		poemOfStarWars$drawPerspectiveText(graphics, font, text, x, y, color, true);
	}

	@Redirect(
			method = "extractRenderState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)V"
			)
	)
	private void poemOfStarWars$drawText(
			GuiGraphicsExtractor graphics,
			Font font,
			FormattedCharSequence text,
			int x,
			int y,
			int color
	) {
		poemOfStarWars$drawPerspectiveText(graphics, font, text, x, y, color, false);
	}

	@Unique
	private void poemOfStarWars$drawPerspectiveText(
			GuiGraphicsExtractor graphics,
			Font font,
			FormattedCharSequence text,
			int x,
			int y,
			int color,
			boolean centered
	) {
		Matrix3x2fStack pose = graphics.pose();
		float screenY = pose.m01() * x + pose.m11() * y + pose.m21();
		float normalizedY = Mth.clamp(screenY / graphics.guiHeight(), 0.0F, 1.0F);
		float distanceFromBottom = 1.0F - normalizedY;
		float depth = Mth.lerp(distanceFromBottom, CAMERA_DEPTH, FURTHEST_DEPTH);
		float perspective = CAMERA_DEPTH / depth;
		float projectedY = graphics.guiHeight()
				* (1.0F - distanceFromBottom * VERTICAL_RANGE * perspective);
		float widthScale = MAXIMUM_WIDTH_SCALE * perspective;
		float heightScale = VERTICAL_RANGE * perspective * perspective;
		float fade = Math.min(1.0F, 2.0F * normalizedY);
		fade *= fade;

		int alpha = Math.round((color >>> 24) * fade);
		if (alpha == 0) {
			return;
		}

		int fadedColor = (color & 0x00FFFFFF) | (alpha << 24);
		float centerX = graphics.guiWidth() / 2.0F;
		pose.pushMatrix();
		pose.translateLocal(0.0F, projectedY - screenY);
		pose.translate(centerX, y);
		pose.scale(widthScale, heightScale);
		pose.translate(-centerX, -y);
		if (centered) {
			graphics.centeredText(font, text, x, y, fadedColor);
		} else {
			graphics.text(font, text, x, y, fadedColor);
		}
		pose.popMatrix();
	}
}
