package band.kessokuteatime.poemofstarwars.fabric;

import band.kessokuteatime.poemofstarwars.client.CrawlRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;

public final class PoemOfStarWarsFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PictureInPictureRendererRegistry.register(context ->
				new CrawlRenderer(context.minecraft().renderBuffers().bufferSource()));
	}
}
