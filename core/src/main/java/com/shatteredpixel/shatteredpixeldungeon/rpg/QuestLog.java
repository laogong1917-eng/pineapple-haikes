package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Random;

//rpg quest board: every run rolls a fresh set of quests per chapter
public class QuestLog {

	public static final int CHAPTERS = 3;

	private static final ArrayList<Quest> quests = new ArrayList<>();
	private static boolean initialized = false;
	private static int boardDepth = -1;

	//depth bands: chapter 1 = 1-5, chapter 2 = 6-10, chapter 3 = 11-15
	private static final String[] CHAPTER_NAMES = {"第一章", "第二章", "第三章", "第四章"};

	private static final String[] MOBS_1 = {"Rat", "Snake", "Gnoll", "Crab", "Swarm", "Slime"};
	private static final String[] MOBS_2 = {"Skeleton", "Thief", "Bat", "Brute", "Shaman", "Guard"};
	private static final String[] MOBS_3 = {"Monk", "Golem", "Succubus", "FireElemental", "Warlock"};

	private static final String[][] MOBS = {MOBS_1, MOBS_2, MOBS_3};

	private static final String[] BOSSES = {"Goo", "Tengu", "DM300"};

	public static ArrayList<Quest> quests() {
		init();
		return quests;
	}

	public static int chapterOf( Quest q ) {
		if (q.id.startsWith( "c" )) {
			try {
				return Integer.parseInt( q.id.substring( 1, q.id.indexOf( '_' ) ) );
			} catch (Exception ignored) { }
		}
		return 1;
	}

	public static boolean isBossQuest( Quest q ) {
		return q.id.endsWith( "_boss" );
	}

	public static String chapterName( int chapter ) {
		if (chapter >= 1 && chapter <= CHAPTER_NAMES.length) return CHAPTER_NAMES[chapter-1];
		return "第" + chapter + "章";
	}

	public static void init() {
		if (initialized) return;
		initialized = true;
		quests.clear();

		Random r = new Random( Dungeon.seed );

		for (int c = 1; c <= CHAPTERS; c++) {
			int baseDepth = (c-1) * 5;

			//one mob-extermination quest
			quests.add( killQuest( r, c, baseDepth ) );

			//one hunt or collection quest
			if (r.nextBoolean()) {
				quests.add( huntQuest( r, c, baseDepth ) );
			} else {
				quests.add( collectQuest( r, c, baseDepth ) );
			}

			//one reach, treasure or survival quest
			int third = r.nextInt( 3 );
			if (third == 0) {
				quests.add( reachQuest( r, c, baseDepth ) );
			} else if (third == 1) {
				quests.add( treasureQuest( r, c, baseDepth ) );
			} else {
				quests.add( surviveQuest( r, c, baseDepth ) );
			}

			//chapter boss
			String boss = BOSSES[Math.min( BOSSES.length-1, c-1 )];
			quests.add( new Quest( "c" + c + "_boss", chapterName( c ) + " Boss",
					"击败第 " + (baseDepth + 5) + " 层的守卫者，打开更深处的路。",
					Quest.Type.KILL, boss, 1, 400 + 300 * (c-1) ) );
		}

		for (Quest q : quests) {
			if (chapterOf( q ) == 1) q.state = Quest.State.ACTIVE;
		}
		assignTiers( r );
	}

	private static Quest killQuest( Random r, int chapter, int baseDepth ) {
		String[] pool = MOBS[Math.min( MOBS.length-1, chapter-1 )];
		String mob = pool[r.nextInt( pool.length )];
		int count = 4 + r.nextInt( 5 ) + (chapter-1) * 2;
		int reward = 40 + 15 * count;
		return new Quest( "c" + chapter + "_q1", "清剿" + mobName( mob ),
				"击杀 " + count + " 只" + mobName( mob ) + "。",
				Quest.Type.KILL, mob, count, reward );
	}

	private static Quest huntQuest( Random r, int chapter, int baseDepth ) {
		int count = 8 + r.nextInt( 6 ) + (chapter-1) * 3;
		int reward = 50 + 12 * count;
		return new Quest( "c" + chapter + "_q2", "大扫荡",
				"这一带太吵了，清理掉 " + count + " 只任意怪物。",
				Quest.Type.KILL, "*", count, reward );
	}

	private static Quest collectQuest( Random r, int chapter, int baseDepth ) {
		int roll = r.nextInt( 3 );
		if (roll == 0) {
			int count = 30 + r.nextInt( 41 ) + (chapter-1) * 20;
			return new Quest( "c" + chapter + "_q2", "储备金币",
					"累计拾取 " + count + " 金币。",
					Quest.Type.COLLECT, "Gold", count, 100 + 40 * (chapter-1) );
		} else if (roll == 1) {
			int count = 2 + r.nextInt( 2 );
			return new Quest( "c" + chapter + "_q2", "药剂储备",
					"收集 " + count + " 瓶治疗药水交给营地。",
					Quest.Type.COLLECT, "PotionOfHealing", count, 120 + 40 * (chapter-1) );
		} else {
			int count = 2 + r.nextInt( 2 );
			return new Quest( "c" + chapter + "_q2", "口粮储备",
					"收集 " + count + " 份干粮交给营地。",
					Quest.Type.COLLECT, "Pasty", count, 110 + 40 * (chapter-1) );
		}
	}

	private static Quest treasureQuest( Random r, int chapter, int baseDepth ) {
		String[] items = {"ScrollOfUpgrade", "StoneOfEnchantment", "PotionOfStrength"};
		String[] names = {"升级卷轴", "附魔石", "力量药水"};
		int idx = r.nextInt( items.length );
		int count = 1;
		return new Quest( "c" + chapter + "_q3", "寻宝：" + names[idx],
				"找到 " + count + " 个" + names[idx] + "，带回营地。",
				Quest.Type.COLLECT, items[idx], count, 180 + 60 * (chapter-1) );
	}

	private static Quest surviveQuest( Random r, int chapter, int baseDepth ) {
		int turns = 60 + r.nextInt( 61 ) + (chapter-1) * 30;
		return new Quest( "c" + chapter + "_q3", "活下去",
				"在地牢里撑过 " + turns + " 个回合。",
				Quest.Type.SURVIVE, "turns", turns, 120 + 50 * (chapter-1) );
	}

	private static void assignTiers( Random r ) {
		for (Quest q : quests) {
			if (isBossQuest( q )) {
				q.tier = 3;
				continue;
			}
			int roll = r.nextInt( 100 );
			if (roll < 15) {
				q.tier = 3;
				q.rare = true;
			} else if (roll < 45) {
				q.tier = 2;
			} else {
				q.tier = 1;
			}
			//tier only changes the payout, quests still roll their own counts
			if (q.rare) {
				q.rewardGold = q.rewardGold * 2;
			} else if (q.tier == 2) {
				q.rewardGold = (int)(q.rewardGold * 1.3f);
			}
		}
	}

	public static int rerollCost( int chapter ) {
		return 50 + 40 * (chapter - 1);
	}

	//replace the non-boss quests of one chapter with a fresh roll
	public static boolean rerollChapter( Hero hero, int chapter ) {
		if (hero == null) return false;
		int cost = rerollCost( chapter );
		if (Dungeon.gold < cost) return false;
		Dungeon.gold -= cost;

		Random r = new Random( Dungeon.seed + System.currentTimeMillis() );

		quests.removeIf( q -> chapterOf( q ) == chapter && !isBossQuest( q ) && q.state != Quest.State.CLAIMED );

		int baseDepth = (chapter-1) * 5;
		quests.add( killQuest( r, chapter, baseDepth ) );
		if (r.nextBoolean()) {
			quests.add( huntQuest( r, chapter, baseDepth ) );
		} else {
			quests.add( collectQuest( r, chapter, baseDepth ) );
		}
		int third = r.nextInt( 3 );
		if (third == 0) {
			quests.add( reachQuest( r, chapter, baseDepth ) );
		} else if (third == 1) {
			quests.add( treasureQuest( r, chapter, baseDepth ) );
		} else {
			quests.add( surviveQuest( r, chapter, baseDepth ) );
		}

		for (Quest q : quests) {
			if (chapterOf( q ) == chapter && !isBossQuest( q )) q.state = Quest.State.ACTIVE;
		}

		assignTiers( r );
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i( chapterName( chapter ) + "的任务已刷新（-" + cost + " 金币）。" );
		return true;
	}

	private static Quest reachQuest( Random r, int chapter, int baseDepth ) {
		int depth = baseDepth + 2 + r.nextInt( 3 );
		return new Quest( "c" + chapter + "_q3", "深入第 " + depth + " 层",
				"活着走到地牢第 " + depth + " 层。",
				Quest.Type.REACH, Integer.toString( depth ), 1, 150 + 60 * (chapter-1) );
	}

	private static String mobName( String simple ) {
		switch (simple) {
			case "Rat": return "老鼠";
			case "Snake": return "蛇";
			case "Gnoll": return "豺狼人";
			case "Crab": return "螃蟹";
			case "Swarm": return "蝇群";
			case "Slime": return "史莱姆";
			case "Skeleton": return "骷髅";
			case "Thief": return "盗贼";
			case "Bat": return "蝙蝠";
			case "Brute": return "蛮兵";
			case "Shaman": return "萨满";
			case "Guard": return "守卫";
			case "Monk": return "武僧";
			case "Golem": return "魔像";
			case "Succubus": return "魅魔";
			case "FireElemental": return "火元素";
			case "Warlock": return "术士";
			default: return simple;
		}
	}

	public static Quest byId( String id ) {
		init();
		for (Quest q : quests) {
			if (q.id.equals( id )) return q;
		}
		return null;
	}

	public static ArrayList<Quest> chapter( int chapter ) {
		init();
		ArrayList<Quest> out = new ArrayList<>();
		for (Quest q : quests) {
			if (chapterOf( q ) == chapter) out.add( q );
		}
		return out;
	}

	public static boolean chapterUnlocked( int chapter ) {
		init();
		for (Quest q : chapter( chapter )) {
			if (q.state != Quest.State.LOCKED) return true;
		}
		return false;
	}

	//rewards are paid the moment a quest is completed
	public static void payReward( Quest q ) {
		if (q == null) return;
		Dungeon.gold += q.rewardGold;
		com.shatteredpixel.shatteredpixeldungeon.Statistics.goldCollected += q.rewardGold;
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i(
				"任务完成：" + q.title + "，获得 " + q.rewardGold + " 金币" );
		if (isBossQuest( q )) {
			unlockChapter( chapterOf( q ) + 1 );
		}
	}

	public static boolean accept( String id ) {
		Quest q = byId( id );
		if (q == null || q.state != Quest.State.LOCKED) return false;
		q.state = Quest.State.ACTIVE;
		return true;
	}

	//rewards are already paid on completion, this just marks the quest as acknowledged
	public static boolean claim( Hero hero, String id ) {
		Quest q = byId( id );
		if (q == null || q.state != Quest.State.DONE) return false;
		q.state = Quest.State.CLAIMED;
		return true;
	}

	private static void unlockChapter( int chapter ) {
		if (chapter > CHAPTERS) return;
		boolean changed = false;
		for (Quest q : chapter( chapter )) {
			if (q.state == Quest.State.LOCKED) {
				q.state = Quest.State.ACTIVE;
				changed = true;
			}
		}
		if (changed) {
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i( chapterName( chapter ) + "的任务已解锁。" );
		}
	}

	//---- progress hooks ----

	public static void onKill( Hero hero, Char enemy ) {
		if (hero == null || enemy == null) return;
		MetaProfile.onKill();

		String name = enemy.getClass().getSimpleName();
		for (Quest q : quests()) {
			if (q.type != Quest.Type.KILL || q.state != Quest.State.ACTIVE) continue;
			if (q.target.equals( "*" ) || q.target.equals( name )) {
				q.addProgress( 1 );
			}
		}

		if (name.equals( "Goo" ) && Dungeon.depth == 5) {
			MetaProfile.onChapterCleared();
			Dialogue.show( Dialogue.CHAPTER_ONE_CLEAR );
		}
		if (name.equals( "Tengu" ) && Dungeon.depth == 10) {
			MetaProfile.onChapterCleared();
			Dialogue.show( Dialogue.CHAPTER_TWO_CLEAR );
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
	private static int returnDepth = 1;

	//camp badge cooldown, in hero turns
	public static final int BADGE_COOLDOWN = 250;
	private static int badgeCooldown = 0;

	//items parked in the camp chest
	private static final ArrayList<Item> stash = new ArrayList<>();
	private static boolean introShown = false;
	private static boolean chapterTwoShown = false;

	//called once per hero turn, detects floor changes
	public static void onAct( Hero hero ) {
		if (hero == null) return;
		if (badgeCooldown > 0) badgeCooldown--;
		for (Quest q : quests()) {
			if (q.type == Quest.Type.SURVIVE && q.state == Quest.State.ACTIVE) {
				q.addProgress( 1 );
			}
		}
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

		if (Dungeon.depth >= 6 && !chapterTwoShown && chapterUnlocked( 2 )) {
			chapterTwoShown = true;
			Dialogue.show( Dialogue.CHAPTER_TWO_INTRO );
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

	public static boolean badgeReady() {
		return badgeCooldown <= 0;
	}

	public static int badgeCooldown() {
		return badgeCooldown;
	}

	public static void useBadge() {
		badgeCooldown = BADGE_COOLDOWN;
	}

	public static ArrayList<Item> stash() {
		init();
		return stash;
	}

	public static void setReturnDepth( int depth ) {
		returnDepth = Math.max( 1, depth );
	}

	public static int getReturnDepth() {
		return Math.max( 1, returnDepth );
	}

	public static void storeInBundle( Bundle bundle ) {
		init();
		bundle.put( "ch1_intro", introShown );
		bundle.put( "rpg_return_depth", returnDepth );
		bundle.put( "rpg_badge_cd", badgeCooldown );
		bundle.put( "rpg_stash", stash );
		bundle.put( "ch2_intro", chapterTwoShown );
		for (Quest q : quests) {
			q.storeInBundle( bundle );
		}
	}

	public static void restoreFromBundle( Bundle bundle ) {
		init();
		if (bundle.contains( "ch1_intro" )) introShown = bundle.getBoolean( "ch1_intro" );
		if (bundle.contains( "rpg_return_depth" )) returnDepth = Math.max( 1, bundle.getInt( "rpg_return_depth" ) );
		if (bundle.contains( "rpg_badge_cd" )) badgeCooldown = bundle.getInt( "rpg_badge_cd" );
		stash.clear();
		if (bundle.contains( "rpg_stash" )) {
			for (Object o : bundle.getCollection( "rpg_stash" )) {
				if (o instanceof Item) stash.add( (Item) o );
			}
		}
		if (bundle.contains( "ch2_intro" )) chapterTwoShown = bundle.getBoolean( "ch2_intro" );
		for (Quest q : quests) {
			q.restoreFromBundle( bundle );
		}
	}
}
