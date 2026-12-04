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

package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//chapter 1 of the rpg layer: a small chain of quests handed out by the quest board
public class QuestLog {

	private static final ArrayList<Quest> quests = new ArrayList<>();
	private static boolean initialized = false;
	private static int boardDepth = -1;

	public static ArrayList<Quest> quests() {
		init();
		return quests;
	}

	public static void init() {
		if (initialized) return;
		initialized = true;
		quests.clear();

		Quest q1 = new Quest( "ch1_q1", "清剿地牢", "击杀 8 只怪物，清理第一层的威胁。",
				Quest.Type.KILL, "*", 8, 120 );
		Quest q2 = new Quest( "ch1_q2", "储备金币", "累计拾取 40 金币，为远征做准备。",
				Quest.Type.COLLECT, "Gold", 40, 150 );
		Quest q3 = new Quest( "ch1_q3", "深入第五层", "抵达地牢第 5 层，找到第一章的 Boss。",
				Quest.Type.REACH, "5", 1, 300 );

		q1.state = Quest.State.ACTIVE;

		quests.add( q1 );
		quests.add( q2 );
		quests.add( q3 );
	}

	public static Quest byId( String id ) {
		init();
		for (Quest q : quests) {
			if (q.id.equals( id )) return q;
		}
		return null;
	}

	public static boolean accept( String id ) {
		Quest q = byId( id );
		if (q == null || q.state != Quest.State.LOCKED) return false;
		q.state = Quest.State.ACTIVE;
		return true;
	}

	public static boolean claim( Hero hero, String id ) {
		Quest q = byId( id );
		if (q == null || q.state != Quest.State.DONE) return false;

		q.state = Quest.State.CLAIMED;

		Gold gold = new Gold();
		gold.quantity( q.rewardGold );
		gold.collect();

		unlockNext( q );
		return true;
	}

	private static void unlockNext( Quest done ) {
		for (int i = 0; i < quests.size() - 1; i++) {
			if (quests.get( i ) == done) {
				Quest next = quests.get( i + 1 );
				if (next.state == Quest.State.LOCKED) {
					next.state = Quest.State.ACTIVE;
				}
				return;
			}
		}
	}

	//---- progress hooks ----

	public static void onKill( Hero hero, Char enemy ) {
		if (hero == null || enemy == null) return;
		for (Quest q : quests()) {
			if (q.type != Quest.Type.KILL || q.state != Quest.State.ACTIVE) continue;
			if (q.target.equals( "*" ) || q.target.equals( enemy.getClass().getSimpleName() )) {
				q.addProgress( 1 );
			}
		}
	}

	public static void onCollect( Hero hero, Item item ) {
		if (hero == null || item == null) return;
		for (Quest q : quests()) {
			if (q.type != Quest.Type.COLLECT || q.state != Quest.State.ACTIVE) continue;
			if (item.getClass().getSimpleName().equals( q.target )) {
				q.addProgress( Math.max( 1, item.quantity() ) );
			}
		}
	}

	private static int lastDepth = -1;

	//called once per hero turn, detects floor changes
	public static void onAct( Hero hero ) {
		if (hero == null) return;
		if (Dungeon.depth != lastDepth) {
			lastDepth = Dungeon.depth;
			onNewFloor( hero );
		}
	}

	public static void onNewFloor( Hero hero ) {
		if (hero == null) return;
		if (Dungeon.depth == 1 && boardDepth != 1) {
			if (spawnBoard( hero )) {
				boardDepth = 1;
			}
		}
		for (Quest q : quests()) {
			if (q.type != Quest.Type.REACH || q.state != Quest.State.ACTIVE) continue;
			try {
				if (Dungeon.depth >= Integer.parseInt( q.target )) {
					q.addProgress( q.count );
				}
			} catch (NumberFormatException ignored) { }
		}
	}

	private static boolean alreadySpawned() {
		if (Dungeon.level == null) return false;
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) {
			if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RpgQuestBoard) {
				return true;
			}
		}
		return false;
	}

	private static boolean spawnBoard( Hero hero ) {
		if (alreadySpawned()) return true;
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RpgQuestBoard board =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RpgQuestBoard();

		//first try next to the hero, then a bit further away
		for (int radius = 1; radius <= 3; radius++) {
			for (int i = 0; i < Dungeon.level.length(); i++) {
				if (Dungeon.level.distance( hero.pos, i ) != radius) continue;
				if (!Dungeon.level.passable[i]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( i ) != null) continue;
				board.pos = i;
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add( board );
				return true;
			}
		}
		return false;
	}

	//---- town hub ----

	public static void addTownPortal( com.shatteredpixel.shatteredpixeldungeon.levels.Level level ) {
		if (level.getTransition( com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.BRANCH_EXIT ) != null) {
			return;
		}

		int entrance = level.entrance();
		int portalCell = -1;
		outer:
		for (int radius = 1; radius <= 3; radius++) {
			for (int i = 0; i < level.length(); i++) {
				if (level.distance( entrance, i ) != radius) continue;
				if (!level.passable[i] || level.map[i] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.ENTRANCE) continue;
				if (level.findMob( i ) != null) continue;
				portalCell = i;
				break outer;
			}
		}
		if (portalCell == -1) return;

		level.transitions.add( new com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition(
				level, portalCell,
				com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.BRANCH_EXIT,
				1, 2,
				com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.BRANCH_ENTRANCE ) );

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal portal =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal();
		for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int cell = portalCell + i;
			if (cell >= 0 && cell < level.length() && level.passable[cell]
					&& level.findMob( cell ) == null && cell != entrance) {
				portal.pos = cell;
				level.mobs.add( portal );
				return;
			}
		}
	}

	//---- persistence ----

	public static void storeInBundle( Bundle bundle ) {
		init();
		for (Quest q : quests) {
			q.storeInBundle( bundle );
		}
	}

	public static void restoreFromBundle( Bundle bundle ) {
		init();
		for (Quest q : quests) {
			q.restoreFromBundle( bundle );
		}
	}
}
