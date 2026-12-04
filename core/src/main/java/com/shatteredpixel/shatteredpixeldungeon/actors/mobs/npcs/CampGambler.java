package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

//camp gambler: pay gold, get a random item
public class CampGambler extends NPC {

	public static final int COST = 100;

	{
		spriteClass = ShopkeeperSprite.class;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		if (sprite != null) sprite.hardlight( 0xFFC46B );
	}

	@Override
	public String name() {
		return "赌徒";
	}

	@Override
	public String description() {
		return "「一百金币一次，童叟无欺——敢不敢赌一把？」";
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean reset() {
		return true;
	}

	public static Item roll() {
		float r = Random.Float();
		if (r < 0.40f) {
			Gold g = new Gold();
			g.quantity( Random.IntRange( 20, 50 ) );
			return g;
		} else if (r < 0.60f) {
			return new PotionOfHealing();
		} else if (r < 0.75f) {
			return new Pasty();
		} else if (r < 0.85f) {
			return new ScrollOfIdentify();
		} else if (r < 0.95f) {
			return new ScrollOfUpgrade();
		} else {
			return new PotionOfExperience();
		}
	}

	public static Item pull() {
		if (Dungeon.hero == null || Dungeon.gold < COST) return null;
		Dungeon.gold -= COST;

		Item item = roll();
		if (item instanceof Gold) {
			((Gold) item).doPickUp( Dungeon.hero, Dungeon.hero.pos );
		} else {
			item.identify( false );
			if (!item.collect()) {
				Dungeon.level.drop( item, Dungeon.hero.pos );
			}
		}
		GLog.i( "赌徒抽出了：" + item.name() + "。" );
		return item;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( "赌徒",
						"「一百金币一次，抽到什么算什么。」\n\n要抽一次吗？",
						"抽一次（" + COST + " 金币）", "算了" ) {
					@Override
					protected void onSelect( int index ) {
						super.onSelect( index );
						if (index == 0 && pull() == null) {
							GLog.w( "你身上的金币不够。" );
						}
					}
				} );
			}
		} );
		return true;
	}
}
