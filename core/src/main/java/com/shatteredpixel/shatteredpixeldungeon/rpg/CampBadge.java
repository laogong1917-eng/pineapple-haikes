package com.shatteredpixel.shatteredpixeldungeon.rpg;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownPortal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

//a keepsake that lets the hero hop back to camp from anywhere
public class CampBadge extends Item {

	public static final String AC_RETURN = "返回营地";

	{
		image = ItemSpriteSheet.ARTIFACT_HOLDER;
		unique = true;
	}

	@Override
	public String name() {
		return "营地徽章";
	}

	@Override
	public String desc() {
		return "刻着营地印记的铜牌。捏碎它，就能回到营地喘口气（冷却 " + QuestLog.BADGE_COOLDOWN + " 回合）。";
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (Dungeon.branch == 0) {
			actions.add( AC_RETURN );
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_RETURN )) {
			if (Dungeon.branch != 0) {
				GLog.w( "你已经在营地里了。" );
				return;
			}
			if (!QuestLog.badgeReady()) {
				GLog.w( "徽章还在冷却，需再等 " + QuestLog.badgeCooldown() + " 回合。" );
				return;
			}
			QuestLog.useBadge();
			QuestLog.setReturnDepth( Dungeon.depth );
			GLog.i( "徽章发烫，四周的景象开始模糊……" );
			TownPortal.travel();
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 0;
	}
}
