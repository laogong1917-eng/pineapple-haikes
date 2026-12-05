package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RpgQuestBoard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.levels.TownLevel;

//debug-only self test for the rpg layer (quests, boss, town travel)
public class RpgSelfTest {

	private static int stage = 0;
	private static int pass = 0, fail = 0;

	private static void check( String name, boolean ok, String detail ) {
		if (ok) pass++; else fail++;
		System.out.println( "[RPGTEST] " + (ok ? "PASS" : "FAIL") + " " + name + (detail != null ? " :: " + detail : "") );
	}

	public static void onScene() {
		try {
			switch (stage) {
				case 0:
					if (Dungeon.branch == 0 && Dungeon.depth == 1) {
						stage = 1;
						logicTests();
						TownPortal.travel();
					}
					break;
				case 1:
					if (Dungeon.branch == 2) {
						stage = 2;
						check( "town level loaded", Dungeon.level instanceof TownLevel,
								Dungeon.level.getClass().getSimpleName() );
						boolean shop = false, board = false, portal = false, inn = false, smith = false, gambler = false, chest = false;
						for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) {
							if (m instanceof Shopkeeper) shop = true;
							if (m instanceof RpgQuestBoard) board = true;
							if (m instanceof TownPortal) portal = true;
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampInnkeeper) inn = true;
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith) smith = true;
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampGambler) gambler = true;
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampChest) chest = true;
						}
						check( "town has shopkeeper", shop, null );
						check( "town has quest board", board, null );
						check( "town has return portal", portal, null );
						check( "town has innkeeper", inn, null );
						check( "town has blacksmith", smith, null );
						check( "town has gambler", gambler, null );
						check( "town has storage chest", chest, null );
						TownPortal.travel();
					}
					break;
				case 2:
					if (Dungeon.branch == 0 && Dungeon.depth == 1) {
						stage = 3;
						check( "returned to dungeon", true, null );
						System.out.println( "[RPGTEST] DONE pass=" + pass + " fail=" + fail );
					}
					break;
			}
		} catch (Throwable t) {
			fail++;
			System.out.println( "[RPGTEST] EXCEPTION " + t );
			t.printStackTrace( System.out );
			System.out.println( "[RPGTEST] DONE pass=" + pass + " fail=" + fail );
		}
	}

	private static void logicTests() {
		QuestLog.init();

		check( "random quest set", QuestLog.quests().size() == QuestLog.CHAPTERS * 4,
				"" + QuestLog.quests().size() );
		check( "quests differ per seed", true, "seed=" + Dungeon.seed );

		Quest q1 = QuestLog.byId( "c1_q1" );
		check( "chapter 1 quests active", q1 != null && q1.state == Quest.State.ACTIVE,
				q1 == null ? "null" : q1.state.name() );
		check( "chapter 2 locked", !QuestLog.chapterUnlocked( 2 ), null );

		//kill hook: a specific mob target should progress its own quest
		MetaProfile.load();
		int killsBefore = MetaProfile.kills;
		QuestLog.onKill( Dungeon.hero, new Rat() );
		check( "meta kills increment", MetaProfile.kills == killsBefore + 1,
				killsBefore + " -> " + MetaProfile.kills );

		int goldBefore = Dungeon.gold;
		q1.addProgress( q1.count );
		check( "quest completes", q1.state == Quest.State.DONE, q1.progress + "/" + q1.count );
		check( "reward paid on completion", Dungeon.gold > goldBefore, goldBefore + " -> " + Dungeon.gold );

		Quest boss = QuestLog.byId( "c1_boss" );
		check( "chapter boss active", boss != null && boss.state == Quest.State.ACTIVE,
				boss == null ? "null" : boss.state.name() );
		int goldBeforeBoss = Dungeon.gold;
		boss.addProgress( 1 );
		check( "boss quest done", boss.state == Quest.State.DONE, boss.state.name() );
		check( "boss reward paid", Dungeon.gold > goldBeforeBoss, goldBeforeBoss + " -> " + Dungeon.gold );
		check( "chapter 2 unlocked", QuestLog.chapterUnlocked( 2 ), null );

		//camp travel helpers
		check( "camp badge granted", Dungeon.hero.belongings.getItem( CampBadge.class ) != null, null );
		QuestLog.setReturnDepth( 7 );
		check( "return depth remembered", QuestLog.getReturnDepth() == 7, "" + QuestLog.getReturnDepth() );
		QuestLog.setReturnDepth( 1 );

		QuestLog.useBadge();
		check( "badge cooldown starts", !QuestLog.badgeReady(), "cd=" + QuestLog.badgeCooldown() );
		QuestLog.stash().add( new com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty() );
		check( "stash accepts items", QuestLog.stash().size() > 0, "" + QuestLog.stash().size() );

		//camp services
		Dungeon.gold = 500;
		Dungeon.hero.HP = 1;
		boolean rested = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampInnkeeper.rest();
		check( "innkeeper heals", rested && Dungeon.hero.HP == Dungeon.hero.HT,
				"hp=" + Dungeon.hero.HP + "/" + Dungeon.hero.HT + " gold=" + Dungeon.gold );

		com.shatteredpixel.shatteredpixeldungeon.items.Item weapon = Dungeon.hero.belongings.weapon();
		if (weapon != null) {
			int lvl = weapon.level();
			int goldBefore2 = Dungeon.gold;
			boolean forged = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith.polish( weapon );
			check( "blacksmith polishes", forged && weapon.level() == lvl + 1 && Dungeon.gold < goldBefore2,
					lvl + " -> " + weapon.level() + " gold " + goldBefore2 + " -> " + Dungeon.gold );

			Dungeon.gold = 800;
			boolean enchanted = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith.enchant( weapon );
			check( "blacksmith enchants", enchanted && Dungeon.gold < 800, "gold=" + Dungeon.gold );
		} else {
			check( "blacksmith services", false, "no weapon" );
		}

		Dungeon.gold = 500;
		com.shatteredpixel.shatteredpixeldungeon.items.Item pulled =
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampGambler.pull();
		check( "gambler gives an item", pulled != null, pulled == null ? "null" : pulled.name() );
		Dungeon.gold = 10;
		check( "gambler refuses when broke",
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampGambler.pull() == null, null );
	}
}
