package dev.kitemsize;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Menu opened with K: pick any item and set how big it looks when dropped on the ground. */
public class ItemSizeScreen extends Screen {
	private static final int CELL = 20;
	private static final int PANEL_W = 150;

	private static final int COLOR_TEXT = 0xFFFFFFFF;
	private static final int COLOR_DIM = 0xFFAAAAAA;
	private static final int COLOR_CELL = 0x90000000;
	private static final int COLOR_HOVER = 0x80FFFFFF;
	private static final int COLOR_CUSTOM = 0xB0FF9900;
	private static final int COLOR_SELECTED = 0xFF55FF55;

	private final List<ItemStack> allStacks = new ArrayList<>();
	private final List<String> searchKeys = new ArrayList<>();
	private final List<ItemStack> filtered = new ArrayList<>();

	private String query = "";
	private ItemStack selected = ItemStack.EMPTY;
	private int scrollRows = 0;

	private int gridX;
	private int gridY;
	private int cols;
	private int rows;

	private EditBox searchBox;
	private SizeSlider slider;
	private Button resetButton;

	public ItemSizeScreen() {
		super(Component.translatable("kitemsize.title"));

		for (Item item : BuiltInRegistries.ITEM) {
			if (item == Items.AIR) {
				continue;
			}

			ItemStack stack = new ItemStack(item);
			allStacks.add(stack);

			String id = BuiltInRegistries.ITEM.getKey(item).toString();
			searchKeys.add((stack.getHoverName().getString() + " " + id).toLowerCase(Locale.ROOT));
		}

		applyFilter("");
	}

	@Override
	protected void init() {
		int panelX = this.width - PANEL_W - 10;
		int gridW = panelX - 30;

		this.gridX = 10;
		this.gridY = 52;
		this.cols = Math.max(1, gridW / CELL);
		this.rows = Math.max(1, (this.height - this.gridY - 12) / CELL);

		this.searchBox = new EditBox(this.font, this.gridX, 26, this.cols * CELL, 18,
				Component.translatable("kitemsize.search"));
		this.searchBox.setHint(Component.translatable("kitemsize.search.hint"));
		this.searchBox.setValue(this.query);
		this.searchBox.setResponder(this::applyFilter);
		this.addRenderableWidget(this.searchBox);
		this.setInitialFocus(this.searchBox);

		this.slider = this.addRenderableWidget(new SizeSlider(panelX, 100, PANEL_W, 20));

		this.resetButton = this.addRenderableWidget(Button.builder(Component.translatable("kitemsize.reset"), b -> {
			if (!this.selected.isEmpty()) {
				ItemSizeConfig.setScale(this.selected.getItem(), 1.0f);
				this.slider.syncFromItem();
			}
		}).pos(panelX, 126).size(PANEL_W, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("kitemsize.reset_all"), b -> {
			ItemSizeConfig.resetAll();
			this.slider.syncFromItem();
		}).pos(panelX, 150).size(PANEL_W, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("kitemsize.done"), b -> this.onClose())
				.pos(panelX, this.height - 30).size(PANEL_W, 20).build());

		this.clampScroll();
		this.slider.syncFromItem();
		this.resetButton.active = !this.selected.isEmpty();
	}

	private void applyFilter(String text) {
		this.query = text;
		String needle = text.trim().toLowerCase(Locale.ROOT);

		this.filtered.clear();

		for (int i = 0; i < this.allStacks.size(); i++) {
			if (needle.isEmpty() || this.searchKeys.get(i).contains(needle)) {
				this.filtered.add(this.allStacks.get(i));
			}
		}

		this.scrollRows = 0;
	}

	private int totalRows() {
		return (this.filtered.size() + this.cols - 1) / this.cols;
	}

	private void clampScroll() {
		int max = Math.max(0, totalRows() - this.rows);
		this.scrollRows = Math.max(0, Math.min(max, this.scrollRows));
	}

	private int indexAt(double mx, double my) {
		if (mx < this.gridX || my < this.gridY || mx >= this.gridX + this.cols * CELL
				|| my >= this.gridY + this.rows * CELL) {
			return -1;
		}

		int col = (int) ((mx - this.gridX) / CELL);
		int row = (int) ((my - this.gridY) / CELL);
		int idx = (this.scrollRows + row) * this.cols + col;

		return idx < this.filtered.size() ? idx : -1;
	}

	private void select(ItemStack stack) {
		this.selected = stack;
		this.slider.syncFromItem();
		this.resetButton.active = !stack.isEmpty();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}

		int idx = indexAt(event.x(), event.y());

		if (idx >= 0) {
			select(this.filtered.get(idx));
			return true;
		}

		return false;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (mouseX >= this.gridX && mouseX < this.gridX + this.cols * CELL + 8 && mouseY >= this.gridY
				&& mouseY < this.gridY + this.rows * CELL) {
			this.scrollRows -= (int) Math.signum(scrollY);
			clampScroll();
			return true;
		}

		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.drawCenteredString(this.font, this.title, this.width / 2, 10, COLOR_TEXT);

		// ----- item grid -----
		int hovered = indexAt(mouseX, mouseY);

		for (int r = 0; r < this.rows; r++) {
			for (int c = 0; c < this.cols; c++) {
				int idx = (this.scrollRows + r) * this.cols + c;

				if (idx >= this.filtered.size()) {
					break;
				}

				ItemStack stack = this.filtered.get(idx);
				int cx = this.gridX + c * CELL;
				int cy = this.gridY + r * CELL;

				boolean custom = ItemSizeConfig.getScale(stack.getItem()) != 1.0f;
				boolean isSelected = !this.selected.isEmpty() && this.selected.getItem() == stack.getItem();

				g.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, custom ? COLOR_CUSTOM : COLOR_CELL);

				if (isSelected) {
					g.fill(cx, cy, cx + CELL - 1, cy + 1, COLOR_SELECTED);
					g.fill(cx, cy + CELL - 2, cx + CELL - 1, cy + CELL - 1, COLOR_SELECTED);
					g.fill(cx, cy, cx + 1, cy + CELL - 1, COLOR_SELECTED);
					g.fill(cx + CELL - 2, cy, cx + CELL - 1, cy + CELL - 1, COLOR_SELECTED);
				}

				if (idx == hovered) {
					g.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, COLOR_HOVER);
				}

				g.renderItem(stack, cx + 1, cy + 1);
			}
		}

		// scrollbar
		int trackX = this.gridX + this.cols * CELL + 2;
		int trackH = this.rows * CELL;
		g.fill(trackX, this.gridY, trackX + 4, this.gridY + trackH, 0x60000000);
		int total = Math.max(1, totalRows());

		if (total > this.rows) {
			int thumbH = Math.max(10, trackH * this.rows / total);
			int maxScroll = total - this.rows;
			int thumbY = this.gridY + (trackH - thumbH) * this.scrollRows / maxScroll;
			g.fill(trackX, thumbY, trackX + 4, thumbY + thumbH, 0xFFCCCCCC);
		}

		// ----- right panel -----
		int panelX = this.width - PANEL_W - 10;
		g.drawString(this.font, Component.translatable("kitemsize.selected"), panelX, 54, COLOR_DIM);

		if (this.selected.isEmpty()) {
			g.drawString(this.font, Component.translatable("kitemsize.none"), panelX, 76, COLOR_DIM);
		} else {
			g.renderItem(this.selected, panelX, 72);
			String name = this.font.plainSubstrByWidth(this.selected.getHoverName().getString(), PANEL_W - 24);
			g.drawString(this.font, name, panelX + 22, 77, COLOR_TEXT);
		}

		g.drawString(this.font, Component.translatable("kitemsize.found", this.filtered.size()), panelX, 180,
				COLOR_DIM);

		int infoY = 196;

		for (FormattedCharSequence line : this.font.split(Component.translatable("kitemsize.info"), PANEL_W)) {
			g.drawString(this.font, line, panelX, infoY, COLOR_DIM, false);
			infoY += this.font.lineHeight + 1;
		}

		// widgets (search box, slider, buttons)
		super.render(g, mouseX, mouseY, delta);

		// tooltip last so it is on top
		if (hovered >= 0) {
			ItemStack stack = this.filtered.get(hovered);
			float s = ItemSizeConfig.getScale(stack.getItem());
			Component tip = stack.getHoverName();

			if (s != 1.0f) {
				tip = tip.copy().append(Component.literal(String.format(Locale.ROOT, "  x%.1f", s)));
			}

			g.setTooltipForNextFrame(this.font, tip, mouseX, mouseY);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		ItemSizeConfig.save();
	}

	/** Slider from x1.0 to x5.0 in 0.1 steps for the selected item. */
	private final class SizeSlider extends AbstractSliderButton {
		SizeSlider(int x, int y, int width, int height) {
			super(x, y, width, height, Component.empty(), 0.0);
		}

		void syncFromItem() {
			if (ItemSizeScreen.this.selected.isEmpty()) {
				this.active = false;
				this.value = 0.0;
			} else {
				this.active = true;
				float s = ItemSizeConfig.getScale(ItemSizeScreen.this.selected.getItem());
				this.value = (s - ItemSizeConfig.MIN) / (ItemSizeConfig.MAX - ItemSizeConfig.MIN);
			}

			updateMessage();
		}

		private float currentScale() {
			return ItemSizeConfig.clamp(
					ItemSizeConfig.MIN + (float) this.value * (ItemSizeConfig.MAX - ItemSizeConfig.MIN));
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.translatable("kitemsize.size",
					String.format(Locale.ROOT, "%.1f", currentScale())));
		}

		@Override
		protected void applyValue() {
			if (ItemSizeScreen.this.selected.isEmpty()) {
				return;
			}

			float s = currentScale();
			ItemSizeConfig.setScale(ItemSizeScreen.this.selected.getItem(), s);
			this.value = (s - ItemSizeConfig.MIN) / (ItemSizeConfig.MAX - ItemSizeConfig.MIN);
		}
	}
}
