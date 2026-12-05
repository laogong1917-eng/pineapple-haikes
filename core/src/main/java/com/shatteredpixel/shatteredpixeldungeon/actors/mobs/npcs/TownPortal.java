package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.watabou.noosa.Game;

//travels between the dungeon and the town hub
public class TownPortal extends NPC {

	{
		spriteClass = GhostSprite.class;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		//soft blue glow so the spirit reads as a portal
		if (sprite != null) sprite.hardlight( 0x9FE8FF );
	}

	@Override
	public String name() {
		return "引路幽魂";
	}

	@Override
	public String description() {
		return "一缕守着据点出口的幽魂，愿意把你送回地牢。";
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

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return true;

		final boolean toTown = Dungeon.branch == 0;

		Game.runOnRenderThread( new com.watabou.utils.Callback() {
			@Override
			public void call() {
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(
						new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(
								"引路幽魂",
								toTown
										? "「跟我来，我带你去据点歇歇脚。」\n\n要现在前往据点吗？"
										: "「要回到地牢里去了吗？我不会拦你。」\n\n要现在返回地牢吗？",
								"出发", "再等等" ) {
							@Override
							protected void onSelect( int index ) {
								super.onSelect( index );
								if (index == 0) {
									travel();
								}
							}
						} );
			}
		} );
		return true;
	}

	public static void travel() {
		Level.beforeTransition();
		if (Dungeon.branch == 0) {
			com.shatteredpixel.shatteredpixeldungeon.rpg.QuestLog.setReturnDepth( Dungeon.depth );
			InterlevelScene.curTransition = new LevelTransition( Dungeon.level, Dungeon.hero.pos,
					LevelTransition.Type.BRANCH_ENTRANCE, 1, 2,
					LevelTransition.Type.BRANCH_ENTRANCE );
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		} else {
			InterlevelScene.curTransition = new LevelTransition( Dungeon.level, Dungeon.hero.pos,
					LevelTransition.Type.BRANCH_EXIT,
					com.shatteredpixel.shatteredpixeldungeon.rpg.QuestLog.getReturnDepth(), 0,
					LevelTransition.Type.BRANCH_EXIT );
			InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
		}
		Game.switchScene( InterlevelScene.class );
	}
}
