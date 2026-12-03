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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.hextech.HextechRune;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//the normal talent window, but each tier offers random hextech runes instead of class talents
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

		int tiers = tiersAvailable();
		for (int i = 1; i <= tiers; i++) {
			TierPane pane = new TierPane( i );
			panes.add( pane );
			content.add( pane );

			ColorBlock sep = new ColorBlock( 0, 1, 0xFF000000 );
			separators.add( sep );
			content.add( sep );
		}

		//only re-layout once the pane is attached to a window (camera is needed)
		if (camera() != null) {
			layout();
		}
	}

	private int tiersAvailable() {
		int tiers = 1;
		while (tiers < Talent.MAX_TALENT_TIERS
				&& Dungeon.hero.lvl + 1 >= Talent.tierLevelThresholds[tiers + 1]) {
			tiers++;
		}
		return tiers;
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
		private final RenderedTextBlock info;
		private final ArrayList<HextechRuneButton> buttons = new ArrayList<>();

		TierPane( int tier ) {
			this.tier = tier;

			title = PixelScene.renderTextBlock(
					Messages.titleCase( Messages.get( TalentsPane.class, "tier", tier ) ), 9 );
			title.hardlight( Window.TITLE_COLOR );
			add( title );

			int available = Dungeon.hero.talentPointsAvailable( tier );
			info = PixelScene.renderTextBlock(
					Messages.get( HextechTalentsPane.class, "points", available ), 6 );
			info.hardlight( 0x999999 );
			add( info );

			ArrayList<HextechRune> offers = HextechRune.rollOffers( Dungeon.hero, tier, 3 );
			for (HextechRune rune : offers) {
				HextechRuneButton btn = new HextechRuneButton( rune, tier, available > 0, () -> build() );
				add( btn );
				buttons.add( btn );
			}
		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos( x, y );
			info.setPos( x, title.bottom() + 2 );

			float top = info.bottom() + 4;
			if (!buttons.isEmpty()) {
				float gap = (width - buttons.size() * HextechRuneButton.WIDTH) / (buttons.size() + 1f);
				float left = x + gap;
				for (HextechRuneButton btn : buttons) {
					btn.setPos( left, top );
					PixelScene.align( btn );
					left += btn.width() + gap;
				}
			}

			height = top + HextechRuneButton.HEIGHT - y;
		}
	}
}
