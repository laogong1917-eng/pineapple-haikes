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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.hextech.HextechRune;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//the vanilla talent window, with each tier offering random hextech runes instead of class talents
public class HextechTalentsPane extends ScrollPane {

	private final ArrayList<TierPane> panes = new ArrayList<>();
	private final ArrayList<ColorBlock> separators = new ArrayList<>();

	public HextechTalentsPane() {
		super( new Component() );
		build();
	}

	private void build() {
		content.clear();
		panes.clear();
		separators.clear();

		//same unlocking rules as the vanilla talent window:
		//tier 2 at level 6, tier 3 needs a subclass, tier 4 needs an armor ability
		int tiersAvailable = 1;
		while (tiersAvailable < Talent.MAX_TALENT_TIERS
				&& Dungeon.hero.lvl + 1 >= Talent.tierLevelThresholds[tiersAvailable + 1]) {
			tiersAvailable++;
		}
		if (tiersAvailable > 2 && Dungeon.hero.subClass == HeroSubClass.NONE) {
			tiersAvailable = 2;
		} else if (tiersAvailable > 3 && Dungeon.hero.armorAbility == null) {
			tiersAvailable = 3;
		}

		for (int i = 0; i < tiersAvailable; i++) {
			TierPane pane = new TierPane( i + 1 );
			panes.add( pane );
			content.add( pane );

			ColorBlock sep = new ColorBlock( 0, 1, 0xFF000000 );
			separators.add( sep );
			content.add( sep );
		}

		//only re-layout once attached to a window (needs a camera)
		if (camera() != null) {
			layout();
		}
	}

	@Override
	protected void layout() {
		super.layout();

		float top = 0;
		for (int i = 0; i < panes.size(); i++) {
			top += 2;
			panes.get(i).setRect( 0, top, width, 0 );
			top = panes.get(i).bottom();

			separators.get(i).x = 0;
			separators.get(i).y = top + 2;
			separators.get(i).size( width, 1 );

			top += 3;
		}

		content.setSize( width, Math.max( top, height ) );
	}

	private class TierPane extends Component {

		private final int tier;
		private final RenderedTextBlock title;
		private final ArrayList<HextechRuneButton> buttons = new ArrayList<>();
		private final ArrayList<Image> stars = new ArrayList<>();

		TierPane( int tier ) {
			this.tier = tier;

			title = PixelScene.renderTextBlock(
					Messages.titleCase( Messages.get( TalentsPane.class, "tier", tier ) ), 9 );
			title.hardlight( Window.TITLE_COLOR );
			add( title );

			setupStars();

			int available = Dungeon.hero.talentPointsAvailable( tier );

			//offers are rolled once when the run starts, and never change afterwards
			ArrayList<HextechRune> offers = new ArrayList<>();
			if (tier - 1 < Dungeon.hero.runeOffers.size()) {
				for (HextechRune rune : Dungeon.hero.runeOffers.get( tier - 1 )) {
					if (!Dungeon.hero.runes.contains( rune )) {
						offers.add( rune );
					}
				}
			}

			for (HextechRune rune : offers) {
				HextechRuneButton btn = new HextechRuneButton( rune, tier, available > 0, () -> build() );
				add( btn );
				buttons.add( btn );
			}
		}

		private void setupStars() {
			int totStars = Talent.tierLevelThresholds[tier + 1] - Talent.tierLevelThresholds[tier]
					+ Dungeon.hero.bonusTalentPoints( tier );
			int openStars = Dungeon.hero.talentPointsAvailable( tier );
			int usedStars = Dungeon.hero.runePointsSpent[tier];

			for (int i = 0; i < totStars; i++) {
				Image im = new Speck().image( Speck.STAR );
				stars.add( im );
				add( im );
				if (i >= openStars && i < (openStars + usedStars)) {
					im.tint( 0.75f, 0.75f, 0.75f, 0.9f );
				} else if (i >= (openStars + usedStars)) {
					im.tint( 0f, 0f, 0f, 0.9f );
				}
			}
		}

		@Override
		protected void layout() {
			super.layout();

			int regStars = Talent.tierLevelThresholds[tier + 1] - Talent.tierLevelThresholds[tier];

			float titleWidth = title.width();
			titleWidth += 2 + Math.min( stars.size(), regStars ) * 6;
			title.setPos( x + (width - titleWidth)/2f, y );

			float left = title.right() + 2;

			float starTop = title.top();
			if (regStars < stars.size()) starTop -= 2;

			for (Image star : stars) {
				star.x = left;
				star.y = starTop;
				PixelScene.align( star );
				left += 6;
				regStars--;
				if (regStars == 0) {
					starTop += 6;
					left = title.right() + 2;
				}
			}

			if (!buttons.isEmpty()) {
				float gap = (width - buttons.size() * HextechRuneButton.WIDTH) / (buttons.size() + 1f);
				left = x + gap;
				for (HextechRuneButton btn : buttons) {
					btn.setPos( left, title.bottom() + 4 );
					PixelScene.align( btn );
					left += btn.width() + gap;
				}
				height = buttons.get( 0 ).bottom() - y;
			} else {
				height = title.bottom() + 4 - y;
			}
		}
	}
}
