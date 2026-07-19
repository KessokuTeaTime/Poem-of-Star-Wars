package band.kessokuteatime.poemofstarwars.neoforge;

import band.kessokuteatime.poemofstarwars.PoemOfStarWars;
import band.kessokuteatime.poemofstarwars.client.CrawlRenderState;
import band.kessokuteatime.poemofstarwars.client.CrawlRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

@Mod(value = PoemOfStarWars.ID, dist = Dist.CLIENT)
public final class PoemOfStarWarsNeoForge {
	public PoemOfStarWarsNeoForge(IEventBus modBus) {
		modBus.addListener(PoemOfStarWarsNeoForge::registerRenderers);
	}

	private static void registerRenderers(RegisterPictureInPictureRenderersEvent event) {
		event.register(CrawlRenderState.class, CrawlRenderer::new);
	}
}
