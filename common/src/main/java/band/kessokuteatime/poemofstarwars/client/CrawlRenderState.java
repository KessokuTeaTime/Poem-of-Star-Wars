package band.kessokuteatime.poemofstarwars.client;

import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jspecify.annotations.Nullable;

public record CrawlRenderState(
		List<CrawlLine> lines,
		float firstLineY,
		int viewportWidth,
		int viewportHeight,
		int x0,
		int y0,
		int x1,
		int y1,
		@Nullable ScreenRectangle scissorArea,
		@Nullable ScreenRectangle bounds
) implements PictureInPictureRenderState {
	public CrawlRenderState(
			List<CrawlLine> lines,
			float firstLineY,
			int viewportWidth,
			int viewportHeight,
			@Nullable ScreenRectangle scissorArea
	) {
		this(
				lines,
				firstLineY,
				viewportWidth,
				viewportHeight,
				0,
				0,
				viewportWidth,
				viewportHeight,
				scissorArea,
				PictureInPictureRenderState.getBounds(0, 0, viewportWidth, viewportHeight, scissorArea)
		);
	}

	@Override
	public float scale() {
		return 1.0F;
	}
}
