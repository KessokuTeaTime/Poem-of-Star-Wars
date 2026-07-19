package band.kessokuteatime.poemofstarwars.mixin;

import band.kessokuteatime.poemofstarwars.client.CrawlLine;
import band.kessokuteatime.poemofstarwars.client.CrawlRenderState;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WinScreen.class)
public abstract class WinScreenMixin {
	@Shadow
	private float scroll;
	@Shadow
	@Final
	private float unmodifiedScrollSpeed;
	@Shadow
	private List<FormattedCharSequence> lines;
	@Shadow
	private IntSet centeredLines;

	@Unique
	private List<CrawlLine> poemOfStarWars$crawlLines;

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

	@Inject(
			method = "extractRenderState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/components/LogoRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V",
					shift = At.Shift.AFTER
			),
			cancellable = true
	)
	private void poemOfStarWars$submitCrawl(
			GuiGraphicsExtractor graphics,
			int mouseX,
			int mouseY,
			float partialTick,
			CallbackInfo callback
	) {
		graphics.pose().popMatrix();
		Screen screen = (Screen) (Object) this;
		if (this.poemOfStarWars$crawlLines == null) {
			List<CrawlLine> cachedLines = new ArrayList<>(this.lines.size());
			for (int index = 0; index < this.lines.size(); index++) {
				FormattedCharSequence text = this.lines.get(index);
				cachedLines.add(new CrawlLine(
						text,
						Minecraft.getInstance().font.width(text),
						this.centeredLines.contains(index)
				));
			}
			this.poemOfStarWars$crawlLines = List.copyOf(cachedLines);
		}

		float lastLineY = screen.height + 150.0F + (this.lines.size() - 1) * 12.0F;
		float maximumScroll = lastLineY - (screen.height / 2.0F - 6.0F);
		float effectiveScroll = Math.min(this.scroll, maximumScroll);
		float firstLineY = screen.height + 150.0F - effectiveScroll;
		((GuiGraphicsExtractorAccessor) graphics).poemOfStarWars$getRenderState()
				.addPicturesInPictureState(new CrawlRenderState(
						this.poemOfStarWars$crawlLines,
						firstLineY,
						screen.width,
						screen.height,
						null
				));
		callback.cancel();
	}
}
