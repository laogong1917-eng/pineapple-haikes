/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.hextech;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

//Hextech runes replace class talents while the hextech dungeon challenge is active.
//They are offered when spending rune points and apply a permanent bonus to the hero.
public enum HextechRune {

	//common
	VITALITY( RuneRarity.COMMON, 40, 0 ),
	PRECISION( RuneRarity.COMMON, 40, 1 ),
	AGILITY( RuneRarity.COMMON, 40, 2 ),

	//uncommon
	CARAPACE( RuneRarity.UNCOMMON, 26, 3 ),
	MIGHT( RuneRarity.UNCOMMON, 26, 9 ),

	//rare
	HUNTER( RuneRarity.RARE, 14, 4 ),
	SHADOWSTEP( RuneRarity.RARE, 14, 5 ),

	//epic
	TITAN( RuneRarity.EPIC, 6, 6 ),

	//legendary
	IMMORTAL( RuneRarity.LEGENDARY, 2, 7 );

	public final RuneRarity rarity;
	public final float weight;
	public final int icon;

	HextechRune( RuneRarity rarity, float weight, int icon ) {
		this.rarity = rarity;
		this.weight = weight;
		this.icon = icon;
	}

	public String title() {
		return Messages.get( HextechRune.class, name().toLowerCase( Locale.ENGLISH ) );
	}

	public String desc() {
		return Messages.get( HextechRune.class, name().toLowerCase( Locale.ENGLISH ) + "_desc" );
	}

	//immediate effects; passive bonuses are read from the hero's rune list
	public void apply( Hero hero ) {
		switch (this) {
			case VITALITY:
				hero.HT += 8;
				hero.HP = Math.min( hero.HT, hero.HP + 8 );
				break;
			case TITAN:
				hero.HT += 20;
				hero.HP = Math.min( hero.HT, hero.HP + 20 );
				break;
			case IMMORTAL:
				hero.HT += 30;
				hero.HP = Math.min( hero.HT, hero.HP + 30 );
				break;
			case MIGHT:
				hero.STR++;
				break;
			default:
				break;
		}
	}

	public int accuracyBonus() {
		switch (this) {
			case PRECISION: return 2;
			case HUNTER: return 4;
			default: return 0;
		}
	}

	public int evasionBonus() {
		switch (this) {
			case AGILITY: return 2;
			case SHADOWSTEP: return 4;
			default: return 0;
		}
	}

	public int armorBonus() {
		switch (this) {
			case CARAPACE: return 2;
			case IMMORTAL: return 2;
			default: return 0;
		}
	}

	//rolls distinct runes for a tier, weighted by rarity. The roll is seeded per tier and per
	//number of runes already taken from that tier, so reopening the window shows the same offers.
	public static ArrayList<HextechRune> rollOffers( Hero hero, int tier, int count ) {
		return rollOffers( hero, tier, count, null );
	}

	public static ArrayList<HextechRune> rollOffers( Hero hero, int tier, int count, ArrayList<HextechRune> exclude ) {
		ArrayList<HextechRune> pool = new ArrayList<>();
		for (HextechRune rune : values()) {
			if ((hero == null || !hero.runes.contains( rune ))
					&& (exclude == null || !exclude.contains( rune ))) {
				pool.add( rune );
			}
		}

		long seed = Dungeon.seed * 31L + tier * 7919L
				+ (hero != null ? hero.runePointsSpent[tier] : 0) * 104729L;

		ArrayList<HextechRune> offers = new ArrayList<>();
		Random.pushGenerator( seed );
		try {
			while (offers.size() < count && !pool.isEmpty()) {
				float total = 0;
				for (HextechRune rune : pool) {
					total += rune.weight;
				}

				float roll = Random.Float( total );
				HextechRune picked = pool.get( pool.size() - 1 );
				for (HextechRune rune : pool) {
					roll -= rune.weight;
					if (roll < 0) {
						picked = rune;
						break;
					}
				}

				offers.add( picked );
				pool.remove( picked );
			}
		} finally {
			Random.popGenerator();
		}

		return offers;
	}
}
