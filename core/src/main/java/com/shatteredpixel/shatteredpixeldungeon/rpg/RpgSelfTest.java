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
						boolean shop = false, board = false, portal = false, inn = false, smith = false, gambler = false;
						for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) {
							if (m instanceof Shopkeeper) shop = true;
							if (m instanceof RpgQuestBoard) board = true;
							if (m instanceof TownPortal) portal = true;
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampInnkeeper) inn = true;
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith) smith = true;
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampGambler) gambler = true;
						}
						check( "town has shopkeeper", shop, null );
						check( "town has quest board", board, null );
						check( "town has return portal", portal, null );
						check( "town has innkeeper", inn, null );
						check( "town has blacksmith", smith, null );
						check( "town has gambler", gambler, null );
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

		MetaProfile.load();
		int killsBefore = MetaProfile.kills;
		QuestLog.onKill( Dungeon.hero, new Rat() );
		check( "meta kills increment", MetaProfile.kills == killsBefore + 1, killsBefore + " -> " + MetaProfile.kills );

		check( "five chapter quests", QuestLog.quests().size() == 5, "" + QuestLog.quests().size() );
		Quest q1 = QuestLog.byId( "ch1_q1" ), q2 = QuestLog.byId( "ch1_q2" ), q3 = QuestLog.byId( "ch1_q3" );
		check( "q1 active at start", q1.state == Quest.State.ACTIVE, q1.state.name() );
		check( "q2 locked at start", q2.state == Quest.State.LOCKED, q2.state.name() );

		for (int i = 0; i < q1.count; i++) {
			QuestLog.onKill( Dungeon.hero, new Rat() );
		}
		check( "q1 completed by kills", q1.state == Quest.State.DONE, q1.progress + "/" + q1.count );

		int goldBefore = Dungeon.gold;
		check( "claim q1", QuestLog.claim( Dungeon.hero, "ch1_q1" ), null );
		check( "q1 reward paid", Dungeon.gold > goldBefore, goldBefore + " -> " + Dungeon.gold );
		check( "q2 unlocked", q2.state == Quest.State.ACTIVE, q2.state.name() );

		Gold gold = new Gold();
		gold.quantity( q2.count );
		QuestLog.onCollect( Dungeon.hero, gold );
		check( "q2 completed by gold", q2.state == Quest.State.DONE, q2.progress + "/" + q2.count );
		QuestLog.claim( Dungeon.hero, "ch1_q2" );
		check( "q3 unlocked", q3.state == Quest.State.ACTIVE, q3.state.name() );

		int depth = Dungeon.depth;
		Dungeon.depth = 5;
		QuestLog.onKill( Dungeon.hero, new Goo() );
		Dungeon.depth = depth;
		check( "q3 completed by boss", q3.state == Quest.State.DONE, q3.state.name() );
		QuestLog.claim( Dungeon.hero, "ch1_q3" );
		Quest c2q1 = QuestLog.byId( "ch2_q1" );
		check( "chapter 2 unlocked", c2q1.state == Quest.State.ACTIVE, c2q1.state.name() );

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
			int enchantGold = Dungeon.gold;
			boolean enchanted = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith.enchant( weapon );
			check( "blacksmith enchants", enchanted && Dungeon.gold < enchantGold,
					enchantGold + " -> " + Dungeon.gold );

			Dungeon.gold = 600;
			boolean reforged = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith.reforge( weapon );
			check( "blacksmith reforges", reforged && Dungeon.gold < 600, "gold=" + Dungeon.gold );

			Dungeon.gold = 600;
			boolean tempered = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampBlacksmith.temper( weapon );
			check( "blacksmith tempers", tempered && ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) weapon).augment
					!= com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon.Augment.NONE, "gold=" + Dungeon.gold );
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
