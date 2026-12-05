package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.rpg.MetaProfile;
import com.shatteredpixel.shatteredpixeldungeon.rpg.Quest;
import com.shatteredpixel.shatteredpixeldungeon.rpg.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.rpg.RpgStyle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;

//quest board: shows every unlocked chapter, each with its randomised quests
public class WndQuestBoard extends Window {

	private static final int WIDTH = 210;
	private static final int GAP = 2;

	private String flavorText() {
		if (QuestLog.chapterUnlocked( 3 )) {
			return "镇长：\"第三道门也开了，可别死在里面。\"";
		}
		if (QuestLog.chapterUnlocked( 2 )) {
			return "镇长：\"第二道门已经开了，往下走吧。\"";
		}
		return "镇长：\"这一趟的活儿都写在板子上了，挑着做。\"";
	}

	public WndQuestBoard() {
		super();

		ColorBlock bg = new ColorBlock( WIDTH - 8, 10, RpgStyle.BG );
		bg.x = 4;
		bg.y = 4;
		add( bg );

		int y = 8;

		RenderedTextBlock title = PixelScene.renderTextBlock( "任务板", 9 );
		title.hardlight( RpgStyle.TITLE );
		title.setPos( (WIDTH - title.width()) / 2f, y );
		add( title );
		y = (int)(title.bottom() + 3*GAP);

		ColorBlock line = new ColorBlock( WIDTH - 24, 1, RpgStyle.ACCENT );
		line.x = 12;
		line.y = y;
		add( line );
		y += 3*GAP;

		RenderedTextBlock flavor = PixelScene.renderTextBlock( flavorText(), 6 );
		flavor.maxWidth( WIDTH - 8 );
		flavor.hardlight( RpgStyle.TEXT_DIM );
		flavor.setPos( 4, y );
		add( flavor );
		y = (int)(flavor.bottom() + 5*GAP);

		for (int c = 1; c <= QuestLog.CHAPTERS; c++) {
			if (!QuestLog.chapterUnlocked( c )) break;

			RenderedTextBlock header = PixelScene.renderTextBlock( QuestLog.chapterName( c ), 8 );
			header.hardlight( RpgStyle.TITLE );
			header.setPos( 4, y );
			add( header );
			y = (int)(header.bottom() + GAP);

			for (Quest q : QuestLog.chapter( c )) {
				y = addQuest( q, y );
			}

			final int chapter = c;
			RedButton reroll = new RedButton( "刷新本章任务（" + QuestLog.rerollCost( c ) + " 金币）" ) {
				@Override
				protected void onClick() {
					super.onClick();
					if (QuestLog.rerollChapter( Dungeon.hero, chapter )) {
						hide();
						GameScene.show( new WndQuestBoard() );
					} else {
						GLog.w( "金币不够，刷新不了。" );
					}
				}
			};
			reroll.setRect( 4, y, WIDTH - 8, 16 );
			add( reroll );
			y = (int)(reroll.bottom() + 4);
		}

		RenderedTextBlock meta = PixelScene.renderTextBlock(
				"累计击杀 " + MetaProfile.kills + " ｜ 通关章节 " + MetaProfile.chapters + " ｜ 最深层数 " + MetaProfile.bestDepth, 6 );
		meta.maxWidth( WIDTH - 8 );
		meta.hardlight( RpgStyle.TEXT_FAINT );
		meta.setPos( 4, y + 2*GAP );
		add( meta );
		y = (int)(meta.bottom() + GAP);

		bg.size( WIDTH - 8, y - 4 );

		resize( WIDTH, y + 6 );
	}

	private int addQuest( final Quest q, int y ) {
		RenderedTextBlock name = PixelScene.renderTextBlock( q.title + "  " + q.stars(), 7 );
		name.hardlight( q.rare ? RpgStyle.TITLE : RpgStyle.TEXT );
		name.setPos( 4, y );
		add( name );
		y = (int)(name.bottom() + GAP);

		RenderedTextBlock desc = PixelScene.renderTextBlock( q.desc, 6 );
		desc.maxWidth( WIDTH - 8 );
		desc.setPos( 4, y );
		desc.hardlight( RpgStyle.TEXT_FAINT );
		add( desc );
		y = (int)(desc.bottom() + GAP);

		if (q.state == Quest.State.ACTIVE || q.state == Quest.State.DONE) {
			RenderedTextBlock prog = PixelScene.renderTextBlock( q.progressText(), 6 );
			prog.setPos( 4, y );
			prog.hardlight( q.state == Quest.State.DONE ? RpgStyle.GOOD : RpgStyle.ACCENT );
			add( prog );
			y = (int)(prog.bottom() + GAP);
		}

		if (q.state == Quest.State.DONE) {
			RenderedTextBlock paid = PixelScene.renderTextBlock( "已完成 · 奖励 " + q.rewardGold + " 金币已发放", 6 );
			paid.maxWidth( WIDTH - 8 );
			paid.setPos( 4, y );
			paid.hardlight( RpgStyle.GOOD );
			add( paid );
			y = (int)(paid.bottom() + GAP);
		} else if (q.state == Quest.State.CLAIMED) {
			RenderedTextBlock done = PixelScene.renderTextBlock( "已完成", 6 );
			done.setPos( 4, y );
			done.hardlight( RpgStyle.GOOD );
			add( done );
			y = (int)(done.bottom() + GAP);
		}

		return y + 3;
	}
}
