package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

//camp blacksmith: polish gear for a level, or roll a new enchantment/glyph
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
		return "营地里打铁的老手，打磨、附魔都会，就是价钱不便宜。";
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

	//---- prices ----

	public static int polishCost( Item item ) {
		return 200 + 150 * Math.max( 0, item.level() );
	}

	public static int enchantCost( Item item ) {
		return 250 + 100 * Math.max( 0, item.level() );
	}

	public static int reforgeCost( Item item ) {
		return 150 + 60 * Math.max( 0, item.level() );
	}

	public static int temperCost( Item item ) {
		return 400 + 200 * Math.max( 0, item.level() );
	}

	//---- services ----

	public static boolean polish( Item item ) {
		if (Dungeon.hero == null || item == null) return false;
		int c = polishCost( item );
		if (Dungeon.gold < c) return false;
		Dungeon.gold -= c;
		item.upgrade();
		GLog.i( "铁匠把 " + item.name() + " 打磨到了 +" + item.level() + "（-" + c + " 金币）。" );
		return true;
	}

	public static boolean enchant( Item item ) {
		if (Dungeon.hero == null || item == null) return false;
		int c = enchantCost( item );
		if (Dungeon.gold < c) return false;

		String result;
		if (item instanceof Weapon) {
			Weapon.Enchantment ench = Weapon.Enchantment.random();
			((Weapon) item).enchant( ench );
			result = ench.name();
		} else if (item instanceof Armor) {
			Armor.Glyph glyph = Armor.Glyph.random();
			((Armor) item).inscribe( glyph );
			result = glyph.name();
		} else {
			return false;
		}

		Dungeon.gold -= c;
		GLog.i( "铁匠给 " + item.name() + " 附上了「" + result + "」（-" + c + " 金币）。" );
		return true;
	}

	public static boolean reforge( Item item ) {
		if (Dungeon.hero == null || item == null) return false;
		int c = reforgeCost( item );
		if (Dungeon.gold < c) return false;

		String result;
		if (item instanceof Weapon && ((Weapon) item).enchantment != null) {
			Weapon.Enchantment ench = Weapon.Enchantment.random();
			((Weapon) item).enchant( ench );
			result = ench.name();
		} else if (item instanceof Armor && ((Armor) item).glyph != null) {
			Armor.Glyph glyph = Armor.Glyph.random();
			((Armor) item).inscribe( glyph );
			result = glyph.name();
		} else {
			return false;
		}

		Dungeon.gold -= c;
		GLog.i( "铁匠重铸了 " + item.name() + "，现在是「" + result + "」（-" + c + " 金币）。" );
		return true;
	}

	public static boolean temper( Item item ) {
		if (Dungeon.hero == null || item == null) return false;
		int c = temperCost( item );
		if (Dungeon.gold < c) return false;

		String result;
		if (item instanceof Weapon) {
			Weapon.Augment aug = com.watabou.utils.Random.Int( 2 ) == 0 ? Weapon.Augment.SPEED : Weapon.Augment.DAMAGE;
			((Weapon) item).augment = aug;
			result = aug == Weapon.Augment.SPEED ? "迅捷" : "沉重";
		} else if (item instanceof Armor) {
			Armor.Augment aug = com.watabou.utils.Random.Int( 2 ) == 0 ? Armor.Augment.EVASION : Armor.Augment.DEFENSE;
			((Armor) item).augment = aug;
			result = aug == Armor.Augment.EVASION ? "轻盈" : "厚重";
		} else {
			return false;
		}

		Dungeon.gold -= c;
		GLog.i( "铁匠给 " + item.name() + " 淬火，获得「" + result + "」（-" + c + " 金币）。" );
		return true;
	}

	//---- ui ----

	private static void showService( final Item item ) {
		final boolean weapon = item instanceof Weapon;
		final int polish = polishCost( item ), enchant = enchantCost( item ),
				reforge = reforgeCost( item ), temper = temperCost( item );

		GameScene.show( new WndOptions( "铁匠",
				weapon ? "「这把家伙，要打磨还是附魔？」" : "「这身甲，要打磨还是刻印？」",
				"打磨 +1（" + polish + " 金币）",
				(weapon ? "附魔（随机，" : "刻印（随机，") + enchant + " 金币）",
				"重铸（保留等级，换" + (weapon ? "附魔" : "铭文") + "，" + reforge + " 金币）",
				"淬火（随机" + (weapon ? "迅捷/沉重" : "轻盈/厚重") + "，" + temper + " 金币）",
				"离开" ) {
			@Override
			protected void onSelect( int index ) {
				super.onSelect( index );
				boolean ok = true;
				if (index == 0) {
					ok = polish( item );
				} else if (index == 1) {
					ok = enchant( item );
				} else if (index == 2) {
					ok = reforge( item );
				} else if (index == 3) {
					ok = temper( item );
				}
				if (index < 4 && !ok) {
					GLog.w( "你身上的金币不够。" );
				}
			}
		} );
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;

		final Item weapon = Dungeon.hero.belongings.weapon();
		final Item armor = Dungeon.hero.belongings.armor();

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				if (weapon != null && armor != null) {
					GameScene.show( new WndOptions( "铁匠",
							"「要处理哪件？」",
							weapon.name() + "（+" + weapon.level() + "）",
							armor.name() + "（+" + armor.level() + "）",
							"离开" ) {
						@Override
						protected void onSelect( int index ) {
							super.onSelect( index );
							if (index == 0) showService( weapon );
							else if (index == 1) showService( armor );
						}
					} );
				} else if (weapon != null) {
					showService( weapon );
				} else if (armor != null) {
					showService( armor );
				} else {
					GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage(
							new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(
									com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.SOMETHING ),
							"铁匠", "「空手来的？先弄件家伙再说吧。」" ) );
				}
			}
		} );
		return true;
	}
}
