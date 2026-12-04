package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

//camp innkeeper: pay gold to fully heal
public class CampInnkeeper extends NPC {

	//price scales with the hero's level

	{
		spriteClass = ShopkeeperSprite.class;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		if (sprite != null) sprite.hardlight( 0x9CFF9C );
	}

	@Override
	public String name() {
		return "旅店老板";
	}

	@Override
	public String description() {
		return "营地里唯一一张床的主人，收点小钱就让你睡一觉。";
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

	public static int cost() {
		int lvl = Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
		return 40 + 15 * lvl;
	}

	public static boolean rest() {
		if (Dungeon.hero == null) return false;
		int c = cost();
		if (Dungeon.gold < c) return false;
		Dungeon.gold -= c;
		Dungeon.hero.HP = Dungeon.hero.HT;
		GLog.i( "你睡了一觉，恢复如初（-" + c + " 金币）。" );
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( "旅店老板",
						"「睡一觉吧，醒来就精神了。」\n\n花费 " + cost() + " 金币，回满生命。",
						"住下", "算了" ) {
					@Override
					protected void onSelect( int index ) {
						super.onSelect( index );
						if (index == 0) {
							if (!rest()) {
								GLog.w( "你身上的金币不够。" );
							}
						}
					}
				} );
			}
		} );
		return true;
	}
}
