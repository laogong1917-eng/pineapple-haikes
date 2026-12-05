package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.rpg.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.rpg.RpgStyle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;

//camp chest: deposit items from the backpack, withdraw them later
public class WndCampChest extends Window {

	private static final int WIDTH = 200;
	private static final int BTN_H = 16;
	private static final int GAP = 2;

	public WndCampChest() {
		super();

		ColorBlock bg = new ColorBlock( WIDTH - 8, 10, RpgStyle.BG );
		bg.x = 4;
		bg.y = 4;
		add( bg );

		int y = 8;

		RenderedTextBlock title = PixelScene.renderTextBlock( "营地仓库", 9 );
		title.hardlight( RpgStyle.TITLE );
		title.setPos( (WIDTH - title.width()) / 2f, y );
		add( title );
		y = (int)(title.bottom() + 4*GAP);

		if (QuestLog.stash().isEmpty()) {
			RenderedTextBlock empty = PixelScene.renderTextBlock( "仓库空空如也。", 6 );
			empty.hardlight( RpgStyle.TEXT_FAINT );
			empty.setPos( 4, y );
			add( empty );
			y = (int)(empty.bottom() + 3*GAP);
		} else {
			for (final Item item : new java.util.ArrayList<>( QuestLog.stash() )) {
				RedButton take = new RedButton( "取出：" + item.name() + (item.quantity() > 1 ? " x" + item.quantity() : "") ) {
					@Override
					protected void onClick() {
						super.onClick();
						QuestLog.stash().remove( item );
						if (!item.collect()) {
							Dungeon.level.drop( item, Dungeon.hero.pos );
						}
						hide();
						GameScene.show( new WndCampChest() );
					}
				};
				take.setRect( 4, y, WIDTH - 8, BTN_H );
				add( take );
				y = (int)(take.bottom() + GAP);
			}
		}

		RedButton deposit = new RedButton( "存入物品" ) {
			@Override
			protected void onClick() {
				super.onClick();
				hide();
				GameScene.show( new WndBag( Dungeon.hero.belongings.backpack, new WndBag.ItemSelector() {
					@Override
					public String textPrompt() {
						return "选择要存入仓库的物品";
					}

					@Override
					public boolean itemSelectable( Item item ) {
						return true;
					}

					@Override
					public void onSelect( Item item ) {
						if (item == null) return;
						item.detachAll( Dungeon.hero.belongings.backpack );
						QuestLog.stash().add( item );
						GameScene.show( new WndCampChest() );
					}
				} ) );
			}
		};
		deposit.setRect( 4, y + 2*GAP, WIDTH - 8, BTN_H );
		add( deposit );
		y = (int)(deposit.bottom() + 2*GAP);

		RedButton close = new RedButton( "离开" ) {
			@Override
			protected void onClick() {
				super.onClick();
				hide();
			}
		};
		close.setRect( 4, y, WIDTH - 8, BTN_H );
		add( close );
		y = (int)(close.bottom() + 3*GAP);

		bg.size( WIDTH - 8, y - 4 );

		resize( WIDTH, y + 4 );
	}
}
