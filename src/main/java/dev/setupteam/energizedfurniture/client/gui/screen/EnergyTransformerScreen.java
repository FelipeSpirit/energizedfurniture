package dev.setupteam.energizedfurniture.client.gui.screen;

import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.IconButton;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.OnOffSlider;
import com.mrcrayfish.furniture.refurbished.client.util.ScreenHelper;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageTogglePower;

import dev.setupteam.energizedfurniture.inventory.EnergyTransformerMenu;
import dev.setupteam.energizedfurniture.util.Utils;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class EnergyTransformerScreen extends AbstractContainerScreen<EnergyTransformerMenu> {
	private static final Identifier TEXTURE = Utils.id("textures/gui/container/energy_transformer.png");

	protected OnOffSlider slider;

	public EnergyTransformerScreen(EnergyTransformerMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 186);
	}

	@Override
	protected void init() {
		super.init();
		this.slider = this.addRenderableWidget(new OnOffSlider(this.leftPos + this.imageWidth - 22 - 6, this.topPos + 5,
				Utils.translation("gui", "transformer_toggle"), _ -> {
					Network.getPlay().sendToServer(new MessageTogglePower());
				}));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
		this.slider.setEnabled(this.menu.isEnabled());
		super.extractRenderState(extractor, mouseX, mouseY, partialTick);
		this.extractTooltip(extractor, mouseX, mouseY);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(extractor, mouseX, mouseY, partialTick);
		extractor.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth,
				this.imageHeight, 256, 256);

		this.drawFuel(extractor, mouseX, mouseY, this.leftPos + this.menu.fuelPos.x, this.topPos + this.menu.fuelPos.y);
		this.drawStatus(extractor, mouseX, mouseY, this.leftPos + this.menu.statusPos.x,
				this.topPos + this.menu.statusPos.y);
		this.drawFE(extractor, mouseX, mouseY, this.leftPos + this.menu.fePos.x, this.topPos + this.menu.fePos.y);
	}

	private void drawFuel(GuiGraphicsExtractor extractor, int mouseX, int mouseY, int x, int y) {
		int fireS = 14;

		if (this.menu.getEnergy() > 0 && this.menu.getTotalEnergy() > 0) {
			float normalEnergy = this.menu.getEnergy() / (float) this.menu.getTotalEnergy();
			int v = (int) Math.ceil(14 * normalEnergy);
			extractor.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + fireS - v, 176, fireS - v, fireS, v, 256, 256);

			if (ScreenHelper.isMouseWithinBounds(mouseX, mouseY, x, y, fireS, fireS)) {
				extractor.setTooltipForNextFrame(Utils.translation("gui", "progress", this.menu.getEnergy(),
						Components.GUI_SLASH, this.menu.getTotalEnergy()), mouseX, mouseY);
			}
		}
	}

	

	private void drawFE(GuiGraphicsExtractor extractor, int mouseX, int mouseY, int x, int y) {
		int feW = 14;
		int feH = 56;
		int maxFE = this.menu.getFECapacity();
		int currentFE = this.menu.getFE();

		int v = (int) Math.ceil(feH * Math.min(1.0, currentFE / (double) maxFE));

		extractor.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 1, y + feH - v, 176, 14 + feH - v, feW, v, 256, 256);

		if (ScreenHelper.isMouseWithinBounds(mouseX, mouseY, x, y, 14, 60)) {
			extractor.setTooltipForNextFrame(Utils.translation("gui", "progress", this.menu.getFE(),
					Components.GUI_SLASH, this.menu.getFECapacity()), mouseX, mouseY);
		}
	}
	
	private void drawStatus(GuiGraphicsExtractor extractor, int mouseX, int mouseY, int x, int y) {
		Status status = this.getStatus();
		extractor.blit(RenderPipelines.GUI_TEXTURED, IconButton.ICON_TEXTURES, x, y, status.iconU, status.iconV, 10, 10,
				64, 64);
		extractor.blit(RenderPipelines.GUI_TEXTURED, IconButton.ICON_TEXTURES, x, y + 17, 0, 10, 10, 10, 64, 64);
		extractor.blit(RenderPipelines.GUI_TEXTURED, IconButton.ICON_TEXTURES, x, y + 17 * 2, 20, 20, 10, 10, 64, 64);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
		int x = this.menu.statusPos.x + 14;
		int y = this.menu.statusPos.y + 1;
		
		super.extractLabels(extractor, mouseX, mouseY);
		
		Status status = this.getStatus();
		extractor.text(this.font, status.label, x, y, status.textColor, true);
		
		Pair<Component, Integer> pair = this.getNodeCount();
		extractor.text(this.font, pair.left(), x, y + 17, pair.right(), true);
		
		EnergyType energyType = this.getEnergyType();
		extractor.text(this.font, energyType.label, x, y + 17 * 2, energyType.textColor, true);
	}

	private Pair<Component, Integer> getNodeCount() {
		int nodeCount = this.menu.getNodeCount();
		int maxNodeCount = Config.SERVER.electricity.maximumNodesInNetwork.get();
		Component label = Utils.translation("gui", "node_count", nodeCount, maxNodeCount);
		int textColour = nodeCount > maxNodeCount ? 0xFFC33636 : 0xFFFFFFFF;
		return Pair.of(label, textColour);
	}

	private Status getStatus() {
		if (this.menu.isOverloaded()) {
			return Status.OVERLOADED;
		} else if (this.menu.isEnabled()) {
			if (this.menu.isPowered()) {
				return Status.ONLINE;
			} else if (this.menu.getEnergy() == 0) {
				return Status.NO_FUEL;
			}
		}
		return Status.OFFLINE;
	}
	
	private EnergyType getEnergyType() {
		return EnergyType.values()[this.menu.getEnergyType()];
	}

	private enum Status {
		ONLINE(0xFF79BB23, 50, 0, Utils.translation("gui", "status.online")),
		OFFLINE(0xFFC33636, 40, 0, Utils.translation("gui", "status.offline")),
		OVERLOADED(0xFFD69F2C, 30, 0, Utils.translation("gui", "status.overloaded")),
		NO_FUEL(0xFFD69F2C, 10, 10, Utils.translation("gui", "status.no_fuel"));

		private final int textColor;
		private final int iconU;
		private final int iconV;
		private final Component label;

		Status(int textColour, int iconU, int iconV, Component label) {
			this.textColor = textColour;
			this.iconU = iconU;
			this.iconV = iconV;
			this.label = label;
		}
	}
	
	private enum EnergyType {
		NONE(0xFFABA79B, Utils.translation("gui", "energy_type.none")),
		FUEL(0xFFDB8E14, Utils.translation("gui", "energy_type.fuel")),
		FE(0xFFA8081A, Utils.translation("gui", "energy_type.fe"));

		private final int textColor;
		private final Component label;

		EnergyType(int textColour, Component label) {
			this.textColor = textColour;
			this.label = label;
		}
	}
}
