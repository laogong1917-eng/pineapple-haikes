package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCampChest;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

//camp storage keeper: park items between runs of the dungeon
public class CampChest extends NPC {

	{
		spriteClass = ShopkeeperSprite.class;
	}

	@Override
	protected void onAdd() {
		super.onAdd();
		if (sprite != null) sprite.hardlight( 0x9FA9B5 );
	}

	@Override
	public String name() {
		return "仓库管理员";
	}

	@Override
	public String description() {
		return "「用不上的东西就放我这儿，回头再来拿。」";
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
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndCampChest() );
			}
		} );
		return true;
	}
}
