package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

//maps a weapon to the swing animation it uses
public class WeaponStyles {

	public static SwingStyle of( SwingStyle previous ) {
		return previous;
	}

	public static SwingStyle of( Char attacker ) {
		if (attacker instanceof Hero) {
			return of( ((Hero) attacker).belongings.attackingWeapon() );
		}
		return SwingStyle.FIST;
	}

	public static SwingStyle of( Item weapon ) {
		if (weapon == null) return SwingStyle.FIST;

		switch (weapon.getClass().getSimpleName()) {
			case "Dagger":
			case "Dirk":
			case "AssassinsBlade":
			case "Rapier":
			case "Sai":
				return SwingStyle.RAPID;
			case "Spear":
			case "Glaive":
			case "WarScythe":
				return SwingStyle.THRUST;
			case "Whip":
				return SwingStyle.HORIZONTAL;
			case "WarHammer":
			case "Maul":
			case "Greataxe":
			case "BattleAxe":
			case "Mace":
			case "Flail":
			case "HandAxe":
			case "Greatshield":
			case "RoundShield":
				return SwingStyle.SMASH;
			case "Quarterstaff":
			case "Gloves":
			case "Gauntlet":
			case "Cudgel":
				return SwingStyle.RISING;
			case "Greatsword":
			case "Sickle":
				return SwingStyle.SPIN;
			default:
				return SwingStyle.HORIZONTAL;
		}
	}
}
