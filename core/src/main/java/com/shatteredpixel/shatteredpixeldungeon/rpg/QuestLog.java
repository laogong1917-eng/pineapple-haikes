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
		Quest q3 = new Quest( "ch1_q3", "第一章 Boss", "在第五层击败腐化史莱姆，为小镇夺回通往下层的路。",
				Quest.Type.KILL, "Goo", 1, 300 );

		Quest c2q1 = new Quest( "ch2_q1", "深入第二区", "抵达地牢第 10 层。",
				Quest.Type.REACH, "10", 1, 400 );
		Quest c2q2 = new Quest( "ch2_q2", "第二章 Boss", "击败第二章 Boss「 Tengu 」，为小镇打开更深的门。",
				Quest.Type.KILL, "Tengu", 1, 600 );

		q1.state = Quest.State.ACTIVE;

		quests.add( q1 );
		quests.add( q2 );
		quests.add( q3 );
		quests.add( c2q1 );
		quests.add( c2q2 );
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

		Dungeon.gold += q.rewardGold;
		com.shatteredpixel.shatteredpixeldungeon.Statistics.goldCollected += q.rewardGold;
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i( "任务奖励：" + q.rewardGold + " 金币" );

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
		MetaProfile.onKill();
		for (Quest q : quests()) {
			if (q.type != Quest.Type.KILL || q.state != Quest.State.ACTIVE) continue;
			if (q.target.equals( "*" ) || q.target.equals( enemy.getClass().getSimpleName() )) {
				q.addProgress( 1 );
			}
		}

		if (enemy.getClass().getSimpleName().equals( "Goo" ) && Dungeon.depth == 5) {
			MetaProfile.onChapterCleared();
			Dialogue.show( Dialogue.CHAPTER_ONE_CLEAR );
		}

		if (enemy.getClass().getSimpleName().equals( "Tengu" ) && Dungeon.depth == 10) {
			MetaProfile.onChapterCleared();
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
	private static boolean introShown = false;
	private static boolean chapterTwoShown = false;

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
		MetaProfile.onDepth( Dungeon.depth );
		if (Dungeon.depth == 1 && !introShown) {
			introShown = true;
			Dialogue.show( Dialogue.CHAPTER_ONE_INTRO );
		}

		if (Dungeon.depth >= 6 && !chapterTwoShown) {
			Quest boss = byId( "ch1_q3" );
			if (boss != null && boss.state == Quest.State.CLAIMED) {
				chapterTwoShown = true;
				Dialogue.show( Dialogue.CHAPTER_TWO_INTRO );
			}
		}

		if (Dungeon.depth == 1 && Dungeon.branch == 0 && boardDepth != 1) {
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
		int entrance = Dungeon.level.entrance();
		for (int radius = 2; radius <= 4; radius++) {
			for (int i = 0; i < Dungeon.level.length(); i++) {
				if (Dungeon.level.distance( hero.pos, i ) != radius) continue;
				if (!Dungeon.level.passable[i]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( i ) != null) continue;
				if (Dungeon.level.distance( entrance, i ) < 2) continue;
				boolean nearPortal = false;
				for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) {
					if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal
							&& Dungeon.level.distance( m.pos, i ) < 2) {
						nearPortal = true;
					}
				}
				if (nearPortal) continue;
				board.pos = i;
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add( board );
				return true;
			}
		}
		return false;
	}

	//---- town hub ----

	public static void addTownPortal( com.shatteredpixel.shatteredpixeldungeon.levels.Level level ) {
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : level.mobs) {
			if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal) {
				return;
			}
		}

		int entrance = level.entrance();
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal portal =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal();

		for (int radius = 1; radius <= 3; radius++) {
			for (int i = 0; i < level.length(); i++) {
				if (level.distance( entrance, i ) != radius) continue;
				if (!level.passable[i]) continue;
				int terrain = level.map[i];
				if (terrain == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR
						|| terrain == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.SECRET_DOOR
						|| terrain == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR
						|| terrain == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.ENTRANCE
						|| terrain == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EXIT) continue;
				if (level.findMob( i ) != null) continue;
				portal.pos = i;
				level.mobs.add( portal );
				level.transitions.add( new com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition(
						level, i,
						com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.BRANCH_EXIT,
						1, 2,
						com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.BRANCH_ENTRANCE ) );
				return;
			}
		}
	}

	//---- persistence ----

	public static void storeInBundle( Bundle bundle ) {
		init();
		bundle.put( "ch1_intro", introShown );
		bundle.put( "ch2_intro", chapterTwoShown );
		for (Quest q : quests) {
			q.storeInBundle( bundle );
		}
	}

	public static void restoreFromBundle( Bundle bundle ) {
		init();
		if (bundle.contains( "ch1_intro" )) introShown = bundle.getBoolean( "ch1_intro" );
		if (bundle.contains( "ch2_intro" )) chapterTwoShown = bundle.getBoolean( "ch2_intro" );
		for (Quest q : quests) {
			q.restoreFromBundle( bundle );
		}
	}
}
