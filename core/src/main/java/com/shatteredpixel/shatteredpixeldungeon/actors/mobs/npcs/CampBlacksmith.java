package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

//camp blacksmith: pay gold to upgrade a worn piece of gear
public class CampBlacksmith extends NPC {

	{
		spriteClass = BlacksmithSprite.class;
	}

	@Override
	public String name() {
		return "铁匠";
	}

	@Override
	public String description() {
		return "营地里打铁的老手，出得起钱他就肯给装备加把劲。";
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

	public static int cost( Item item ) {
		return 200 + 150 * Math.max( 0, item.level() );
	}

	public static boolean upgrade( Item item ) {
		if (Dungeon.hero == null || item == null) return false;
		int c = cost( item );
		if (Dungeon.gold < c) return false;
		Dungeon.gold -= c;
		item.upgrade();
		GLog.i( "铁匠把你的 " + item.name() + " 强化了（-" + c + " 金币）。" );
		return true;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;

		final Item weapon = Dungeon.hero.belongings.weapon();
		final Item armor = Dungeon.hero.belongings.armor();

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				String w = weapon == null ? null
						: "强化武器（" + weapon.name() + "，费用 " + cost( weapon ) + "）";
				String a = armor == null ? null
						: "强化护甲（" + armor.name() + "，费用 " + cost( armor ) + "）";

				java.util.ArrayList<String> options = new java.util.ArrayList<>();
				if (w != null) options.add( w );
				if (a != null) options.add( a );
				options.add( "离开" );

				GameScene.show( new WndOptions( "铁匠",
						"「拿钱来，我给它加点火候。」",
						options.toArray( new String[0] ) ) {
					@Override
					protected void onSelect( int index ) {
						super.onSelect( index );
						Item target = null;
						if (weapon != null && index == 0) target = weapon;
						else if (armor != null && index == (weapon != null ? 1 : 0)) target = armor;
						if (target != null && !upgrade( target )) {
							GLog.w( "你身上的金币不够。" );
						}
					}
				} );
			}
		} );
		return true;
	}
}
