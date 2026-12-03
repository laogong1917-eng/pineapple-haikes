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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

//Hextech runes replace class talents while the hextech dungeon challenge is active.
//They are offered when spending rune points and apply a permanent bonus to the hero.
public enum HextechRune {

	//common
	VITALITY( RuneRarity.COMMON, 40 ),
	PRECISION( RuneRarity.COMMON, 40 ),
	AGILITY( RuneRarity.COMMON, 40 ),

	//uncommon
	CARAPACE( RuneRarity.UNCOMMON, 26 ),
	MIGHT( RuneRarity.UNCOMMON, 26 ),

	//rare
	HUNTER( RuneRarity.RARE, 14 ),
	SHADOWSTEP( RuneRarity.RARE, 14 ),

	//epic
	TITAN( RuneRarity.EPIC, 6 ),

	//legendary
	IMMORTAL( RuneRarity.LEGENDARY, 2 );

	public final RuneRarity rarity;
	public final float weight;

	HextechRune( RuneRarity rarity, float weight ) {
		this.rarity = rarity;
		this.weight = weight;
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

	//rolls distinct runes the hero doesn't own yet, weighted by rarity
	public static ArrayList<HextechRune> rollOffers( Hero hero, int count ) {
		ArrayList<HextechRune> pool = new ArrayList<>();
		for (HextechRune rune : values()) {
			if (hero == null || !hero.runes.contains( rune )) {
				pool.add( rune );
			}
		}

		ArrayList<HextechRune> offers = new ArrayList<>();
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

		return offers;
	}
}
